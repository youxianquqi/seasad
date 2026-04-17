package com.solo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.solo.common.ApiResponse;
import com.solo.entity.Notification;
import com.solo.entity.User;
import com.solo.service.NotificationService;
import com.solo.service.UserService;
import com.solo.utils.AuthUtils;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class UserController {

    private final UserService userService;
    private final NotificationService notificationService;

    @GetMapping("/profile")
    public ApiResponse<?> getProfile() {
        Long userId = AuthUtils.currentUserId();
        return ApiResponse.success(userService.getUserById(userId));
    }

    @PutMapping("/profile")
    public ApiResponse<?> updateProfile(@RequestBody User user) {
        Long userId = AuthUtils.currentUserId();
        User updated = userService.updateProfile(userId, user);
        return ApiResponse.success(updated, "Profile updated");
    }

    @GetMapping("/notifications")
    public ApiResponse<?> getNotifications(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        Long userId = AuthUtils.currentUserId();
        IPage<Notification> notifications = notificationService.pageUserNotifications(userId, page, size);
        return ApiResponse.success(notifications, "Notifications");
    }

    @PostMapping("/notifications/{id}/read")
    public ApiResponse<?> markNotificationAsRead(@PathVariable Long id) {
        Long userId = AuthUtils.currentUserId();
        notificationService.markAsRead(id, userId);
        return ApiResponse.success(null, "Notification marked as read");
    }

    @PostMapping("/notifications/read-all")
    public ApiResponse<?> markAllNotificationsAsRead() {
        Long userId = AuthUtils.currentUserId();
        notificationService.markAllAsRead(userId);
        return ApiResponse.success(null, "All notifications marked as read");
    }

    @GetMapping("/notifications/unread-count")
    public ApiResponse<?> getUnreadNotificationCount() {
        Long userId = AuthUtils.currentUserId();
        Long count = notificationService.getUnreadCount(userId);
        return ApiResponse.success(count, "Unread count");
    }
}
