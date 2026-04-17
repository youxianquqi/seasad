package com.solo.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminIntegrationTest extends IntegrationTestBase {

    @Test
    void adminAuditAndBanFlowShouldWork() throws Exception {
        AuthContext student = registerStudent("StudentA");
        AuthContext organization = registerOrganization("OrgA");

        Map<String, Object> clubPayload = new HashMap<>();
        clubPayload.put("name", "Audit Club");
        clubPayload.put("school", "Test University");
        JsonNode clubCreated = readJson(mockMvc.perform(post("/clubs")
                        .header("Authorization", authHeader(student.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clubPayload)))
                .andExpect(status().isOk())
                .andReturn());
        Long clubId = clubCreated.path("data").path("id").asLong();

        Map<String, Object> recruitmentPayload = new HashMap<>();
        recruitmentPayload.put("type", "internship");
        recruitmentPayload.put("title", "Audit Recruitment");
        recruitmentPayload.put("description", "for audit");
        recruitmentPayload.put("deadline", futureDateTime());
        JsonNode recruitmentCreated = readJson(mockMvc.perform(post("/recruitments")
                        .header("Authorization", authHeader(organization.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recruitmentPayload)))
                .andExpect(status().isOk())
                .andReturn());
        Long recruitmentId = recruitmentCreated.path("data").path("id").asLong();

        String adminToken = adminToken();

        JsonNode pendingClubs = readJson(mockMvc.perform(get("/admin/clubs/pending")
                        .header("Authorization", authHeader(adminToken)))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(pendingClubs.path("data").size()).isEqualTo(1);

        JsonNode pendingRecruitments = readJson(mockMvc.perform(get("/admin/recruitments/pending")
                        .header("Authorization", authHeader(adminToken)))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(pendingRecruitments.path("data").size()).isEqualTo(1);

        mockMvc.perform(post("/admin/clubs/{id}/certification", clubId)
                        .header("Authorization", authHeader(adminToken))
                        .param("status", "approved"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/recruitments/{id}/audit", recruitmentId)
                        .header("Authorization", authHeader(adminToken))
                        .param("status", "approved"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/users/{id}/ban", student.userId())
                        .header("Authorization", authHeader(adminToken)))
                .andExpect(status().isOk());

        JsonNode bannedLogin = login(student.email(), student.password(), 403);
        assertThat(bannedLogin.path("code").asInt()).isEqualTo(403);
    }

    @Test
    void adminEndpointsShouldEnforceAuthAndRole() throws Exception {
        AuthContext student = registerStudent("StudentB");

        JsonNode anonymous = readJson(mockMvc.perform(get("/admin/users"))
                .andExpect(status().isUnauthorized())
                .andReturn());
        assertThat(anonymous.path("code").asInt()).isEqualTo(401);

        JsonNode forbidden = readJson(mockMvc.perform(get("/admin/users")
                        .header("Authorization", authHeader(student.token())))
                .andExpect(status().isForbidden())
                .andReturn());
        assertThat(forbidden.path("code").asInt()).isEqualTo(403);
    }
}
