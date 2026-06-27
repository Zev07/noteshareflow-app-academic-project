package NoteShare.backend.controller;

import NoteShare.backend.entity.User;
import NoteShare.backend.repository.UserRepository;
import NoteShare.backend.security.HashUtil;
import NoteShare.backend.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AuthControllerIT {

    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("noteshare_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("jwt.secret", () -> "test-secret-com-pelo-menos-32-bytes-aaaaaaaaaaaaaaaa");
    }

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired HashUtil hashUtil;
    @Autowired JwtUtil jwtUtil;

    @BeforeEach
    void clean() {
        userRepository.deleteAll();
    }

    @Test
    void register_then_login_flow() throws Exception {
        String registerBody = """
                {"email":"new@x.com","username":"newuser","password":"pass1234"}
                """;
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = """
                {"email":"new@x.com","password":"pass1234"}
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"));
    }

    @Test
    void register_duplicate_email_returns_409() throws Exception {
        String salt = hashUtil.generateSalt();
        userRepository.save(User.builder()
                .email("dup@x.com").username("existing")
                .salt(salt).passwordHash(hashUtil.hashPassword("p", salt))
                .build());

        String body = """
                {"email":"dup@x.com","username":"other","password":"pass1234"}
                """;
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void login_wrong_password_returns_401() throws Exception {
        String salt = hashUtil.generateSalt();
        userRepository.save(User.builder()
                .email("bob@x.com").username("bob")
                .salt(salt).passwordHash(hashUtil.hashPassword("correct", salt))
                .build());

        String body = """
                {"email":"bob@x.com","password":"wrong"}
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_revokes_token_and_subsequent_request_fails() throws Exception {
        String salt = hashUtil.generateSalt();
        userRepository.save(User.builder()
                .email("alice@x.com").username("alice")
                .salt(salt).passwordHash(hashUtil.hashPassword("pass", salt))
                .build());

        String bearer = "Bearer " + jwtUtil.generateToken("alice@x.com");

        // Token works before logout
        mockMvc.perform(get("/api/notes").header("Authorization", bearer))
                .andExpect(status().isOk());

        // Logout
        mockMvc.perform(post("/api/auth/logout").header("Authorization", bearer))
                .andExpect(status().isNoContent());

        // Token rejected after logout
        mockMvc.perform(get("/api/notes").header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void password_change_invalidates_old_token() throws Exception {
        String salt = hashUtil.generateSalt();
        userRepository.save(User.builder()
                .email("carol@x.com").username("carol")
                .salt(salt).passwordHash(hashUtil.hashPassword("oldpass1", salt))
                .build());

        String oldBearer = "Bearer " + jwtUtil.generateToken("carol@x.com");

        // Token works
        mockMvc.perform(get("/api/users/me").header("Authorization", oldBearer))
                .andExpect(status().isOk());

        // Change password
        Thread.sleep(1100); // ensure issuedAt of new token differs from tokenInvalidBefore
        String changeBody = """
                {"oldPassword":"oldpass1","newPassword":"newpass12"}
                """;
        mockMvc.perform(patch("/api/users/me/password")
                        .header("Authorization", oldBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changeBody))
                .andExpect(status().isNoContent());

        // Old token rejected
        mockMvc.perform(get("/api/users/me").header("Authorization", oldBearer))
                .andExpect(status().isUnauthorized());

        // New token works
        String newBearer = "Bearer " + jwtUtil.generateToken("carol@x.com");
        mockMvc.perform(get("/api/users/me").header("Authorization", newBearer))
                .andExpect(status().isOk());
    }
}
