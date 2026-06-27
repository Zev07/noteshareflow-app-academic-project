package NoteShare.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.net.URI;
import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String TYPE_BASE = "https://noteshare.app/errors/";

    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoteNotFound(
            NoteNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Nota não encontrada",
                ex.getMessage(), "note-not-found", req);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleUserNotFound(
            UserNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Usuário não encontrado",
                ex.getMessage(), "user-not-found", req);
    }

    @ExceptionHandler(ResourceOwnershipException.class)
    public ResponseEntity<ProblemDetail> handleOwnership(
            ResourceOwnershipException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "Acesso negado",
                ex.getMessage(), "forbidden", req);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateEmail(
            DuplicateEmailException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "E-mail já cadastrado",
                ex.getMessage(), "duplicate-email", req);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleInvalidCredentials(
            InvalidCredentialsException ex, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, "Credenciais inválidas",
                ex.getMessage(), "invalid-credentials", req);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ProblemDetail> handleInvalidPassword(
            InvalidPasswordException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Senha incorreta",
                ex.getMessage(), "invalid-password", req);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ProblemDetail> handleInvalidToken(
            InvalidTokenException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Token inválido",
                ex.getMessage(), "invalid-token", req);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleCategoryNotFound(
            CategoryNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Categoria não encontrada",
                ex.getMessage(), "category-not-found", req);
    }

    @ExceptionHandler(DuplicateCategoryException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateCategory(
            DuplicateCategoryException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "Categoria duplicada",
                ex.getMessage(), "duplicate-category", req);
    }

    @ExceptionHandler(StorageException.class)
    public ResponseEntity<ProblemDetail> handleStorage(
            StorageException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Erro no upload",
                ex.getMessage(), "storage-error", req);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> handleMaxUploadSize(
            MaxUploadSizeExceededException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Arquivo muito grande",
                "O arquivo excede o limite de 2 MB", "storage-error", req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleBodyValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {

        var errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() == null ? "inválido" : fe.getDefaultMessage(),
                        (a, b) -> a
                ));

        ProblemDetail pd = base(HttpStatus.BAD_REQUEST, "Erros de validação",
                "Um ou mais campos são inválidos", "validation-error", req);
        pd.setProperty("errors", errors);
        return wrap(pd);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest req) {

        var violations = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getMessage() == null ? "inválido" : v.getMessage(),
                        (a, b) -> a
                ));

        ProblemDetail pd = base(HttpStatus.BAD_REQUEST, "Erros de validação",
                "Um ou mais parâmetros são inválidos", "validation-error", req);
        pd.setProperty("errors", violations);
        return wrap(pd);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleMalformedBody(
            HttpMessageNotReadableException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido",
                "Não foi possível ler o JSON enviado", "malformed-body", req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "Acesso negado",
                "Você não tem permissão para acessar este recurso", "forbidden", req);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(
            AuthenticationException ex, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, "Não autenticado",
                "Token ausente, inválido ou expirado", "unauthenticated", req);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violação de integridade no banco: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Conflito de dados",
                "Operação viola restrição do banco de dados", "data-integrity", req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneric(
            Exception ex, HttpServletRequest req) {
        log.error("Erro não tratado", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado", "internal-error", req);
    }

    private ResponseEntity<ProblemDetail> build(HttpStatus status, String title,
                                                String detail, String slug,
                                                HttpServletRequest req) {
        return wrap(base(status, title, detail, slug, req));
    }

    private ProblemDetail base(HttpStatus status, String title, String detail,
                               String slug, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setType(URI.create(TYPE_BASE + slug));
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("timestamp", Instant.now().toString());
        return pd;
    }

    private ResponseEntity<ProblemDetail> wrap(ProblemDetail pd) {
        return ResponseEntity
                .status(pd.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }
}
