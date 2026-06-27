package NoteShare.backend.dto;

import java.time.LocalDateTime;

public record UserResponseDTO(
        Long id,
        String email,
        String username,
        String name,
        LocalDateTime createdAt,
        String avatarUrl
) {}
