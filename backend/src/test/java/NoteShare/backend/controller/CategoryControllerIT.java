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
class CategoryControllerIT {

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

    private String bearer;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        String salt = hashUtil.generateSalt();
        userRepository.save(User.builder()
                .email("alice@x.com").username("alice")
                .salt(salt).passwordHash(hashUtil.hashPassword("pass", salt))
                .build());
        bearer = "Bearer " + jwtUtil.generateToken("alice@x.com");
    }

    @Test
    void create_then_list_then_update_then_delete() throws Exception {
        // CREATE
        String createBody = """
                {"name":"Java","color":"#FF0000"}
                """;
        String location = mockMvc.perform(post("/api/categories")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.color").value("#FF0000"))
                .andReturn().getResponse().getHeader("Location");

        String id = location.substring(location.lastIndexOf('/') + 1);

        // LIST
        mockMvc.perform(get("/api/categories").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Java"));

        // UPDATE
        String updateBody = """
                {"name":"Kotlin","color":"#00FF00"}
                """;
        mockMvc.perform(put("/api/categories/" + id)
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kotlin"));

        // DELETE
        mockMvc.perform(delete("/api/categories/" + id)
                        .header("Authorization", bearer))
                .andExpect(status().isNoContent());

        // LIST (empty)
        mockMvc.perform(get("/api/categories").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void duplicate_category_name_returns_409() throws Exception {
        String body = """
                {"name":"Java","color":"#FF0000"}
                """;
        mockMvc.perform(post("/api/categories")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalid_color_format_returns_400() throws Exception {
        String body = """
                {"name":"Bad","color":"red"}
                """;
        mockMvc.perform(post("/api/categories")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
