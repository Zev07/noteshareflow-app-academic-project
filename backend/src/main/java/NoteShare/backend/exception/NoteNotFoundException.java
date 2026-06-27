package NoteShare.backend.exception;

public class NoteNotFoundException extends RuntimeException {
    public NoteNotFoundException(Long id) {
        super("Nota com id " + id + " não encontrada");
    }
}
