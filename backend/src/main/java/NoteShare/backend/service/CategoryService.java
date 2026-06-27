package NoteShare.backend.service;

import NoteShare.backend.dto.CategoryRequestDTO;
import NoteShare.backend.dto.CategoryResponseDTO;
import NoteShare.backend.entity.Category;
import NoteShare.backend.entity.Note;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.CategoryNotFoundException;
import NoteShare.backend.exception.DuplicateCategoryException;
import NoteShare.backend.exception.NoteNotFoundException;
import NoteShare.backend.exception.ResourceOwnershipException;
import NoteShare.backend.exception.UserNotFoundException;
import NoteShare.backend.repository.CategoryRepository;
import NoteShare.backend.repository.NoteRepository;
import NoteShare.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> list(String userEmail) {
        return categoryRepository.findAllByUserEmail(userEmail).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponseDTO create(CategoryRequestDTO req, String userEmail) {
        User user = requireUser(userEmail);
        if (categoryRepository.existsByUserEmailAndName(userEmail, req.name())) {
            throw new DuplicateCategoryException(req.name());
        }
        Category c = Category.builder()
                .user(user).name(req.name()).color(req.color())
                .build();
        return toDto(categoryRepository.save(c));
    }

    @Transactional
    public CategoryResponseDTO update(Long id, CategoryRequestDTO req, String userEmail) {
        Category c = categoryRepository.findByIdAndUserEmail(id, userEmail)
                .orElseThrow(() -> new CategoryNotFoundException(id));
        c.setName(req.name());
        c.setColor(req.color());
        return toDto(c);
    }

    @Transactional
    public void delete(Long id, String userEmail) {
        Category c = categoryRepository.findByIdAndUserEmail(id, userEmail)
                .orElseThrow(() -> new CategoryNotFoundException(id));
        noteRepository.findByUserEmail(userEmail, org.springframework.data.domain.Pageable.unpaged())
                .forEach(n -> n.getCategories().remove(c));
        categoryRepository.delete(c);
    }

    @Transactional
    public void attach(Long noteId, Long categoryId, String userEmail) {
        Note note = requireOwnedNote(noteId, userEmail);
        Category cat = categoryRepository.findByIdAndUserEmail(categoryId, userEmail)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
        note.getCategories().add(cat);
    }

    @Transactional
    public void detach(Long noteId, Long categoryId, String userEmail) {
        Note note = requireOwnedNote(noteId, userEmail);
        Category cat = categoryRepository.findByIdAndUserEmail(categoryId, userEmail)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
        note.getCategories().remove(cat);
    }

    private Note requireOwnedNote(Long noteId, String userEmail) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NoteNotFoundException(noteId));
        if (!note.getUser().getEmail().equals(userEmail)) {
            throw new ResourceOwnershipException("Você não tem permissão para acessar esta nota");
        }
        return note;
    }

    private User requireUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    private CategoryResponseDTO toDto(Category c) {
        return new CategoryResponseDTO(c.getId(), c.getName(), c.getColor());
    }
}
