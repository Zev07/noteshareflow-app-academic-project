package NoteShare.backend.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record NoteResponseDTO(
        Long id,
        String title,
        String content,
        String authorName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Set<CategoryResponseDTO> categories,
        Boolean isPublic
) {}
