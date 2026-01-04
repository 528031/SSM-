package com.campus.activity.controller;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.entity.User;
import com.campus.activity.service.ActivityService;
import com.campus.activity.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final UserService userService;

    // 首页
    @GetMapping("/")
    public String index() {
        return "redirect:/activity/list";
    }

    // 活动列表页
    @GetMapping("/list")
    public String listActivities(Model model, HttpSession session) {
        List<Activity> activities = activityService.getAvailableActivities();
        Long userId = userService.getUserIdFromSession(session.getAttribute("userId"));
        String studentId = (String) session.getAttribute("studentId");

        model.addAttribute("activities", activities);
        model.addAttribute("studentId", studentId);
        model.addAttribute("userId", userId);
        model.addAttribute("now", java.time.LocalDateTime.now());
        model.addAttribute("session", session);
        return "activity/list";
    }

    // 活动详情页
    @GetMapping("/detail/{id}")
    public String activityDetail(@PathVariable Long id, Model model, HttpSession session) {
        Activity activity = activityService.getActivityById(id);
        Long userId = userService.getUserIdFromSession(session.getAttribute("userId"));
        String studentId = null;
        User user = null;

        boolean isRegistered = false;
        if (userId != null) {
            user = userService.getCurrentUser(userId);
            if (user != null) {
                studentId = user.getStudentId();
                isRegistered = activityService.isRegistered(id, studentId);
            }
        }

        model.addAttribute("activity", activity);
        model.addAttribute("isRegistered", isRegistered);
        model.addAttribute("studentId", studentId);
        model.addAttribute("userId", userId);
        model.addAttribute("user", user);
        return "activity/detail";
    }

    // 报名活动
    @PostMapping("/register/{id}")
    public String registerActivity(@PathVariable Long id,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Long userId = userService.getUserIdFromSession(session.getAttribute("userId"));
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            // 从数据库获取真实的用户信息，防止身份篡改
            User user = userService.getCurrentUser(userId);
            if (user == null) {
                throw new RuntimeException("用户信息不存在，请重新登录");
            }
            
            // 使用数据库中的真实用户信息进行报名
            String realStudentName = user.getName();
            String studentClass = user.getStudentClass();
            if (studentClass == null || studentClass.trim().isEmpty()) {
                studentClass = extractClassFromStudentId(user.getStudentId()); // 如果用户表没有班级信息，从学号提取
            }
            
            activityService.registerActivity(id, user.getStudentId(), realStudentName, studentClass);
            redirectAttributes.addFlashAttribute("message", "报名成功！");
            return "redirect:/activity/detail/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "报名失败：" + e.getMessage());
            return "redirect:/activity/detail/" + id;
        }
    }
    
    /**
     * 从学号中提取班级信息
     * 这是一个示例实现，实际项目中应该从用户表或其他数据源获取
     */
    private String extractClassFromStudentId(String studentId) {
        // 示例：从学号格式 "2021001" 提取班级信息
        if (studentId != null && studentId.length() >= 6) {
            String year = studentId.substring(0, 4);
            String classNum = studentId.substring(studentId.length() - 2);
            return year + "级" + classNum + "班";
        }
        return "未知班级";
    }

    // 查看我的报名
    @GetMapping("/my-registrations")
    public String myRegistrations(Model model, HttpSession session) {
        try {
            // 检查session中是否有用户信息
            Object sessionUserId = session.getAttribute("userId");
            System.out.println("Session userId: " + sessionUserId);
            
            if (sessionUserId == null) {
                System.out.println("用户未登录，重定向到登录页面");
                return "redirect:/login";
            }

            Long userId = userService.getUserIdFromSession(sessionUserId);
            System.out.println("解析后的用户ID: " + userId);
            
            if (userId == null) {
                System.out.println("用户ID无效，重定向到登录页面");
                return "redirect:/login";
            }

            User user = userService.getCurrentUser(userId);
            System.out.println("获取到的用户信息: " + user);
            
            if (user == null) {
                System.out.println("用户信息不存在，重定向到登录页面");
                return "redirect:/login";
            }

            System.out.println("用户 " + user.getStudentId() + " 的报名活动");
            List<Activity> registeredActivities = activityService.getRegisteredActivities(user.getStudentId());
            System.out.println("找到 " + registeredActivities.size() + " 个报名活动");
            
            model.addAttribute("activities", registeredActivities);
            return "activity/my-registrations";
        } catch (Exception e) {
            System.out.println("加载报名信息失败: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "加载报名信息失败：" + e.getMessage());
            return "activity/my-registrations";
        }
    }

    // 活动管理 - 我的活动列表（组织者）
    @GetMapping("/manage")
    public String manageActivities(Model model, HttpSession session) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }

        List<Activity> activities = activityService.getActivitiesByOrganizer(organizerId);
        model.addAttribute("activities", activities);
        return "activity/manage";
    }

    // 发布活动页面
    @GetMapping("/create")
    public String createActivityPage(Model model, HttpSession session) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }
        model.addAttribute("activity", new Activity());
        return "activity/form";
    }

    // 编辑活动页面
    @GetMapping("/edit/{id}")
    public String editActivityPage(@PathVariable Long id, Model model, HttpSession session) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }

        Activity activity = activityService.getActivityById(id);
        if (!activity.getOrganizerId().equals(organizerId)) {
            return "redirect:/activity/manage";
        }

        model.addAttribute("activity", activity);
        return "activity/form";
    }

    // 保存活动（创建或更新）
    @PostMapping("/save")
    public String saveActivity(@ModelAttribute Activity activity, HttpSession session) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }

        if (activity.getActivityId() == null) {
            // 创建新活动
            activity.setOrganizerId(organizerId);
            activityService.createActivity(activity);
        } else {
            // 更新活动
            Activity existingActivity = activityService.getActivityById(activity.getActivityId());
            if (!existingActivity.getOrganizerId().equals(organizerId)) {
                return "redirect:/activity/manage";
            }
            activityService.updateActivity(activity.getActivityId(), activity);
        }

        return "redirect:/activity/manage";
    }

    // 删除活动
    @PostMapping("/delete/{id}")
    public String deleteActivity(@PathVariable Long id, HttpSession session) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }

        Activity activity = activityService.getActivityById(id);
        if (activity.getOrganizerId().equals(organizerId)) {
            activityService.deleteActivity(id);
        }

        return "redirect:/activity/manage";
    }

    // 活动统计页面
    @GetMapping("/statistics/{id}")
    public String activityStatistics(@PathVariable Long id, Model model, HttpSession session) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }

        Activity activity = activityService.getActivityById(id);
        if (!activity.getOrganizerId().equals(organizerId)) {
            return "redirect:/activity/manage";
        }

        Map<String, Object> stats = activityService.getActivityStatistics(id);
        List<Registration> registrations = activityService.getRegistrationsByActivity(id);

        model.addAttribute("stats", stats);
        model.addAttribute("registrations", registrations);
        model.addAttribute("activity", activity);
        return "activity/statistics";
    }

    // 签到页面（显示二维码）
    @GetMapping("/checkin/{id}")
    public String checkinPage(@PathVariable Long id, Model model, HttpSession session) {
        System.out.println("=== checkinPage 开始 ===");
        System.out.println("请求的activityId: " + id);
        
        Long organizerId = (Long) session.getAttribute("organizerId");
        System.out.println("session中的organizerId: " + organizerId);
        
        if (organizerId == null) {
            System.out.println("organizerId为null，重定向到登录页面");
            return "redirect:/login";
        }

        try {
            Activity activity = activityService.getActivityById(id);
            System.out.println("getActivityById返回的activity: " + activity);
            
            if (activity == null) {
                System.out.println("activity为null，返回管理页面");
                return "redirect:/activity/manage";
            }
            
            System.out.println("activity详情: activityId=" + activity.getActivityId() + 
                              ", title=" + activity.getTitle() + 
                              ", organizerId=" + activity.getOrganizerId());
            
            if (!activity.getOrganizerId().equals(organizerId)) {
                System.out.println("权限不匹配，重定向到管理页面");
                return "redirect:/activity/manage";
            }

            String qrCode = activityService.generateQRCode(id);
            System.out.println("生成的二维码: " + qrCode);
            
            // 明确设置activityId为模型属性，确保从URL获取的id值也正确设置
            model.addAttribute("activity", activity);
            model.addAttribute("activityId", id);  // 使用路径变量id，确保值正确
            model.addAttribute("qrCode", qrCode);
            
            System.out.println("model attributes已设置: activity=" + activity + 
                              ", activityId=" + id + ", qrCode=" + qrCode);
            System.out.println("=== checkinPage 结束 ===");
            
            return "activity/checkin";
        } catch (Exception e) {
            System.out.println("签到页面加载异常: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/activity/manage";
        }
    }

    // 扫码签到页面（学生扫码后进入）
    @GetMapping("/qr-checkin")
    public String qrCheckinPage(@RequestParam Long activityId, Model model) {
        model.addAttribute("activityId", activityId);
        return "activity/qr-checkin";
    }

    // 学生取消报名
    @PostMapping("/cancel-registration/{activityId}")
    public String cancelRegistration(@PathVariable Long activityId, 
                                    HttpSession session, 
                                    RedirectAttributes redirectAttributes) {
        Long userId = userService.getUserIdFromSession(session.getAttribute("userId"));
        if (userId == null) {
            return "redirect:/login";
        }

        User user = userService.getCurrentUser(userId);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            activityService.cancelRegistrationByStudent(activityId, user.getStudentId());
            redirectAttributes.addFlashAttribute("message", "取消报名成功");
            return "redirect:/activity/my-registrations";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/activity/my-registrations";
        }
    }

    // 组织者取消学生报名
    @PostMapping("/organizer/cancel-registration")
    public String organizerCancelRegistration(@RequestParam Long activityId,
                                              @RequestParam String studentId,
                                              HttpSession session,
                                              RedirectAttributes redirectAttributes) {
        Long organizerId = (Long) session.getAttribute("organizerId");
        if (organizerId == null) {
            return "redirect:/login";
        }

        try {
            activityService.cancelRegistrationByOrganizer(activityId, studentId, organizerId);
            redirectAttributes.addFlashAttribute("message", "已取消学生报名资格");
            return "redirect:/activity/statistics/" + activityId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/activity/statistics/" + activityId;
        }
    }
}

