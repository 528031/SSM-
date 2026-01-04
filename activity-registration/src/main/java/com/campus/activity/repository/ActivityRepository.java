package com.campus.activity.repository;

import com.campus.activity.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    // 根据状态查询活动（不预加载报名数据，按需加载）
    @Query("SELECT a FROM Activity a WHERE a.status = :status ORDER BY a.activityTime DESC")
    List<Activity> findByStatusOrderByActivityTimeDesc(@Param("status") Integer status);

    // 查询可报名的活动（状态为1，报名截止时间未过，且未满员，不预加载报名数据）
    @Query("SELECT a FROM Activity a WHERE a.status = 1 " +
           "AND a.registrationDeadline > :now " +
           "AND (a.maxParticipants = 0 OR " +
           "(SELECT COUNT(r) FROM Registration r WHERE r.activity.activityId = a.activityId AND r.status != 2) < a.maxParticipants) " +
           "ORDER BY a.activityTime ASC")
    List<Activity> findAvailableActivities(@Param("now") LocalDateTime now);

    // 根据组织者ID查询活动（不预加载报名数据，按需加载）
    @Query("SELECT a FROM Activity a WHERE a.organizerId = :organizerId ORDER BY a.createdAt DESC")
    List<Activity> findByOrganizerIdOrderByCreatedAtDesc(@Param("organizerId") Long organizerId);
    
    // 根据ID查询活动（预加载报名数据，仅用于详情页）
    @Query("SELECT DISTINCT a FROM Activity a LEFT JOIN FETCH a.registrations WHERE a.activityId = :id")
    java.util.Optional<Activity> findByIdWithRegistrations(@Param("id") Long id);

    // 查询指定日期范围内的活动
    @Query("SELECT a FROM Activity a WHERE a.activityTime BETWEEN :start AND :end ORDER BY a.activityTime ASC")
    List<Activity> findByActivityTimeBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}




