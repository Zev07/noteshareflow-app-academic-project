package NoteShare.backend.service;

import NoteShare.backend.dto.CategoryResponseDTO;
import NoteShare.backend.dto.NotePatchDTO;
import NoteShare.backend.dto.NoteRequestDTO;
import NoteShare.backend.dto.NoteResponseDTO;
import NoteShare.backend.entity.Note;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.NoteNotFoundException;
import NoteShare.backend.exception.ResourceOwnershipException;
import NoteShare.backend.exception.UserNotFoundException;
import NoteShare.backend.repository.NoteRepository;
import NoteShare.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço central de notas — contém toda a lógica de negócio:
 * CRUD, soft-delete (lixeira), restauração, exclusão permanente,
 * busca por palavra-chave e sincronização de notas offline.
 * Todas as operações verificam ownership (um usuário só acessa suas próprias notas).
 */
@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository; // Repositório JPA de notas
    private final UserRepository userRepository; // Repositório JPA de usuários

    @Transactional(readOnly = true)
    public Page<NoteResponseDTO> list(String userEmail, Pageable pageable) {
        return noteRepository.findByUserEmail(userEmail, pageable).map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public NoteResponseDTO findOne(Long id, String userEmail) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));
        ensureOwnership(note, userEmail);
        return mapToResponseDTO(note);
    }

    @Transactional(readOnly = true)
    public Page<NoteResponseDTO> searchNotes(String userEmail, String keyword, Pageable pageable) {
        return noteRepository.searchByKeywordAndUserEmail(userEmail, keyword, pageable)
                .map(this::mapToResponseDTO);
    }

    @Transactional
    public NoteResponseDTO createNote(NoteRequestDTO request, String userEmail) {
        User author = requireUser(userEmail);
        Note note = Note.builder()
                .title(request.title())
                .content(request.content())
                .isPublic(request.isPublic() != null ? request.isPublic() : false)
                .user(author)
                .build();
        return mapToResponseDTO(noteRepository.save(note));
    }

    @Transactional
    public NoteResponseDTO updateNote(Long id, NoteRequestDTO request, String userEmail) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));
        ensureOwnership(note, userEmail);
        note.setTitle(request.title());
        note.setContent(request.content());
        if (request.isPublic() != null) note.setIsPublic(request.isPublic());
        return mapToResponseDTO(note);
    }

    @Transactional
    public NoteResponseDTO patchNote(Long id, NotePatchDTO patch, String userEmail) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));
        ensureOwnership(note, userEmail);
        if (patch.title() != null) note.setTitle(patch.title());
        if (patch.content() != null) note.setContent(patch.content());
        if (patch.isPublic() != null) note.setIsPublic(patch.isPublic());
        return mapToResponseDTO(note);
    }

    // Soft-delete: @SQLDelete na entidade Note altera deletedAt em vez de remover o registro
    @Transactional
    public void deleteNote(Long noteId, String userEmail) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NoteNotFoundException(noteId));
        ensureOwnership(note, userEmail);
        noteRepository.delete(note);
    }

    @Transactional(readOnly = true)
    public List<NoteResponseDTO> listTrash(String userEmail) {
        requireUser(userEmail);
        return noteRepository.findTrashByUserEmail(userEmail).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public NoteResponseDTO restore(Long noteId, String userEmail) {
        Note note = noteRepository.findDeletedById(noteId)
                .orElseThrow(() -> new NoteNotFoundException(noteId));
        ensureOwnership(note, userEmail);

        int updated = noteRepository.restore(noteId);
        if (updated == 0) throw new NoteNotFoundException(noteId);

        return noteRepository.findById(noteId)
                .map(this::mapToResponseDTO)
                .orElseThrow(() -> new NoteNotFoundException(noteId));
    }

    @Transactional
    public void deletePermanently(Long noteId, String userEmail) {
        Note note = noteRepository.findById(noteId)
                .or(() -> noteRepository.findDeletedById(noteId))
                .orElseThrow(() -> new NoteNotFoundException(noteId));
        ensureOwnership(note, userEmail);
        noteRepository.deletePhysicallyById(noteId);
    }

    // Sincronização offline: recebe lista de notas criadas no app sem internet e salva todas em uma transação
    @Transactional
    public List<NoteResponseDTO> syncNotes(List<NoteRequestDTO> syncRequests, String userEmail) {
        User author = requireUser(userEmail);
        List<Note> notesToSave = syncRequests.stream()
                .map(req -> Note.builder()
                        .title(req.title())
                        .content(req.content())
                        .user(author)
                        .build())
                .collect(Collectors.toList());
        return noteRepository.saveAll(notesToSave).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<NoteResponseDTO> listPublic(Pageable pageable) {
        return noteRepository.findByIsPublicTrue(pageable).map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<NoteResponseDTO> searchPublic(String keyword, Pageable pageable) {
        return noteRepository.searchPublicByKeyword(keyword, pageable).map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<NoteResponseDTO> getUserNotes(String userEmail, Pageable pageable) {
        User author = requireUser(userEmail);
        return noteRepository.findByUserIdOrderByCreatedAtDesc(author.getId(), pageable)
                .map(this::mapToResponseDTO);
    }

    private User requireUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    // Garante que a nota pertence ao usuário autenticado — impede acesso cruzado entre contas
    private void ensureOwnership(Note note, String userEmail) {
        if (!note.getUser().getEmail().equals(userEmail)) {
            throw new ResourceOwnershipException(
                    "Você não tem permissão para acessar esta nota");
        }
    }

    private NoteResponseDTO mapToResponseDTO(Note note) {
        var cats = note.getCategories().stream()
                .map(c -> new CategoryResponseDTO(c.getId(), c.getName(), c.getColor()))
                .collect(java.util.stream.Collectors.toSet());
        return new NoteResponseDTO(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getUser().getUsername(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                cats,
                note.getIsPublic()
        );
    }
}
