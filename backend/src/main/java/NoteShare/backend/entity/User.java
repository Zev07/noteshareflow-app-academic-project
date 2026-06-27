package NoteShare.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String salt;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Column(length = 100)
    private String name;

    @Column(length = 500)
    private String avatarUrl;

    @Column(name = "token_invalid_before")
    private LocalDateTime tokenInvalidBefore;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}