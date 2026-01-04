package com.campus.activity.service;

import com.campus.activity.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Optional;

public interface UserService extends UserDetailsService {
    
    /**
     * 用户身份验证
     * @param studentId 学号
     * @param password 密码
     * @return 验证成功的用户信息
     */
    User authenticate(String studentId, String password);
    
    /**
     * 根据学号查找用户
     * @param studentId 学号
     * @return 用户信息
     */
    Optional<User> findByStudentId(String studentId);
    
    /**
     * 根据用户ID查找用户
     * @param userId 用户ID
     * @return 用户信息
     */
    Optional<User> findById(Long userId);
    
    /**
     * 检查学号是否存在
     * @param studentId 学号
     * @return 是否存在
     */
    boolean existsByStudentId(String studentId);
    
    /**
     * 创建新用户
     * @param user 用户信息
     * @return 创建的用户
     */
    User createUser(User user);
    
    /**
     * 根据session中的用户ID获取当前登录用户信息（从数据库获取最新信息）
     * @param sessionUserId session中存储的用户ID
     * @return 用户信息，如果不存在则返回null
     */
    User getCurrentUser(Long sessionUserId);
    
    /**
     * 从session中获取用户ID
     * @param sessionUserId session中的用户ID（可能是Long或String类型）
     * @return 用户ID，如果无效则返回null
     */
    Long getUserIdFromSession(Object sessionUserId);
}