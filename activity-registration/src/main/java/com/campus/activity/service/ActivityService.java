package com.campus.activity.service;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import java.util.List;
import java.util.Map;

public interface ActivityService {

    // 活动管理
    List<Activity> getAllActivities();
    List<Activity> getAvailableActivities();
    Activity getActivityById(Long activityId);
    Activity createActivity(Activity activity);
    Activity updateActivity(Long activityId, Activity activity);
    void deleteActivity(Long activityId);
    List<Activity> getActivitiesByOrganizer(Long organizerId);

    // 报名管理
    Registration registerActivity(Long activityId, String studentId,
                                  String studentName, String studentClass);
    void cancelRegistration(Long registrationId);
    void cancelRegistrationByStudent(Long activityId, String studentId);
    void cancelRegistrationByOrganizer(Long activityId, String studentId, Long organizerId);
    List<Registration> getRegistrationsByActivity(Long activityId);
    List<Activity> getRegisteredActivities(String studentId);
    boolean isRegistered(Long activityId, String studentId);

    // 签到管理
    String generateQRCode(Long activityId);
    boolean checkin(Long activityId, String studentId);

    // 数据统计
    Map<String, Object> getActivityStatistics(Long activityId);
    Map<String, Object> getSystemStatistics();
    Map<String, Long> getDailyRegistrations(int days);
}