package NoteShare.backend.dto;

public record RegisterRequestDTO(
        String email,
        String username,
        String password
) {}