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

class MessageIntegrationTest extends IntegrationTestBase {

    @Test
    void messagePermissionAndSendFlowShouldWork() throws Exception {
        AuthContext alice = registerStudent("Alice");
        AuthContext bob = registerStudent("Bob");
        AuthContext eve = registerStudent("Eve");

        Map<String, Object> startPayload = new HashMap<>();
        startPayload.put("targetUserId", bob.userId());
        startPayload.put("sceneType", "recruitment");
        startPayload.put("sceneId", 1001L);

        JsonNode started = readJson(mockMvc.perform(post("/messages/conversations/start")
                        .header("Authorization", authHeader(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startPayload)))
                .andExpect(status().isOk())
                .andReturn());
        Long conversationId = started.path("data").path("id").asLong();

        JsonNode eveForbidden = readJson(mockMvc.perform(get("/messages/{conversationId}", conversationId)
                        .header("Authorization", authHeader(eve.token())))
                .andExpect(status().isForbidden())
                .andReturn());
        assertThat(eveForbidden.path("code").asInt()).isEqualTo(403);

        JsonNode blankMessage = readJson(mockMvc.perform(post("/messages/{conversationId}/send", conversationId)
                        .header("Authorization", authHeader(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andReturn());
        assertThat(blankMessage.path("code").asInt()).isEqualTo(400);

        JsonNode sent = readJson(mockMvc.perform(post("/messages/{conversationId}/send", conversationId)
                        .header("Authorization", authHeader(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"hello\"}"))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(sent.path("code").asInt()).isEqualTo(200);

        JsonNode history = readJson(mockMvc.perform(get("/messages/{conversationId}", conversationId)
                        .header("Authorization", authHeader(bob.token())))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(history.path("data").size()).isEqualTo(1);
    }

    @Test
    void messageEndpointsShouldRejectAnonymous() throws Exception {
        JsonNode noAuth = readJson(mockMvc.perform(get("/messages/conversations"))
                .andExpect(status().isUnauthorized())
                .andReturn());
        assertThat(noAuth.path("code").asInt()).isEqualTo(401);
    }
}
