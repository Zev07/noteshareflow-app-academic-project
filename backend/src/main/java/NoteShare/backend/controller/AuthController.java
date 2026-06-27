package NoteShare.backend.controller;

import NoteShare.backend.dto.AuthResponseDTO;
import NoteShare.backend.dto.ForgotPasswordRequestDTO;
import NoteShare.backend.dto.LoginRequestDTO;
import NoteShare.backend.dto.RegisterRequestDTO;
import NoteShare.backend.dto.ResetPasswordRequestDTO;
import NoteShare.backend.service.AuthService;
import NoteShare.backend.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por autenticação e recuperação de senha.
 * Todos os endpoints são públicos (não requerem JWT).
 * Utiliza AuthService para registro/login/logout e PasswordResetService para reset de senha.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Registro, login, logout e recuperação de senha")
public class AuthController {

    private final AuthService authService;           // Serviço de autenticação (registro, login, logout)
    private final PasswordResetService passwordResetService; // Serviço de recuperação de senha

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário")
    public ResponseEntity<Void> register(@RequestBody RegisterRequestDTO request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    @Operation(summary = "Realizar login e receber JWT")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // Revoga o token JWT atual, impedindo reutilização após logout
    @PostMapping("/logout")
    @Operation(summary = "Logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authService.logout(authHeader.substring(7)); // Remove "Bearer " e revoga o token
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicita recuperação de senha")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO body) {
        passwordResetService.requestReset(body.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Confirma redefinição de senha")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO body) {
        passwordResetService.confirmReset(body.token(), body.newPassword());
        return ResponseEntity.noContent().build();
    }
}
