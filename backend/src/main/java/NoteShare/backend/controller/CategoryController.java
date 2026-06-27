package NoteShare.backend.controller;

import NoteShare.backend.dto.CategoryRequestDTO;
import NoteShare.backend.dto.CategoryResponseDTO;
import NoteShare.backend.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "CRUD de categorias e associação com notas")
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "Lista categorias do usuário")
    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> list(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(categoryService.list(email));
    }

    @Operation(summary = "Cria categoria")
    @PostMapping
    public ResponseEntity<CategoryResponseDTO> create(
            @Valid @RequestBody CategoryRequestDTO body,
            @AuthenticationPrincipal String email
    ) {
        CategoryResponseDTO created = categoryService.create(body, email);
        return ResponseEntity.created(URI.create("/api/categories/" + created.id())).body(created);
    }

    @Operation(summary = "Atualiza categoria")
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDTO body,
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(categoryService.update(id, body, email));
    }

    @Operation(summary = "Deleta categoria (removida de todas as notas antes)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal String email) {
        categoryService.delete(id, email);
    }
}
