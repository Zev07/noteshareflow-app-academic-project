package NoteShare.backend.dto;

public record AuthResponseDTO(
        String token,
        String type
) {
    public AuthResponseDTO(String token) {
        this(token, "Bearer"); // Define "Bearer" como padrão
    }
}