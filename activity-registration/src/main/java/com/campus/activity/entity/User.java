package com.campus.activity.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "student_id", length = 20, unique = true, nullable = false)
    private String studentId;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Column(name = "student_class", length = 50)
    private String studentClass;

    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "user_type", nullable = false)
    private Integer userType = 0; // 0:学生, 1:组织者

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOrganizer() {
        return userType != null && userType == 1;
    }

    public boolean isStudent() {
        return userType != null && userType == 0;
    }
}