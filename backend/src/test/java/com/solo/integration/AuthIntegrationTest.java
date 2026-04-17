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

class AuthIntegrationTest extends IntegrationTestBase {

    @Test
    void studentRegisterAndProfileShouldWork() throws Exception {
        AuthContext student = registerStudent("StudentA");

        JsonNode profile = readJson(mockMvc.perform(get("/user/profile")
                        .header("Authorization", authHeader(student.token())))
                .andExpect(status().isOk())
                .andReturn());

        assertThat(profile.path("code").asInt()).isEqualTo(200);
        assertThat(profile.path("data").path("role").asText()).isEqualTo("student");
    }

    @Test
    void organizationRegisterWithoutOrgTypeShouldFail() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", randomEmail("org_invalid"));
        payload.put("password", "12345678");
        payload.put("nickname", "OrgWithoutType");
        payload.put("role", "organization");

        JsonNode response = readJson(mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andReturn());

        assertThat(response.path("code").asInt()).isEqualTo(400);
        assertThat(response.path("message").asText()).contains("orgType");
    }
}
