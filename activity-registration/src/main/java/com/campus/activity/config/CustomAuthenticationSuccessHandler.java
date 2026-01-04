package com.campus.activity.config;

import com.campus.activity.entity.User;
import com.campus.activity.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                      HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
        
        // 获取用户ID（认证用户名）
        String studentId = authentication.getName();
        System.out.println("=== 认证成功处理器开始 ===");
        System.out.println("认证用户名（studentId）: " + studentId);
        
        // 从数据库获取完整的用户信息
        System.out.println("开始从数据库查找用户...");
        User user = userService.findByStudentId(studentId)
                .orElseThrow(() -> {
                    System.out.println("用户不存在: " + studentId);
                    return new RuntimeException("用户不存在: " + studentId);
                });
        
        System.out.println("找到用户信息: " + user);
        System.out.println("用户ID: " + user.getUserId());
        System.out.println("学生姓名: " + user.getName());
        System.out.println("用户类型: " + user.getUserType());
        
        // 获取session
        HttpSession session = request.getSession();
        System.out.println("当前session ID: " + session.getId());
        
        // 清除之前的session信息
        session.removeAttribute("studentId");
        session.removeAttribute("studentName");
        session.removeAttribute("organizerId");
        session.removeAttribute("role");
        
        // 存储真实的用户信息到session（来自数据库）
        session.setAttribute("studentId", user.getStudentId());
        session.setAttribute("studentName", user.getName());
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("userType", user.getUserType());
        
        System.out.println("Session信息已存储:");
        System.out.println("  studentId: " + session.getAttribute("studentId"));
        System.out.println("  studentName: " + session.getAttribute("studentName"));
        System.out.println("  userId: " + session.getAttribute("userId"));
        System.out.println("  userType: " + session.getAttribute("userType"));
        
        // 根据用户类型设置角色
        if (user.isOrganizer()) {
            session.setAttribute("organizerId", user.getUserId());
            session.setAttribute("role", "organizer");
            System.out.println("用户类型: 组织者");
        } else {
            session.setAttribute("role", "student");
            System.out.println("用户类型: 学生");
        }
        
        System.out.println("准备重定向到 /activity/list");
        System.out.println("=== 认证成功处理器结束 ===");
        
        // 重定向到活动列表页面
        response.sendRedirect("/activity/list");
    }
}