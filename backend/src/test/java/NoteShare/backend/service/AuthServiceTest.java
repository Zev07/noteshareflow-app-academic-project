package NoteShare.backend.service;

import NoteShare.backend.dto.AuthResponseDTO;
import NoteShare.backend.dto.LoginRequestDTO;
import NoteShare.backend.dto.RegisterRequestDTO;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.DuplicateEmailException;
import NoteShare.backend.exception.InvalidCredentialsException;
import NoteShare.backend.repository.UserRepository;
import NoteShare.backend.security.HashUtil;
import NoteShare.backend.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock HashUtil hashUtil;
    @Mock JwtUtil jwtUtil;
    @Mock RevokedTokenService revokedTokenService;

    @InjectMocks AuthService authService;

    @Test
    void register_saves_user_with_hashed_password() {
        when(userRepository.existsByEmail("a@x.com")).thenReturn(false);
        when(hashUtil.generateSalt()).thenReturn("salt");
        when(hashUtil.hashPassword("pass123", "salt")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.register(new RegisterRequestDTO("a@x.com", "alice", "pass123"));

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_throws_when_email_exists() {
        when(userRepository.existsByEmail("dup@x.com")).thenReturn(true);

        assertThatThrownBy(() ->
                authService.register(new RegisterRequestDTO("dup@x.com", "bob", "pass")))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void login_returns_jwt_on_valid_credentials() {
        User user = User.builder()
                .email("a@x.com").username("alice")
                .salt("salt").passwordHash("hashed").build();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(user));
        when(hashUtil.hashPassword("pass123", "salt")).thenReturn("hashed");
        when(jwtUtil.generateToken("a@x.com")).thenReturn("jwt-token");

        AuthResponseDTO result = authService.login(new LoginRequestDTO("a@x.com", "pass123"));

        assertThat(result.token()).isEqualTo("jwt-token");
        assertThat(result.type()).isEqualTo("Bearer");
    }

    @Test
    void login_throws_when_email_not_found() {
        when(userRepository.findByEmail("none@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                authService.login(new LoginRequestDTO("none@x.com", "pass")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_throws_when_password_wrong() {
        User user = User.builder()
                .email("a@x.com").salt("salt").passwordHash("correct").build();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(user));
        when(hashUtil.hashPassword("wrong", "salt")).thenReturn("wrong-hash");

        assertThatThrownBy(() ->
                authService.login(new LoginRequestDTO("a@x.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void logout_revokes_jti() {
        when(jwtUtil.extractJti("token")).thenReturn("jti-123");
        java.util.Date exp = new java.util.Date(System.currentTimeMillis() + 86400000);
        when(jwtUtil.extractExpiration("token")).thenReturn(exp);

        authService.logout("token");

        verify(revokedTokenService).revoke(eq("jti-123"), any());
    }
}
