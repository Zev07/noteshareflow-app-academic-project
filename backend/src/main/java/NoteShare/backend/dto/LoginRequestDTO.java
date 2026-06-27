package NoteShare.backend.dto;

public record LoginRequestDTO(
        String email,
        String password
) {}