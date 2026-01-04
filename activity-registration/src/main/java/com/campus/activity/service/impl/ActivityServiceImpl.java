package com.campus.activity.service.impl;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.repository.ActivityRepository;
import com.campus.activity.repository.RegistrationRepository;
import com.campus.activity.service.ActivityService;
import com.campus.activity.util.QRCodeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;
    private final QRCodeUtil qrCodeUtil;

    @Override
    public List<Activity> getAllActivities() {
        return activityRepository.findByStatusOrderByActivityTimeDesc(1);
    }

    @Override
    public List<Activity> getAvailableActivities() {
        return activityRepository.findAvailableActivities(LocalDateTime.now());
    }

    @Override
    public Activity getActivityById(Long activityId) {
        System.out.println("=== getActivityById 开始 ===");
        System.out.println("请求的活动ID: " + activityId);
        
        if (activityId == null) {
            System.out.println("活动ID为null，返回null");
            return null;
        }
        
        Optional<Activity> activityWithRegistrations = activityRepository.findByIdWithRegistrations(activityId);
        System.out.println("findByIdWithRegistrations结果: " + (activityWithRegistrations.isPresent() ? "找到活动" : "未找到活动"));
        
        if (activityWithRegistrations.isPresent()) {
            Activity activity = activityWithRegistrations.get();
            System.out.println("找到活动: " + activity);
            System.out.println("=== getActivityById 结束 ===");
            return activity;
        }
        
        Optional<Activity> activityWithoutRegistrations = activityRepository.findById(activityId);
        System.out.println("findById结果: " + (activityWithoutRegistrations.isPresent() ? "找到活动" : "未找到活动"));
        
        if (activityWithoutRegistrations.isPresent()) {
            Activity activity = activityWithoutRegistrations.get();
            System.out.println("找到活动: " + activity);
            System.out.println("=== getActivityById 结束 ===");
            return activity;
        }
        
        System.out.println("活动ID无效: " + activityId);
        System.out.println("=== getActivityById 结束 ===");
        throw new RuntimeException("活动不存在");
    }

    @Override
    @Transactional
    public Activity createActivity(Activity activity) {
        // 设置默认值
        if (activity.getStatus() == null) {
            activity.setStatus(1);
        }
        if (activity.getMaxParticipants() == null) {
            activity.setMaxParticipants(0);
        }
        activity.setCreatedAt(LocalDateTime.now());

        return activityRepository.save(activity);
    }

    @Override
    @Transactional
    public Activity updateActivity(Long activityId, Activity activity) {
        Activity existingActivity = getActivityById(activityId);

        // 更新字段
        existingActivity.setTitle(activity.getTitle());
        existingActivity.setDescription(activity.getDescription());
        existingActivity.setActivityTime(activity.getActivityTime());
        existingActivity.setLocation(activity.getLocation());
        existingActivity.setMaxParticipants(activity.getMaxParticipants());
        existingActivity.setRegistrationDeadline(activity.getRegistrationDeadline());

        return activityRepository.save(existingActivity);
    }

    @Override
    @Transactional
    public void deleteActivity(Long activityId) {
        Activity activity = getActivityById(activityId);
        activity.setStatus(2); // 标记为已结束
        activityRepository.save(activity);
    }

    @Override
    @Transactional
    public Registration registerActivity(Long activityId, String studentId,
                                         String studentName, String studentClass) {
        Activity activity = getActivityById(activityId);

        // 检查是否可报名
        if (!activity.isAvailable()) {
            throw new RuntimeException("活动已满或报名截止");
        }

        // 检查是否已报名
        Optional<Registration> existingRegistration =
                registrationRepository.findByActivityActivityIdAndStudentId(activityId, studentId);

        if (existingRegistration.isPresent()) {
            Registration registration = existingRegistration.get();
            if (registration.getStatus() == 0) {
                throw new RuntimeException("您已报名此活动");
            } else if (registration.getStatus() == 1) {
                throw new RuntimeException("您已签到此活动，无法重复报名");
            } else if (registration.getStatus() == 2) {
                // 之前取消过报名，重新激活报名
                registration.setStatus(0);
                registration.setRegistrationTime(LocalDateTime.now());
                registration.setStudentName(studentName);
                registration.setStudentClass(studentClass);
                registration.setCheckinTime(null); // 清除签到时间
                return registrationRepository.save(registration);
            }
        }

        // 创建新的报名记录
        Registration registration = new Registration();
        registration.setActivity(activity);
        registration.setStudentId(studentId);
        registration.setStudentName(studentName);
        registration.setStudentClass(studentClass);
        registration.setRegistrationTime(LocalDateTime.now());
        registration.setStatus(0);

        return registrationRepository.save(registration);
    }

    @Override
    @Transactional
    public boolean checkin(Long activityId, String studentId) {
        Optional<Registration> registrationOpt =
                registrationRepository.findByActivityActivityIdAndStudentId(activityId, studentId);

        if (registrationOpt.isEmpty()) {
            throw new RuntimeException("未找到报名记录");
        }

        Registration registration = registrationOpt.get();
        if (registration.getStatus() == 1) {
            throw new RuntimeException("已签到");
        }

        // 直接更新数据库，避免触发Activity实体的复杂操作
        registrationRepository.updateCheckinStatus(registration.getRegistrationId(), 1, LocalDateTime.now());
        
        return true;
    }

    @Override
    public String generateQRCode(Long activityId) {
        // 生成包含活动ID的二维码URL，扫码后跳转到签到页面
        String checkinUrl = String.format("http://localhost:8080/activity/qr-checkin?activityId=%d", activityId);
        try {
            return qrCodeUtil.generateQRCodeBase64(checkinUrl);
        } catch (Exception e) {
            log.error("生成二维码失败", e);
            throw new RuntimeException("生成二维码失败");
        }
    }

    @Override
    @Transactional
    public void cancelRegistration(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        registration.setStatus(2); // 标记为已取消
        registrationRepository.save(registration);
    }

    @Override
    @Transactional
    public void cancelRegistrationByStudent(Long activityId, String studentId) {
        Optional<Registration> registrationOpt =
                registrationRepository.findByActivityActivityIdAndStudentId(activityId, studentId);

        if (registrationOpt.isEmpty()) {
            throw new RuntimeException("未找到报名记录");
        }

        Registration registration = registrationOpt.get();
        if (registration.getStatus() == 1) {
            throw new RuntimeException("已签到，无法取消报名");
        }

        registration.setStatus(2); // 标记为已取消
        registrationRepository.save(registration);
    }

    @Override
    @Transactional
    public void cancelRegistrationByOrganizer(Long activityId, String studentId, Long organizerId) {
        // 验证权限
        Activity activity = getActivityById(activityId);
        if (!activity.getOrganizerId().equals(organizerId)) {
            throw new RuntimeException("无权取消此活动的报名");
        }

        Optional<Registration> registrationOpt =
                registrationRepository.findByActivityActivityIdAndStudentId(activityId, studentId);

        if (registrationOpt.isEmpty()) {
            throw new RuntimeException("未找到该学生的报名记录");
        }

        Registration registration = registrationOpt.get();
        if (registration.getStatus() == 2) {
            throw new RuntimeException("该学生已取消报名");
        }

        registration.setStatus(2); // 标记为已取消
        registrationRepository.save(registration);
    }

    @Override
    public List<Registration> getRegistrationsByActivity(Long activityId) {
        return registrationRepository.findByActivityActivityId(activityId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Activity> getRegisteredActivities(String studentId) {
        // 查询学生的报名记录（已预加载Activity）
        List<Registration> registrations = registrationRepository.findByStudentId(studentId);
        // 只返回状态为已报名（0）或已签到（1）的活动，排除已取消（2）的活动
        return registrations.stream()
                .filter(registration -> registration.getStatus() != 2) // 排除已取消的
                .map(Registration::getActivity)
                .filter(activity -> activity != null)
                .distinct()
                .toList();
    }

    @Override
    public boolean isRegistered(Long activityId, String studentId) {
        Optional<Registration> registrationOpt = registrationRepository.findByActivityActivityIdAndStudentId(activityId, studentId);
        
        // 只有当报名记录存在且状态不是已取消(2)时，才认为是已报名
        if (registrationOpt.isPresent()) {
            Registration registration = registrationOpt.get();
            // 状态0: 已报名, 状态1: 已签到, 状态2: 已取消
            log.info("isRegistered check: activityId={}, studentId={}, status={}", activityId, studentId, registration.getStatus());
            return registration.getStatus() != 2;
        }
        
        log.info("isRegistered check: activityId={}, studentId={}, no registration found", activityId, studentId);
        return false;
    }

    @Override
    public List<Activity> getActivitiesByOrganizer(Long organizerId) {
        System.out.println("=== getActivitiesByOrganizer 开始 ===");
        System.out.println("查询组织者ID: " + organizerId);
        
        List<Activity> activities = activityRepository.findByOrganizerIdOrderByCreatedAtDesc(organizerId);
        System.out.println("查询到活动数量: " + activities.size());
        
        for (Activity activity : activities) {
            System.out.println("活动: ID=" + activity.getActivityId() + 
                             ", 标题=" + activity.getTitle() + 
                             ", 组织者ID=" + activity.getOrganizerId());
        }
        
        System.out.println("=== getActivitiesByOrganizer 结束 ===");
        return activities;
    }

    @Override
    public Map<String, Object> getActivityStatistics(Long activityId) {
        Activity activity = getActivityById(activityId);

        Long totalRegistrations = registrationRepository.countByActivityActivityId(activityId);
        Long checkins = registrationRepository.countCheckinsByActivity(activityId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("activity", activity);
        stats.put("totalRegistrations", totalRegistrations);
        stats.put("checkins", checkins);
        stats.put("checkinRate", totalRegistrations > 0 ?
                (double) checkins / totalRegistrations * 100 : 0);
        stats.put("remainingSlots", activity.getMaxParticipants() == 0 ? 
                -1 : Math.max(0, activity.getMaxParticipants() - totalRegistrations.intValue()));

        return stats;
    }

    @Override
    public Map<String, Object> getSystemStatistics() {
        long totalActivities = activityRepository.count();
        long activeActivities = activityRepository.findByStatusOrderByActivityTimeDesc(1).size();
        long totalRegistrations = registrationRepository.count();
        long totalCheckins = registrationRepository.countAllCheckins();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalActivities", totalActivities);
        stats.put("activeActivities", activeActivities);
        stats.put("totalRegistrations", totalRegistrations);
        stats.put("totalCheckins", totalCheckins);
        stats.put("overallCheckinRate", totalRegistrations > 0 ?
                (double) totalCheckins / totalRegistrations * 100 : 0);

        return stats;
    }

    @Override
    public Map<String, Long> getDailyRegistrations(int days) {
        Map<String, Long> dailyStats = new HashMap<>();
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(days);

        List<Registration> registrations = registrationRepository.findAll().stream()
                .filter(r -> r.getRegistrationTime() != null &&
                        r.getRegistrationTime().isAfter(startDate) &&
                        r.getRegistrationTime().isBefore(endDate))
                .toList();

        for (Registration reg : registrations) {
            String dateKey = reg.getRegistrationTime().toLocalDate().toString();
            dailyStats.put(dateKey, dailyStats.getOrDefault(dateKey, 0L) + 1);
        }

        return dailyStats;
    }
}