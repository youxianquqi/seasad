package com.solo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.entity.Notification;
import com.solo.mapper.NotificationMapper;
import com.solo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public IPage<Notification> pageUserNotifications(Long userId, int page, int size) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreatedAt);

        return notificationMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new BusinessException(404, "Notification not found");
        }

        // 验证通知属于该用户
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(403, "Forbidden");
        }

        notification.setIsRead(true);
        notificationMapper.updateById(notification);
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> updateWrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false);

        Notification notification = new Notification();
        notification.setIsRead(true);
        notificationMapper.update(notification, updateWrapper);
    }

    @Override
    public void createNotification(Long userId, String type, String title, String content,
                                   String bizType, Long bizId) {
        Notification notification = Notification.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .content(content)
                .bizType(bizType)
                .bizId(bizId)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        notificationMapper.insert(notification);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false);

        return notificationMapper.selectCount(queryWrapper);
    }
}
