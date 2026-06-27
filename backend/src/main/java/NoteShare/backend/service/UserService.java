package NoteShare.backend.service;

import NoteShare.backend.dto.ChangePasswordRequestDTO;
import NoteShare.backend.dto.UpdateProfileRequestDTO;
import NoteShare.backend.dto.UserResponseDTO;
import NoteShare.backend.entity.User;
import NoteShare.backend.exception.InvalidPasswordException;
import NoteShare.backend.exception.UserNotFoundException;
import NoteShare.backend.repository.UserRepository;
import NoteShare.backend.security.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final HashUtil hashUtil;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public UserResponseDTO getMe(String email) {
        return toDto(require(email));
    }

    @Transactional
    public UserResponseDTO updateProfile(String email, UpdateProfileRequestDTO req) {
        User user = require(email);
        user.setName(req.name().trim());
        return toDto(user);
    }

    @Transactional
    public UserResponseDTO updateAvatar(String email, MultipartFile file) {
        String url = storageService.store(file);
        User user = require(email);
        user.setAvatarUrl(url);
        return toDto(user);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequestDTO req) {
        User user = require(email);

        String oldHashed = hashUtil.hashPassword(req.oldPassword(), user.getSalt());
        if (!oldHashed.equals(user.getPasswordHash())) {
            throw new InvalidPasswordException();
        }

        String newSalt = hashUtil.generateSalt();
        user.setSalt(newSalt);
        user.setPasswordHash(hashUtil.hashPassword(req.newPassword(), newSalt));
        user.setTokenInvalidBefore(java.time.LocalDateTime.now());
    }

    private User require(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    private UserResponseDTO toDto(User u) {
        return new UserResponseDTO(
                u.getId(), u.getEmail(), u.getUsername(), u.getName(), u.getCreatedAt(), u.getAvatarUrl()
        );
    }
}
