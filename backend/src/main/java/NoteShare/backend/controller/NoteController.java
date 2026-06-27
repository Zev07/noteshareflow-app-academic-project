package NoteShare.backend.controller;

import NoteShare.backend.dto.NotePatchDTO;
import NoteShare.backend.dto.NoteRequestDTO;
import NoteShare.backend.dto.NoteResponseDTO;
import NoteShare.backend.service.CategoryService;
import NoteShare.backend.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Controller principal de notas — gerencia CRUD, lixeira (soft-delete),
 * busca por palavra-chave, sincronização offline em batch e
 * associação de categorias às notas.
 * Todos os endpoints requerem autenticação JWT.
 * O @AuthenticationPrincipal injeta o email do usuário logado.
 */
@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@Tag(name = "Notas", description = "CRUD de notas, lixeira e associação com categorias")
public class NoteController {

    private final NoteService noteService;         // Serviço de negócio para notas
    private final CategoryService categoryService; // Serviço de categorias (attach/detach)

    @Operation(summary = "Lista notas paginadas")
    @GetMapping
    public ResponseEntity<Page<NoteResponseDTO>> list(
            @AuthenticationPrincipal String userEmail,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(noteService.list(userEmail, pageable));
    }

    @Operation(summary = "Busca uma nota por id")
    @GetMapping("/{id}")
    public ResponseEntity<NoteResponseDTO> getOne(
            @PathVariable Long id,
            @AuthenticationPrincipal String userEmail
    ) {
        return ResponseEntity.ok(noteService.findOne(id, userEmail));
    }

    @Operation(summary = "Cria nota")
    @PostMapping
    public ResponseEntity<NoteResponseDTO> create(
            @Valid @RequestBody NoteRequestDTO request,
            @AuthenticationPrincipal String userEmail
    ) {
        NoteResponseDTO created = noteService.createNote(request, userEmail);
        URI location = URI.create("/api/notes/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Substitui nota (PUT)")
    @PutMapping("/{id}")
    public ResponseEntity<NoteResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequestDTO request,
            @AuthenticationPrincipal String userEmail
    ) {
        return ResponseEntity.ok(noteService.updateNote(id, request, userEmail));
    }

    @Operation(summary = "Atualiza nota parcialmente (PATCH)")
    @PatchMapping("/{id}")
    public ResponseEntity<NoteResponseDTO> patch(
            @PathVariable Long id,
            @Valid @RequestBody NotePatchDTO patch,
            @AuthenticationPrincipal String userEmail
    ) {
        return ResponseEntity.ok(noteService.patchNote(id, patch, userEmail));
    }

    @Operation(summary = "Envia nota para a lixeira")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal String userEmail
    ) {
        noteService.deleteNote(id, userEmail);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lista a lixeira do usuário")
    @GetMapping("/trash")
    public ResponseEntity<List<NoteResponseDTO>> trash(
            @AuthenticationPrincipal String userEmail
    ) {
        return ResponseEntity.ok(noteService.listTrash(userEmail));
    }

    @Operation(summary = "Restaura uma nota da lixeira")
    @PostMapping("/{id}/restore")
    public ResponseEntity<NoteResponseDTO> restore(
            @PathVariable Long id,
            @AuthenticationPrincipal String userEmail
    ) {
        return ResponseEntity.ok(noteService.restore(id, userEmail));
    }

    @Operation(summary = "Deleta nota permanentemente")
    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> deletePermanently(
            @PathVariable Long id,
            @AuthenticationPrincipal String userEmail
    ) {
        noteService.deletePermanently(id, userEmail);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Anexa uma categoria à nota")
    @PostMapping("/{noteId}/categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void attachCategory(
            @PathVariable Long noteId,
            @PathVariable Long categoryId,
            @AuthenticationPrincipal String email
    ) {
        categoryService.attach(noteId, categoryId, email);
    }

    @Operation(summary = "Remove a associação categoria↔nota")
    @DeleteMapping("/{noteId}/categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void detachCategory(
            @PathVariable Long noteId,
            @PathVariable Long categoryId,
            @AuthenticationPrincipal String email
    ) {
        categoryService.detach(noteId, categoryId, email);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<NoteResponseDTO>> searchNotes(
            @RequestParam String query,
            @AuthenticationPrincipal String userEmail,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(noteService.searchNotes(userEmail, query, pageable));
    }

    // Recebe notas criadas offline pelo app Android e persiste todas em batch
    @PostMapping("/sync")
    public ResponseEntity<List<NoteResponseDTO>> syncOfflineNotes(
            @RequestBody List<NoteRequestDTO> requests,
            @AuthenticationPrincipal String userEmail
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(noteService.syncNotes(requests, userEmail));
    }

    @Operation(summary = "Lista notas públicas de todos os usuários")
    @GetMapping("/public")
    public ResponseEntity<Page<NoteResponseDTO>> listPublic(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(noteService.listPublic(pageable));
    }

    @Operation(summary = "Busca notas públicas por termo")
    @GetMapping("/public/search")
    public ResponseEntity<Page<NoteResponseDTO>> searchPublic(
            @RequestParam String query,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(noteService.searchPublic(query, pageable));
    }

    @Deprecated
    @GetMapping("/my-notes")
    public ResponseEntity<Page<NoteResponseDTO>> getMyNotes(
            @AuthenticationPrincipal String userEmail,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(noteService.getUserNotes(userEmail, pageable));
    }
}
