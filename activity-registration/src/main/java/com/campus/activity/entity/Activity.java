package com.campus.activity.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "activities")
@Data
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activity_id")
    private Long activityId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "organizer_id")
    private Long organizerId;

    @Column(name = "activity_time", nullable = false)
    private LocalDateTime activityTime;

    @Column(length = 200)
    private String location;

    @Column(name = "max_participants")
    private Integer maxParticipants;

    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;

    @Column(name = "status")
    private Integer status = 1; // 1:进行中, 2:已结束

    @Column(name = "qr_code_url", length = 500)
    private String qrCodeUrl;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL)
    private List<Registration> registrations = new ArrayList<>();

    // 获取当前报名人数（过滤已取消的）
    public Integer getCurrentParticipants() {
        if (registrations == null) {
            return 0;
        }
        try {
            // 只统计未取消的报名（status != 2）
            return (int) registrations.stream()
                    .filter(r -> r != null && r.getStatus() != null && r.getStatus() != 2)
                    .count();
        } catch (org.hibernate.LazyInitializationException e) {
            // 如果懒加载失败，返回0（这种情况不应该发生，因为Repository已经预加载了）
            return 0;
        }
    }

    // 检查是否可报名
    public boolean isAvailable() {
        if (status == null || status != 1) {
            return false;
        }
        if (registrationDeadline == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(registrationDeadline)) {
            return false;
        }
        // 如果无限制或未满员，则可报名
        if (maxParticipants == null || maxParticipants == 0) {
            return true;
        }
        try {
            return getCurrentParticipants() < maxParticipants;
        } catch (Exception e) {
            // 如果获取报名人数失败，返回false
            return false;
        }
    }

    @Override
    public String toString() {
        return "Activity{" +
                "activityId=" + activityId +
                ", title='" + title + '\'' +
                ", description='" + (description != null ? description.substring(0, Math.min(description.length(), 50)) + "..." : "null") + '\'' +
                ", organizerId=" + organizerId +
                ", activityTime=" + activityTime +
                ", location='" + location + '\'' +
                ", maxParticipants=" + maxParticipants +
                ", registrationDeadline=" + registrationDeadline +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}