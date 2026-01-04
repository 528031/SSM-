package com.campus.activity.service.impl;

import com.campus.activity.entity.User;
import com.campus.activity.repository.UserRepository;
import com.campus.activity.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public UserDetails loadUserByUsername(String studentId) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByStudentId(studentId);
        
        if (userOptional.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在: " + studentId);
        }
        
        User user = userOptional.get();
        
        // 检查密码类型并返回相应的UserDetails
        String password = user.getPassword();
        if (password.startsWith("$2a$")) {
            // BCrypt密码，使用密码编码器验证
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getStudentId())
                    .password(user.getPassword())
                    .authorities(user.getUserType() == 1 ? "ROLE_ADMIN" : "ROLE_USER")
                    .build();
        } else {
            // 明文密码（仅用于测试），直接返回明文密码
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getStudentId())
                    .password(user.getPassword())
                    .authorities(user.getUserType() == 1 ? "ROLE_ADMIN" : "ROLE_USER")
                    .build();
        }
    }

    @Override
    public User authenticate(String studentId, String password) {
        Optional<User> userOptional = userRepository.findByStudentId(studentId);
        
        if (userOptional.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = userOptional.get();
        
        // 验证密码（支持明文密码和BCrypt密码）
        if (user.getPassword().startsWith("$2a$")) {
            // 使用密码编码器验证BCrypt密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new RuntimeException("用户名或密码错误");
            }
        } else {
            // 兼容明文密码（仅用于测试）
            if (!password.equals(user.getPassword())) {
                throw new RuntimeException("用户名或密码错误");
            }
        }
        
        return user;
    }
    
    @Override
    public Optional<User> findByStudentId(String studentId) {
        System.out.println("UserService.findByStudentId 开始查找用户: " + studentId);
        Optional<User> userOptional = userRepository.findByStudentId(studentId);
        if (userOptional.isPresent()) {
            System.out.println("找到用户: " + userOptional.get());
        } else {
            System.out.println("未找到用户: " + studentId);
        }
        return userOptional;
    }
    
    @Override
    public Optional<User> findById(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findById(userId);
    }
    
    @Override
    public boolean existsByStudentId(String studentId) {
        return userRepository.existsByStudentId(studentId);
    }
    
    @Override
    public User createUser(User user) {
        if (existsByStudentId(user.getStudentId())) {
            throw new RuntimeException("学号已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        return userRepository.save(user);
    }
    
    @Override
    public User getCurrentUser(Long sessionUserId) {
        if (sessionUserId == null) {
            return null;
        }
        
        return findById(sessionUserId).orElse(null);
    }
    
    @Override
    public Long getUserIdFromSession(Object sessionUserId) {
        if (sessionUserId == null) {
            return null;
        }
        
        try {
            if (sessionUserId instanceof Long) {
                return (Long) sessionUserId;
            } else if (sessionUserId instanceof String) {
                return Long.valueOf((String) sessionUserId);
            } else if (sessionUserId instanceof Integer) {
                return ((Integer) sessionUserId).longValue();
            }
        } catch (NumberFormatException e) {
            log.warn("无法解析session中的用户ID: {}", sessionUserId);
        }
        
        return null;
    }
}