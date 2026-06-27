package NoteShare.backend.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("E-mail já cadastrado: " + email);
    }
}
