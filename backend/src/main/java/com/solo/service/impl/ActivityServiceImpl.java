package com.solo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.Activity;
import com.solo.entity.ActivityRegistration;
import com.solo.entity.Club;
import com.solo.entity.ClubMember;
import com.solo.mapper.ActivityMapper;
import com.solo.mapper.ActivityRegistrationMapper;
import com.solo.mapper.ClubMapper;
import com.solo.mapper.ClubMemberMapper;
import com.solo.service.ActivityService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    private final ActivityRegistrationMapper activityRegistrationMapper;
    private final ClubMapper clubMapper;
    private final ClubMemberMapper clubMemberMapper;

    @Override
    public Activity createActivity(Activity activity, Long operatorUserId) {
        if (activity.getClubId() == null) {
            throw new BusinessException("clubId is required");
        }
        if (activity.getTitle() == null || activity.getTitle().isBlank()) {
            throw new BusinessException("title is required");
        }
        Club club = clubMapper.selectById(activity.getClubId());
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        ClubMember membership = clubMemberMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember>()
                        .eq("club_id", activity.getClubId())
                        .eq("user_id", operatorUserId)
        );
        boolean isOwner = operatorUserId.equals(club.getOwnerId());
        boolean isClubAdmin = membership != null && "admin".equals(membership.getRole());
        if (!isOwner && !isClubAdmin) {
            throw new BusinessException(403, "Only club owner/admin can publish activities");
        }
        if (activity.getStartTime() != null && activity.getEndTime() != null
                && activity.getEndTime().isBefore(activity.getStartTime())) {
            throw new BusinessException("endTime must be after startTime");
        }
        activity.setCreatedAt(LocalDateTime.now());
        activity.setUpdatedAt(LocalDateTime.now());
        activity.setStatus(Constants.ACTIVITY_STATUS_PUBLISHED);
        activity.setRegisteredCount(0);
        save(activity);
        return activity;
    }

    @Override
    public List<Activity> getClubActivities(Long clubId) {
        return lambdaQuery().eq(Activity::getClubId, clubId).list();
    }

    @Override
    public List<Activity> getUpcomingActivities() {
        return lambdaQuery()
                .eq(Activity::getStatus, Constants.ACTIVITY_STATUS_PUBLISHED)
                .orderByAsc(Activity::getStartTime)
                .list();
    }

    @Override
    public void registerActivity(Long activityId, Long userId) {
        Activity activity = getById(activityId);
        if (activity == null) {
            throw new BusinessException(404, "Activity not found");
        }
        boolean exists = activityRegistrationMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityRegistration>()
                        .eq("activity_id", activityId)
                        .eq("user_id", userId)
                        .eq("status", Constants.ACTIVITY_REGISTRATION_REGISTERED)
        ) > 0;
        if (exists) {
            return;
        }
        Integer capacity = activity.getCapacity();
        int registered = activity.getRegisteredCount() == null ? 0 : activity.getRegisteredCount();
        if (capacity != null && capacity > 0 && registered >= capacity) {
            throw new BusinessException(400, "Activity is full");
        }
        activityRegistrationMapper.insert(ActivityRegistration.builder()
                .activityId(activityId)
                .userId(userId)
                .status(Constants.ACTIVITY_REGISTRATION_REGISTERED)
                .createdAt(LocalDateTime.now())
                .build());
        activity.setRegisteredCount(registered + 1);
        activity.setUpdatedAt(LocalDateTime.now());
        updateById(activity);
    }

    @Override
    public void cancelRegistration(Long activityId, Long userId) {
        ActivityRegistration registration = activityRegistrationMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ActivityRegistration>()
                        .eq("activity_id", activityId)
                        .eq("user_id", userId)
                        .eq("status", Constants.ACTIVITY_REGISTRATION_REGISTERED)
        );
        if (registration == null) {
            return;
        }
        registration.setStatus(Constants.ACTIVITY_REGISTRATION_CANCELLED);
        activityRegistrationMapper.updateById(registration);
        Activity activity = getById(activityId);
        if (activity != null) {
            int count = activity.getRegisteredCount() == null ? 0 : activity.getRegisteredCount();
            activity.setRegisteredCount(Math.max(0, count - 1));
            activity.setUpdatedAt(LocalDateTime.now());
            updateById(activity);
        }
    }
}
