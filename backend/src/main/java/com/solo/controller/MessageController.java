package com.solo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.solo.common.ApiResponse;
import com.solo.common.BusinessException;
import com.solo.entity.Conversation;
import com.solo.entity.Message;
import com.solo.mapper.ConversationMapper;
import com.solo.mapper.MessageMapper;
import com.solo.service.MessageService;
import com.solo.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final MessageService messageService;

    @GetMapping("/conversations")
    public ApiResponse<?> getConversations() {
        Long userId = AuthUtils.currentUserId();
        List<Conversation> conversations = conversationMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Conversation>()
                        .and(q -> q.eq("user1_id", userId).or().eq("user2_id", userId))
                        .orderByDesc("last_message_at")
        );
        return ApiResponse.success(conversations, "Conversations");
    }

    @PostMapping("/conversations/start")
    public ApiResponse<?> startConversation(@RequestBody Map<String, Object> payload) {
        Long userId = AuthUtils.currentUserId();
        Long targetUserId = Long.valueOf(String.valueOf(payload.get("targetUserId")));
        if (userId.equals(targetUserId)) {
            throw new BusinessException(400, "Cannot start conversation with yourself");
        }
        String sceneType = String.valueOf(payload.getOrDefault("sceneType", "recruitment"));
        Long sceneId = payload.get("sceneId") == null ? null : Long.valueOf(String.valueOf(payload.get("sceneId")));

        Conversation existing = conversationMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Conversation>()
                        .and(q -> q
                                .and(a -> a.eq("user1_id", userId).eq("user2_id", targetUserId))
                                .or()
                                .and(a -> a.eq("user1_id", targetUserId).eq("user2_id", userId)))
                        .eq("scene_type", sceneType)
                        .eq("scene_id", sceneId)
        );
        if (existing != null) {
            return ApiResponse.success(existing, "Conversation started");
        }

        Conversation conversation = Conversation.builder()
                .user1Id(userId)
                .user2Id(targetUserId)
                .sceneType(sceneType)
                .sceneId(sceneId)
                .lastMessageAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
        conversationMapper.insert(conversation);
        return ApiResponse.success(conversation, "Conversation started");
    }

    @GetMapping("/{conversationId}")
    public ApiResponse<?> getMessageHistory(@PathVariable Long conversationId) {
        Long userId = AuthUtils.currentUserId();
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(404, "Conversation not found");
        }
        if (!userId.equals(conversation.getUser1Id()) && !userId.equals(conversation.getUser2Id())) {
            throw new BusinessException(403, "No permission");
        }
        List<Message> messages = messageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Message>()
                        .eq("conversation_id", conversationId)
                        .orderByAsc("created_at")
        );
        // 标记会话消息为已读
        messageService.markConversationAsRead(conversationId, userId);
        return ApiResponse.success(messages, "Message history");
    }

    @GetMapping("/unread/count")
    public ApiResponse<?> getUnreadCount() {
        Long userId = AuthUtils.currentUserId();
        Long count = messageService.getUnreadCount(userId);
        return ApiResponse.success(count, "Unread count");
    }

    @PostMapping("/{conversationId}/send")
    public ApiResponse<?> sendMessage(@PathVariable Long conversationId, @RequestBody Map<String, Object> payload) {
        Long userId = AuthUtils.currentUserId();
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(404, "Conversation not found");
        }
        if (!userId.equals(conversation.getUser1Id()) && !userId.equals(conversation.getUser2Id())) {
            throw new BusinessException(403, "No permission");
        }
        Long receiverId = userId.equals(conversation.getUser1Id()) ? conversation.getUser2Id() : conversation.getUser1Id();
        String content = String.valueOf(payload.getOrDefault("content", ""));
        if (content.isBlank()) {
            throw new BusinessException(400, "Message content cannot be empty");
        }
        Message message = Message.builder()
                .conversationId(conversationId)
                .senderId(userId)
                .receiverId(receiverId)
                .content(content)
                .messageType("text")
                .isRead(Boolean.FALSE)
                .createdAt(LocalDateTime.now())
                .build();
        messageMapper.insert(message);
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationMapper.updateById(conversation);
        return ApiResponse.success(message, "Message sent");
    }
}
