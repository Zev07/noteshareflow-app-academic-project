package NoteShare.backend.repository;

import NoteShare.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByUserEmail(String userEmail);

    Optional<Category> findByIdAndUserEmail(Long id, String userEmail);

    boolean existsByUserEmailAndName(String userEmail, String name);
}
