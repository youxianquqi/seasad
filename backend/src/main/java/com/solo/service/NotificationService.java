package com.solo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.Notification;

public interface NotificationService extends IService<Notification> {
    /**
     * 分页查询用户通知
     */
    IPage<Notification> pageUserNotifications(Long userId, int page, int size);

    /**
     * 标记单条通知为已读
     */
    void markAsRead(Long notificationId, Long userId);

    /**
     * 标记所有通知为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 创建通知
     */
    void createNotification(Long userId, String type, String title, String content,
                          String bizType, Long bizId);

    /**
     * 获取未读通知数
     */
    Long getUnreadCount(Long userId);
}
