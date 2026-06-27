package NoteShare.backend.service;

import NoteShare.backend.dto.NoteRequestDTO;
import NoteShare.backend.dto.NoteResponseDTO;
import NoteShare.backend.dto.NotePatchDTO;
import NoteShare.backend.entity.Note;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.NoteNotFoundException;
import NoteShare.backend.exception.ResourceOwnershipException;
import NoteShare.backend.exception.UserNotFoundException;
import NoteShare.backend.repository.NoteRepository;
import NoteShare.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock NoteRepository noteRepository;
    @Mock UserRepository userRepository;

    @InjectMocks NoteService service;

    private User user(String email) {
        return User.builder().id(1L).email(email).username("u").build();
    }

    private Note note(Long id, User owner) {
        return Note.builder()
                .id(id).title("t").content("c")
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .user(owner)
                .categories(new HashSet<>())
                .build();
    }

    @Test
    void create_persists_with_authenticated_user_as_owner() {
        User author = user("a@x.com");
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(author));
        when(noteRepository.save(any(Note.class))).thenAnswer(inv -> {
            Note n = inv.getArgument(0);
            n.setId(42L);
            n.setCreatedAt(LocalDateTime.now());
            n.setUpdatedAt(LocalDateTime.now());
            return n;
        });

        NoteResponseDTO result = service.createNote(new NoteRequestDTO("hello", "body"), "a@x.com");

        assertThat(result.id()).isEqualTo(42L);
        assertThat(result.title()).isEqualTo("hello");
        assertThat(result.authorName()).isEqualTo("u");
    }

    @Test
    void create_throws_when_user_not_found() {
        when(userRepository.findByEmail("ghost@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                service.createNote(new NoteRequestDTO("t", "c"), "ghost@x.com"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void findOne_returns_dto() {
        User owner = user("a@x.com");
        Note n = note(10L, owner);
        when(noteRepository.findById(10L)).thenReturn(Optional.of(n));

        NoteResponseDTO result = service.findOne(10L, "a@x.com");

        assertThat(result.id()).isEqualTo(10L);
    }

    @Test
    void findOne_throws_when_note_belongs_to_another_user() {
        User owner = user("owner@x.com");
        Note n = note(10L, owner);
        when(noteRepository.findById(10L)).thenReturn(Optional.of(n));

        assertThatThrownBy(() -> service.findOne(10L, "intruder@x.com"))
                .isInstanceOf(ResourceOwnershipException.class);
    }

    @Test
    void findOne_throws_404_when_id_absent() {
        when(noteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findOne(999L, "a@x.com"))
                .isInstanceOf(NoteNotFoundException.class);
    }

    @Test
    void list_returns_page_of_notes() {
        User owner = user("a@x.com");
        Note n = note(1L, owner);
        Page<Note> page = new PageImpl<>(List.of(n));
        when(noteRepository.findByUserEmail("a@x.com", PageRequest.of(0, 10)))
                .thenReturn(page);

        Page<NoteResponseDTO> result = service.list("a@x.com", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).id()).isEqualTo(1L);
    }

    @Test
    void updateNote_changes_title_and_content() {
        User owner = user("a@x.com");
        Note n = note(5L, owner);
        when(noteRepository.findById(5L)).thenReturn(Optional.of(n));

        NoteResponseDTO result = service.updateNote(5L,
                new NoteRequestDTO("New Title", "New Content"), "a@x.com");

        assertThat(result.title()).isEqualTo("New Title");
    }

    @Test
    void updateNote_throws_403_for_non_owner() {
        User owner = user("owner@x.com");
        Note n = note(5L, owner);
        when(noteRepository.findById(5L)).thenReturn(Optional.of(n));

        assertThatThrownBy(() ->
                service.updateNote(5L, new NoteRequestDTO("X", "Y"), "other@x.com"))
                .isInstanceOf(ResourceOwnershipException.class);
    }

    @Test
    void patchNote_updates_only_provided_fields() {
        User owner = user("a@x.com");
        Note n = note(5L, owner);
        n.setTitle("Old");
        n.setContent("Old Content");
        when(noteRepository.findById(5L)).thenReturn(Optional.of(n));

        service.patchNote(5L, new NotePatchDTO("Patched", null), "a@x.com");

        assertThat(n.getTitle()).isEqualTo("Patched");
        assertThat(n.getContent()).isEqualTo("Old Content");
    }

    @Test
    void deleteNote_calls_repository_delete() {
        User owner = user("a@x.com");
        Note n = note(5L, owner);
        when(noteRepository.findById(5L)).thenReturn(Optional.of(n));

        service.deleteNote(5L, "a@x.com");

        verify(noteRepository).delete(n);
    }

    @Test
    void deleteNote_throws_403_for_non_owner() {
        User owner = user("owner@x.com");
        Note n = note(5L, owner);
        when(noteRepository.findById(5L)).thenReturn(Optional.of(n));

        assertThatThrownBy(() -> service.deleteNote(5L, "other@x.com"))
                .isInstanceOf(ResourceOwnershipException.class);

        verify(noteRepository, never()).delete(any());
    }

    @Test
    void listTrash_returns_deleted_notes() {
        User owner = user("a@x.com");
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(owner));

        Note n = note(1L, owner);
        n.setDeletedAt(LocalDateTime.now());
        when(noteRepository.findTrashByUserEmail("a@x.com")).thenReturn(List.of(n));

        List<NoteResponseDTO> result = service.listTrash("a@x.com");

        assertThat(result).hasSize(1);
    }

    @Test
    void listTrash_throws_when_user_not_found() {
        when(userRepository.findByEmail("ghost@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listTrash("ghost@x.com"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void restore_returns_restored_note() {
        User owner = user("a@x.com");
        Note deleted = note(7L, owner);
        deleted.setDeletedAt(LocalDateTime.now());

        when(noteRepository.findDeletedById(7L)).thenReturn(Optional.of(deleted));
        when(noteRepository.restore(7L)).thenReturn(1);

        Note restored = note(7L, owner);
        when(noteRepository.findById(7L)).thenReturn(Optional.of(restored));

        NoteResponseDTO result = service.restore(7L, "a@x.com");
        assertThat(result.id()).isEqualTo(7L);
    }

    @Test
    void deletePermanently_removes_note() {
        User owner = user("a@x.com");
        Note n = note(7L, owner);
        when(noteRepository.findById(7L)).thenReturn(Optional.of(n));

        service.deletePermanently(7L, "a@x.com");

        verify(noteRepository).deletePhysicallyById(7L);
    }
}
