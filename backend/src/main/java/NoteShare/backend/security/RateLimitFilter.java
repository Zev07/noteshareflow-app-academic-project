package NoteShare.backend.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> loginBuckets = new ConcurrentHashMap<>();

    private static final String LOGIN_PATH = "/api/auth/login";
    private static final int LOGIN_LIMIT = 5;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(1);

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain
    ) throws ServletException, IOException {

        boolean isLogin = "POST".equalsIgnoreCase(request.getMethod())
                && LOGIN_PATH.equals(request.getRequestURI());

        if (!isLogin) {
            chain.doFilter(request, response);
            return;
        }

        String ip = resolveIp(request);
        Bucket bucket = loginBuckets.computeIfAbsent(ip, k -> newLoginBucket());
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            response.addHeader("X-RateLimit-Limit", String.valueOf(LOGIN_LIMIT));
            response.addHeader("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));
            chain.doFilter(request, response);
            return;
        }

        long waitSeconds = Math.max(1, probe.getNanosToWaitForRefill() / 1_000_000_000L);
        respond429(response, request, waitSeconds);
    }

    private Bucket newLoginBucket() {
        Bandwidth limit = Bandwidth.classic(
                LOGIN_LIMIT,
                Refill.greedy(LOGIN_LIMIT, LOGIN_WINDOW)
        );
        return Bucket.builder().addLimit(limit).build();
    }

    private String resolveIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma > 0 ? xff.substring(0, comma) : xff).trim();
        }
        return request.getRemoteAddr();
    }

    private void respond429(HttpServletResponse res, HttpServletRequest req, long waitSeconds) throws IOException {
        res.setStatus(429);
        res.addHeader("Retry-After", String.valueOf(waitSeconds));
        res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

        String body = """
                {
                  "type": "https://noteshare.app/errors/rate-limited",
                  "title": "Muitas tentativas",
                  "status": 429,
                  "detail": "Aguarde %d segundos antes de tentar novamente",
                  "instance": "%s",
                  "timestamp": "%s",
                  "retryAfterSeconds": %d
                }
                """.formatted(waitSeconds, req.getRequestURI(), Instant.now(), waitSeconds);

        res.getWriter().write(body);
    }
}
