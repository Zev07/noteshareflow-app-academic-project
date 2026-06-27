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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final HashUtil hashUtil;
    private final JwtUtil jwtUtil;
    private final RevokedTokenService revokedTokenService;

    public void register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        String salt = hashUtil.generateSalt();
        String hashedPassword = hashUtil.hashPassword(request.password(), salt);

        User user = User.builder()
                .email(request.email())
                .username(request.username())
                .passwordHash(hashedPassword)
                .salt(salt)
                .build();

        userRepository.save(user);
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        String hashedAttempt = hashUtil.hashPassword(request.password(), user.getSalt());
        if (!hashedAttempt.equals(user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponseDTO(token);
    }

    public void logout(String token) {
        String jti = jwtUtil.extractJti(token);
        java.util.Date exp = jwtUtil.extractExpiration(token);
        java.time.LocalDateTime expiresAt = java.time.LocalDateTime.ofInstant(
                exp.toInstant(), java.time.ZoneId.systemDefault());
        revokedTokenService.revoke(jti, expiresAt);
    }
}
