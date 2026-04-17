package com.solo.controller;

import com.solo.common.ApiResponse;
import com.solo.common.Constants;
import com.solo.entity.Activity;
import com.solo.service.ActivityService;
import com.solo.utils.AuthUtils;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activities")
@AllArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    public ApiResponse<?> listActivities(@RequestParam(required = false) Long clubId) {
        List<Activity> activities;
        if (clubId != null) {
            activities = activityService.getClubActivities(clubId);
        } else {
            activities = activityService.getUpcomingActivities();
        }
        return ApiResponse.success(activities);
    }

    @GetMapping("/{id}")
    public ApiResponse<?> getActivityDetail(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        if (activity == null) {
            return ApiResponse.error(404, "Activity not found");
        }
        return ApiResponse.success(activity);
    }

    @PostMapping
    public ApiResponse<?> createActivity(@RequestBody Activity activity) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        Activity created = activityService.createActivity(activity, userId);
        return ApiResponse.success(created, "Activity created successfully");
    }

    @PostMapping("/{id}/register")
    public ApiResponse<?> registerActivity(@PathVariable Long id) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        activityService.registerActivity(id, userId);
        return ApiResponse.success(null, "Activity registration successful");
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<?> cancelRegistration(@PathVariable Long id) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        activityService.cancelRegistration(id, userId);
        return ApiResponse.success(null, "Registration cancelled");
    }
}
