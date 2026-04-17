package com.solo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.Activity;

import java.util.List;

public interface ActivityService extends IService<Activity> {
    Activity createActivity(Activity activity, Long operatorUserId);
    List<Activity> getClubActivities(Long clubId);
    List<Activity> getUpcomingActivities();
    void registerActivity(Long activityId, Long userId);
    void cancelRegistration(Long activityId, Long userId);
}
