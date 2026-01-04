package com.campus.activity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {
            private final BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder();
            
            @Override
            public String encode(CharSequence rawPassword) {
                // 新密码默认使用BCrypt加密
                return bcryptEncoder.encode(rawPassword);
            }
            
            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                // 如果数据库中是BCrypt格式，使用BCrypt验证
                if (encodedPassword.startsWith("$2a$") || encodedPassword.startsWith("$2b$")) {
                    return bcryptEncoder.matches(rawPassword, encodedPassword);
                }
                // 如果数据库中是明文，直接比较
                else {
                    return rawPassword.toString().equals(encodedPassword);
                }
            }
        };
    }
}