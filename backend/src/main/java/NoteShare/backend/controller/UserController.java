package NoteShare.backend.controller;

import NoteShare.backend.dto.ChangePasswordRequestDTO;
import NoteShare.backend.dto.UpdateProfileRequestDTO;
import NoteShare.backend.dto.UserResponseDTO;
import NoteShare.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Perfil do usuário autenticado")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Retorna o perfil do usuário autenticado")
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getMe(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(userService.getMe(email));
    }

    @Operation(summary = "Atualiza nome do usuário")
    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateMe(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody UpdateProfileRequestDTO body
    ) {
        return ResponseEntity.ok(userService.updateProfile(email, body));
    }

    @Operation(summary = "Faz upload do avatar (JPEG ou PNG, máx 2 MB)")
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponseDTO> uploadAvatar(
            @AuthenticationPrincipal String email,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(userService.updateAvatar(email, file));
    }

    @Operation(summary = "Troca a senha (valida a atual)")
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody ChangePasswordRequestDTO body
    ) {
        userService.changePassword(email, body);
        return ResponseEntity.noContent().build();
    }
}
