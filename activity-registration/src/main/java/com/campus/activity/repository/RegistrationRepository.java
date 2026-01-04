package com.campus.activity.repository;

import com.campus.activity.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByActivityActivityId(Long activityId);

    // 查询学生的报名记录（预加载Activity）
    @Query("SELECT DISTINCT r FROM Registration r LEFT JOIN FETCH r.activity WHERE r.studentId = :studentId")
    List<Registration> findByStudentId(@org.springframework.data.repository.query.Param("studentId") String studentId);

    Optional<Registration> findByActivityActivityIdAndStudentId(Long activityId, String studentId);

    Long countByActivityActivityId(Long activityId);

    Long countByActivityActivityIdAndStatus(Long activityId, Integer status);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.activity.activityId = :activityId AND r.status = 1")
    Long countCheckinsByActivity(Long activityId);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.status = 1")
    Long countAllCheckins();
    
    // 直接更新签到状态，避免复杂的实体操作
    @Modifying
    @Query("UPDATE Registration r SET r.status = :status, r.checkinTime = :checkinTime WHERE r.registrationId = :registrationId")
    void updateCheckinStatus(@Param("registrationId") Long registrationId, @Param("status") Integer status, @Param("checkinTime") LocalDateTime checkinTime);
}