package com.solo.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClubIntegrationTest extends IntegrationTestBase {

    @Test
    void clubUpdateAndMemberManagementPermissionShouldWork() throws Exception {
        AuthContext owner = registerStudent("Owner");
        AuthContext member = registerStudent("Member");

        Map<String, Object> clubPayload = new HashMap<>();
        clubPayload.put("name", "Tech Club");
        clubPayload.put("school", "Test University");
        clubPayload.put("description", "Club Desc");
        JsonNode created = readJson(mockMvc.perform(post("/clubs")
                        .header("Authorization", authHeader(owner.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clubPayload)))
                .andExpect(status().isOk())
                .andReturn());
        Long clubId = created.path("data").path("id").asLong();

        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("description", "Hacked Description");
        JsonNode forbiddenUpdate = readJson(mockMvc.perform(put("/clubs/{id}", clubId)
                        .header("Authorization", authHeader(member.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isForbidden())
                .andReturn());
        assertThat(forbiddenUpdate.path("code").asInt()).isEqualTo(403);

        mockMvc.perform(post("/clubs/{id}/join", clubId)
                        .header("Authorization", authHeader(member.token())))
                .andExpect(status().isOk());

        mockMvc.perform(post("/clubs/{id}/members/{memberUserId}/role", clubId, member.userId())
                        .header("Authorization", authHeader(owner.token()))
                        .param("role", "admin"))
                .andExpect(status().isOk());

        Map<String, Object> adminUpdatePayload = new HashMap<>();
        adminUpdatePayload.put("description", "Updated By Admin");
        JsonNode adminUpdate = readJson(mockMvc.perform(put("/clubs/{id}", clubId)
                        .header("Authorization", authHeader(member.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminUpdatePayload)))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(adminUpdate.path("data").path("description").asText()).isEqualTo("Updated By Admin");

        JsonNode removeOwner = readJson(mockMvc.perform(delete("/clubs/{id}/members/{memberUserId}", clubId, owner.userId())
                        .header("Authorization", authHeader(member.token())))
                .andExpect(status().isBadRequest())
                .andReturn());
        assertThat(removeOwner.path("code").asInt()).isEqualTo(400);
    }
}
