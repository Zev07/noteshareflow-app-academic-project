package NoteShare.backend.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String identifier) {
        super("Usuário não encontrado: " + identifier);
    }
}
