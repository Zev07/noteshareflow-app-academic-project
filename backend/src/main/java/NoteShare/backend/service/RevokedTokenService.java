package NoteShare.backend.service;

import NoteShare.backend.entity.RevokedToken;
import NoteShare.backend.repository.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class RevokedTokenService {

    private final RevokedTokenRepository repo;

    @Transactional
    public void revoke(String jti, LocalDateTime expiresAt) {
        if (jti == null || repo.existsById(jti)) return;
        repo.save(RevokedToken.builder()
                .jti(jti)
                .expiresAt(expiresAt)
                .revokedAt(LocalDateTime.now())
                .build());
    }

    public boolean isRevoked(String jti) {
        return jti != null && repo.existsById(jti);
    }

    @Scheduled(cron = "0 0 4 * * *")
    @Transactional
    public void cleanupExpired() {
        int removed = repo.deleteAllExpired(LocalDateTime.now());
        if (removed > 0) log.info("Revoked tokens purge: {} entradas removidas", removed);
    }
}
