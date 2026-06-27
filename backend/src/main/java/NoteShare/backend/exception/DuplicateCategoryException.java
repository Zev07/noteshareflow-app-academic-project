package NoteShare.backend.exception;

public class DuplicateCategoryException extends RuntimeException {
    public DuplicateCategoryException(String name) {
        super("Categoria '" + name + "' já existe");
    }
}
