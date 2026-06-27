package NoteShare.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequestDTO(
        @NotBlank(message = "Título é obrigatório")
        @Size(max = 200, message = "Título deve ter no máximo 200 caracteres")
        String title,

        @Size(max = 50_000, message = "Conteúdo deve ter no máximo 50000 caracteres")
        String content,

        Boolean isPublic
) {}
