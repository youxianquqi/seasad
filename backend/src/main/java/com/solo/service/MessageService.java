package com.solo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.Message;

import java.util.Map;

public interface MessageService extends IService<Message> {
    /**
     * 获取消息未读总数
     */
    Long getUnreadCount(Long userId);

    /**
     * 获取会话未读数
     */
    Long getConversationUnreadCount(Long conversationId, Long userId);

    /**
     * 分页获取会话消息
     */
    IPage<Message> pageMessages(Long conversationId, int page, int size);

    /**
     * 标记会话的所有消息为已读
     */
    void markConversationAsRead(Long conversationId, Long userId);

    /**
     * 发送消息
     */
    void sendMessage(Long conversationId, Long senderId, String content, String messageType);
}
