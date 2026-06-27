package NoteShare.backend.dto;

import jakarta.validation.constraints.Size;

public record NotePatchDTO(
        @Size(min = 1, max = 200, message = "Título deve ter de 1 a 200 caracteres")
        String title,

        @Size(max = 50_000, message = "Conteúdo deve ter no máximo 50000 caracteres")
        String content,

        Boolean isPublic
) {}