// REST API Controller
@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
class ActivityApiController {

    private final ActivityService activityService;

    // 获取活动统计
    @GetMapping("/{id}/statistics")
    public Map<String, Object> getStatistics(@PathVariable Long id) {
        return activityService.getActivityStatistics(id);
    }

    // 生成二维码
    @GetMapping("/{id}/qrcode")
    public String generateQRCode(@PathVariable Long id) {
        return activityService.generateQRCode(id);
    }

    // 签到API（POST方式，用于手动签到）
    @PostMapping("/checkin")
    public Map<String, Object> checkinPost(@RequestParam(required = false) String activityId,
                                           @RequestParam String studentId) {
        try {
            System.out.println("=== checkinPost 开始 ===");
            System.out.println("请求参数: activityId = " + activityId + ", studentId = " + studentId);
            
            if (activityId == null || activityId.trim().isEmpty()) {
                System.out.println("活动ID为空");
                return Map.of("success", false, "message", "活动ID不能为空");
            }
            
            Long id;
            try {
                id = Long.valueOf(activityId);
                System.out.println("解析的活动ID: " + id);
            } catch (NumberFormatException e) {
                System.out.println("无效的活动ID格式: " + activityId);
                return Map.of("success", false, "message", "无效的活动ID格式");
            }
            
            System.out.println("尝试调用 activityService.checkin(" + id + ", " + studentId + ")");
            boolean success = activityService.checkin(id, studentId);
            System.out.println("签到结果: " + (success ? "成功" : "失败"));
            
            System.out.println("=== checkinPost 结束 ===");
            return Map.of("success", success,
                    "message", success ? "签到成功" : "签到失败");
        } catch (Exception e) {
            System.out.println("签到异常: " + e.getMessage());
            e.printStackTrace();
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    // 系统统计
    @GetMapping("/system-stats")
    public Map<String, Object> getSystemStatistics() {
        return activityService.getSystemStatistics();
    }
}