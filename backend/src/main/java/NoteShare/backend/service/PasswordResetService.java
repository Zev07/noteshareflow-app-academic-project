package NoteShare.backend.service;

import NoteShare.backend.entity.PasswordResetToken;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.InvalidTokenException;
import NoteShare.backend.repository.PasswordResetTokenRepository;
import NoteShare.backend.repository.UserRepository;
import NoteShare.backend.security.HashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final int TTL_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final HashUtil hashUtil;
    private final EmailService emailService;

    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            String raw = UUID.randomUUID().toString().replace("-", "");
            PasswordResetToken token = PasswordResetToken.builder()
                    .user(user)
                    .token(raw)
                    .expiresAt(LocalDateTime.now().plusMinutes(TTL_MINUTES))
                    .used(false)
                    .build();
            tokenRepository.save(token);
            emailService.sendResetLink(user.getEmail(), raw);
        });
    }

    @Transactional
    public void confirmReset(String rawToken, String newPassword) {
        PasswordResetToken token = tokenRepository.findByToken(rawToken)
                .orElseThrow(InvalidTokenException::new);

        if (token.isUsed() || token.isExpired()) {
            throw new InvalidTokenException();
        }

        User user = token.getUser();
        String newSalt = hashUtil.generateSalt();
        user.setSalt(newSalt);
        user.setPasswordHash(hashUtil.hashPassword(newPassword, newSalt));
        user.setTokenInvalidBefore(LocalDateTime.now());

        token.setUsed(true);
    }

    @Scheduled(cron = "0 0 5 * * *")
    @Transactional
    public void cleanup() {
        int removed = tokenRepository.deleteExpiredOrUsed(LocalDateTime.now());
        if (removed > 0) log.info("Password reset tokens purge: {} removidos", removed);
    }
}
