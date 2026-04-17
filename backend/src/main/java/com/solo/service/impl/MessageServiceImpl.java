package com.solo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.entity.Conversation;
import com.solo.entity.Message;
import com.solo.mapper.ConversationMapper;
import com.solo.mapper.MessageMapper;
import com.solo.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final MessageMapper messageMapper;
    private final ConversationMapper conversationMapper;

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, false);

        return messageMapper.selectCount(queryWrapper);
    }

    @Override
    public Long getConversationUnreadCount(Long conversationId, Long userId) {
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, false);

        return messageMapper.selectCount(queryWrapper);
    }

    @Override
    public IPage<Message> pageMessages(Long conversationId, int page, int size) {
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .orderByAsc(Message::getCreatedAt);

        return messageMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public void markConversationAsRead(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(404, "Conversation not found");
        }

        // 验证用户是会话的成员
        if (!conversation.getUser1Id().equals(userId) && !conversation.getUser2Id().equals(userId)) {
            throw new BusinessException(403, "You are not a member of this conversation");
        }

        // 批量更新该用户的未读消息为已读
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, false);

        Message messageUpdate = new Message();
        messageUpdate.setIsRead(true);
        messageMapper.update(messageUpdate, queryWrapper);
    }

    @Override
    public void sendMessage(Long conversationId, Long senderId, String content, String messageType) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(404, "Conversation not found");
        }

        // 验证发送者是会话的成员
        if (!conversation.getUser1Id().equals(senderId) && !conversation.getUser2Id().equals(senderId)) {
            throw new BusinessException(403, "You are not a member of this conversation");
        }

        // 确定接收者
        Long receiverId = conversation.getUser1Id().equals(senderId) ? conversation.getUser2Id() : conversation.getUser1Id();

        Message message = Message.builder()
                .conversationId(conversationId)
                .senderId(senderId)
                .receiverId(receiverId)
                .content(content)
                .messageType(messageType)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        messageMapper.insert(message);

        // 更新会话最后消息时间
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationMapper.updateById(conversation);
    }
}
