package NoteShare.backend.service;

import NoteShare.backend.dto.CategoryRequestDTO;
import NoteShare.backend.dto.CategoryResponseDTO;
import NoteShare.backend.entity.Category;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.CategoryNotFoundException;
import NoteShare.backend.exception.DuplicateCategoryException;
import NoteShare.backend.repository.CategoryRepository;
import NoteShare.backend.repository.NoteRepository;
import NoteShare.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock CategoryRepository categoryRepository;
    @Mock NoteRepository noteRepository;
    @Mock UserRepository userRepository;

    @InjectMocks CategoryService categoryService;

    private User user() {
        return User.builder().id(1L).email("a@x.com").username("alice").build();
    }

    @Test
    void list_returns_user_categories() {
        Category c = Category.builder().id(1L).name("Java").color("#FF0000").user(user()).build();
        when(categoryRepository.findAllByUserEmail("a@x.com")).thenReturn(List.of(c));

        List<CategoryResponseDTO> result = categoryService.list("a@x.com");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Java");
    }

    @Test
    void create_persists_category() {
        User u = user();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));
        when(categoryRepository.existsByUserEmailAndName("a@x.com", "Java")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CategoryResponseDTO result = categoryService.create(
                new CategoryRequestDTO("Java", "#00FF00"), "a@x.com");

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.name()).isEqualTo("Java");
        assertThat(result.color()).isEqualTo("#00FF00");
    }

    @Test
    void create_throws_when_duplicate_name() {
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(user()));
        when(categoryRepository.existsByUserEmailAndName("a@x.com", "Java")).thenReturn(true);

        assertThatThrownBy(() ->
                categoryService.create(new CategoryRequestDTO("Java", null), "a@x.com"))
                .isInstanceOf(DuplicateCategoryException.class);
    }

    @Test
    void update_changes_name_and_color() {
        Category c = Category.builder().id(5L).name("Old").color("#000000").user(user()).build();
        when(categoryRepository.findByIdAndUserEmail(5L, "a@x.com")).thenReturn(Optional.of(c));

        CategoryResponseDTO result = categoryService.update(5L,
                new CategoryRequestDTO("New", "#FFFFFF"), "a@x.com");

        assertThat(result.name()).isEqualTo("New");
        assertThat(result.color()).isEqualTo("#FFFFFF");
    }

    @Test
    void update_throws_404_when_not_found() {
        when(categoryRepository.findByIdAndUserEmail(99L, "a@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                categoryService.update(99L, new CategoryRequestDTO("X", null), "a@x.com"))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void delete_throws_404_when_not_found() {
        when(categoryRepository.findByIdAndUserEmail(99L, "a@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.delete(99L, "a@x.com"))
                .isInstanceOf(CategoryNotFoundException.class);
    }
}
