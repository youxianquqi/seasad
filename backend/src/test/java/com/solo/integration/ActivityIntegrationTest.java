package com.solo.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ActivityIntegrationTest extends IntegrationTestBase {

    @Test
    void activityPublishPermissionAndRegisterFlowShouldWork() throws Exception {
        AuthContext owner = registerStudent("Owner");
        AuthContext outsider = registerStudent("Outsider");

        Map<String, Object> clubPayload = new HashMap<>();
        clubPayload.put("name", "Activity Club");
        clubPayload.put("school", "Test University");
        JsonNode clubCreated = readJson(mockMvc.perform(post("/clubs")
                        .header("Authorization", authHeader(owner.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clubPayload)))
                .andExpect(status().isOk())
                .andReturn());
        Long clubId = clubCreated.path("data").path("id").asLong();

        Map<String, Object> activityPayload = new HashMap<>();
        activityPayload.put("clubId", clubId);
        activityPayload.put("title", "Spring Camp");
        activityPayload.put("description", "Camp");
        activityPayload.put("startTime", futureDateTime());
        activityPayload.put("endTime", futureDateTime());
        activityPayload.put("capacity", 20);

        JsonNode forbidden = readJson(mockMvc.perform(post("/activities")
                        .header("Authorization", authHeader(outsider.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activityPayload)))
                .andExpect(status().isForbidden())
                .andReturn());
        assertThat(forbidden.path("code").asInt()).isEqualTo(403);

        JsonNode created = readJson(mockMvc.perform(post("/activities")
                        .header("Authorization", authHeader(owner.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activityPayload)))
                .andExpect(status().isOk())
                .andReturn());
        Long activityId = created.path("data").path("id").asLong();

        mockMvc.perform(post("/activities/{id}/register", activityId)
                        .header("Authorization", authHeader(outsider.token())))
                .andExpect(status().isOk());

        JsonNode cancel = readJson(mockMvc.perform(post("/activities/{id}/cancel", activityId)
                        .header("Authorization", authHeader(outsider.token())))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(cancel.path("code").asInt()).isEqualTo(200);
    }
}
