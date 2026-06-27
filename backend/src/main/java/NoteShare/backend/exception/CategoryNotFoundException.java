package NoteShare.backend.exception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(Long id) {
        super("Categoria com id " + id + " não encontrada");
    }
}
