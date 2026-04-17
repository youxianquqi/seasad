package com.solo.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTestBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanupDatabase() {
        jdbcTemplate.update("DELETE FROM message");
        jdbcTemplate.update("DELETE FROM conversation");
        jdbcTemplate.update("DELETE FROM recruitment_application");
        jdbcTemplate.update("DELETE FROM recruitment");
        jdbcTemplate.update("DELETE FROM activity_registration");
        jdbcTemplate.update("DELETE FROM activity");
        jdbcTemplate.update("DELETE FROM knowledge_article");
        jdbcTemplate.update("DELETE FROM club_member");
        jdbcTemplate.update("DELETE FROM club");
        jdbcTemplate.update("DELETE FROM `user` WHERE role <> 'admin'");
    }

    protected AuthContext registerStudent(String nickname) throws Exception {
        String email = randomEmail("student");
        String password = "12345678";
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", email);
        payload.put("password", password);
        payload.put("nickname", nickname);
        payload.put("role", "student");
        payload.put("school", "Test University");
        JsonNode root = postJson("/auth/register", payload, 200);
        return extractAuthContext(root, email, password);
    }

    protected AuthContext registerOrganization(String nickname) throws Exception {
        String email = randomEmail("org");
        String password = "12345678";
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", email);
        payload.put("password", password);
        payload.put("nickname", nickname);
        payload.put("role", "organization");
        payload.put("orgType", "enterprise");
        JsonNode root = postJson("/auth/register", payload, 200);
        return extractAuthContext(root, email, password);
    }

    protected JsonNode login(String email, String password, int expectedStatus) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", email);
        payload.put("password", password);
        return postJson("/auth/login", payload, expectedStatus);
    }

    protected String adminToken() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", "admin@solo.local");
        payload.put("password", "admin123456");
        JsonNode root = postJson("/auth/login", payload, 200);
        return root.path("data").path("token").asText();
    }

    protected JsonNode postJson(String path, Object body, int expectedStatus) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus))
                .andReturn();
        return readJson(result);
    }

    protected JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    protected String authHeader(String token) {
        return "Bearer " + token;
    }

    protected String randomEmail(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().replace("-", "") + "@test.local";
    }

    protected String futureDateTime() {
        return LocalDateTime.now().plusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    protected AuthContext extractAuthContext(JsonNode root, String email, String password) {
        JsonNode data = root.path("data");
        return new AuthContext(data.path("token").asText(), data.path("user").path("id").asLong(), email, password);
    }

    protected record AuthContext(String token, Long userId, String email, String password) {
    }
}
