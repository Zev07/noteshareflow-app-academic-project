package NoteShare.backend.exception;

/**
 * Login com email não cadastrado OU senha errada.
 * Mensagem genérica de propósito — não revela qual dos dois foi para evitar
 * enumeração de usuários.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Credenciais inválidas");
    }
}
