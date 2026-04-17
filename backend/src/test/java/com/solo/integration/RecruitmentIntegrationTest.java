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

class RecruitmentIntegrationTest extends IntegrationTestBase {

    @Test
    void recruitmentShouldBeVisibleAfterAdminAudit() throws Exception {
        AuthContext organization = registerOrganization("OrgA");
        AuthContext student = registerStudent("StudentA");

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "internship");
        payload.put("title", "Backend Intern");
        payload.put("description", "Recruiting");
        payload.put("deadline", futureDateTime());
        JsonNode created = readJson(mockMvc.perform(post("/recruitments")
                        .header("Authorization", authHeader(organization.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andReturn());
        Long recruitmentId = created.path("data").path("id").asLong();

        JsonNode listBeforeAudit = readJson(mockMvc.perform(get("/recruitments"))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(listBeforeAudit.path("data").isArray()).isTrue();
        assertThat(listBeforeAudit.path("data").size()).isEqualTo(0);

        JsonNode applyBeforeAudit = readJson(mockMvc.perform(post("/recruitments/{id}/apply", recruitmentId)
                        .header("Authorization", authHeader(student.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andReturn());
        assertThat(applyBeforeAudit.path("code").asInt()).isEqualTo(400);

        String adminToken = adminToken();
        mockMvc.perform(post("/admin/recruitments/{id}/audit", recruitmentId)
                        .header("Authorization", authHeader(adminToken))
                        .param("status", "approved"))
                .andExpect(status().isOk());

        JsonNode listAfterAudit = readJson(mockMvc.perform(get("/recruitments"))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(listAfterAudit.path("data").size()).isEqualTo(1);
        assertThat(listAfterAudit.path("data").get(0).path("id").asLong()).isEqualTo(recruitmentId);

        JsonNode applyAfterAudit = readJson(mockMvc.perform(post("/recruitments/{id}/apply", recruitmentId)
                        .header("Authorization", authHeader(student.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(applyAfterAudit.path("code").asInt()).isEqualTo(200);
    }
}
