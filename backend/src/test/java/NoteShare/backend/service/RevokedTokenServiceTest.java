package NoteShare.backend.service;

import NoteShare.backend.entity.RevokedToken;
import NoteShare.backend.repository.RevokedTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RevokedTokenServiceTest {

    @Mock RevokedTokenRepository repo;

    @InjectMocks RevokedTokenService service;

    @Test
    void revoke_saves_new_jti() {
        when(repo.existsById("jti-1")).thenReturn(false);
        when(repo.save(any(RevokedToken.class))).thenAnswer(inv -> inv.getArgument(0));

        service.revoke("jti-1", LocalDateTime.now().plusHours(24));

        verify(repo).save(any(RevokedToken.class));
    }

    @Test
    void revoke_skips_if_already_revoked() {
        when(repo.existsById("jti-dup")).thenReturn(true);

        service.revoke("jti-dup", LocalDateTime.now().plusHours(24));

        verify(repo, never()).save(any());
    }

    @Test
    void revoke_skips_null_jti() {
        service.revoke(null, LocalDateTime.now());

        verify(repo, never()).existsById(any());
        verify(repo, never()).save(any());
    }

    @Test
    void isRevoked_returns_true_when_exists() {
        when(repo.existsById("jti-1")).thenReturn(true);

        assertThat(service.isRevoked("jti-1")).isTrue();
    }

    @Test
    void isRevoked_returns_false_when_absent() {
        when(repo.existsById("jti-2")).thenReturn(false);

        assertThat(service.isRevoked("jti-2")).isFalse();
    }

    @Test
    void isRevoked_returns_false_for_null() {
        assertThat(service.isRevoked(null)).isFalse();
    }
}
