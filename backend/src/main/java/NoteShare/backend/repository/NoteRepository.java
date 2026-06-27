package NoteShare.backend.repository;

import NoteShare.backend.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    Page<Note> findByUserEmail(String userEmail, Pageable pageable);

    Page<Note> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<Note> findByIdAndUserEmail(Long id, String userEmail);

    @Query("""
            SELECT n FROM Note n
            WHERE n.user.email = :userEmail
              AND (LOWER(n.title)   LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Note> searchByKeywordAndUserEmail(
            @Param("userEmail") String userEmail,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("SELECT n FROM Note n WHERE n.user.id = :userId AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Note> searchByKeywordAndUserId(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    Page<Note> findByIsPublicTrue(Pageable pageable);

    @Query("""
            SELECT n FROM Note n
            WHERE n.isPublic = true
              AND (LOWER(n.title)   LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Note> searchPublicByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // Queries nativas para bypassar @SQLRestriction

    @Query(
            value = "SELECT * FROM notes WHERE user_id = (SELECT id FROM users WHERE email = :userEmail) " +
                    "AND deleted_at IS NOT NULL ORDER BY deleted_at DESC",
            nativeQuery = true
    )
    List<Note> findTrashByUserEmail(@Param("userEmail") String userEmail);

    @Query(
            value = "SELECT * FROM notes WHERE id = :id AND deleted_at IS NOT NULL",
            nativeQuery = true
    )
    Optional<Note> findDeletedById(@Param("id") Long id);

    @Modifying
    @Query(
            value = "UPDATE notes SET deleted_at = NULL, updated_at = NOW() WHERE id = :id",
            nativeQuery = true
    )
    int restore(@Param("id") Long id);

    @Modifying
    @Query(value = "DELETE FROM notes WHERE id = :id", nativeQuery = true)
    int deletePhysicallyById(@Param("id") Long id);

    @Modifying
    @Query(
            value = "DELETE FROM notes WHERE deleted_at IS NOT NULL AND deleted_at < :cutoff",
            nativeQuery = true
    )
    int deletePermanentlyOlderThan(@Param("cutoff") LocalDateTime cutoff);
}
