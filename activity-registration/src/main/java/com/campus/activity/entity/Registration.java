package com.campus.activity.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "registrations")
@Data
public class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "registration_id")
    private Long registrationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id")
    private Activity activity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", referencedColumnName = "student_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "student_id", length = 20, nullable = false)
    private String studentId;

    @Column(name = "registration_time")
    private LocalDateTime registrationTime = LocalDateTime.now();

    @Column(name = "status")
    private Integer status = 0; // 0:已报名, 1:已签到, 2:已取消

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @Column(name = "student_name", length = 50)
    private String studentName;

    @Column(name = "student_class", length = 50)
    private String studentClass;

    @Override
    public String toString() {
        return "Registration{" +
                "registrationId=" + registrationId +
                ", activityId=" + (activity != null ? activity.getActivityId() : "null") +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", studentClass='" + studentClass + '\'' +
                ", registrationTime=" + registrationTime +
                ", status=" + status +
                ", checkinTime=" + checkinTime +
                '}';
    }
}