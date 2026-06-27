package NoteShare.backend.service;

import NoteShare.backend.dto.ChangePasswordRequestDTO;
import NoteShare.backend.dto.UpdateProfileRequestDTO;
import NoteShare.backend.dto.UserResponseDTO;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.InvalidPasswordException;
import NoteShare.backend.exception.UserNotFoundException;
import NoteShare.backend.repository.UserRepository;
import NoteShare.backend.security.HashUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock HashUtil hashUtil;
    @Mock StorageService storageService;

    @InjectMocks UserService userService;

    private User user() {
        return User.builder()
                .id(1L).email("a@x.com").username("alice")
                .name("Alice").salt("salt").passwordHash("hash")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getMe_returns_user_dto() {
        User u = user();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));

        UserResponseDTO result = userService.getMe("a@x.com");

        assertThat(result.email()).isEqualTo("a@x.com");
        assertThat(result.username()).isEqualTo("alice");
        assertThat(result.name()).isEqualTo("Alice");
    }

    @Test
    void getMe_throws_404_when_not_found() {
        when(userRepository.findByEmail("ghost@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getMe("ghost@x.com"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void updateProfile_changes_name() {
        User u = user();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));

        UserResponseDTO result = userService.updateProfile("a@x.com",
                new UpdateProfileRequestDTO("Nova Alice"));

        assertThat(result.name()).isEqualTo("Nova Alice");
    }

    @Test
    void changePassword_updates_hash_and_salt_and_invalidates_tokens() {
        User u = user();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));
        when(hashUtil.hashPassword("oldpass", "salt")).thenReturn("hash");
        when(hashUtil.generateSalt()).thenReturn("new-salt");
        when(hashUtil.hashPassword("newpass12", "new-salt")).thenReturn("new-hash");

        userService.changePassword("a@x.com",
                new ChangePasswordRequestDTO("oldpass", "newpass12"));

        assertThat(u.getSalt()).isEqualTo("new-salt");
        assertThat(u.getPasswordHash()).isEqualTo("new-hash");
        assertThat(u.getTokenInvalidBefore()).isNotNull();
    }

    @Test
    void changePassword_throws_when_old_password_wrong() {
        User u = user();
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));
        when(hashUtil.hashPassword("wrong", "salt")).thenReturn("wrong-hash");

        assertThatThrownBy(() ->
                userService.changePassword("a@x.com",
                        new ChangePasswordRequestDTO("wrong", "newpass12")))
                .isInstanceOf(InvalidPasswordException.class);
    }
}
