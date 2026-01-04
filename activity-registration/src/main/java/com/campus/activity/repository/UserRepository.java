package com.campus.activity.repository;

import com.campus.activity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByStudentId(String studentId);
    
    boolean existsByStudentId(String studentId);
    
    @Query("SELECT u FROM User u WHERE u.studentId = :studentId AND u.password = :password")
    Optional<User> findByStudentIdAndPassword(@Param("studentId") String studentId, @Param("password") String password);
    
    @Query("SELECT u FROM User u WHERE u.userType = 1")
    List<User> findOrganizers();
    
    @Query("SELECT u FROM User u WHERE u.userType = 0")
    List<User> findStudents();
    
    /**
     * 查找所有有班级信息的学生
     */
    @Query("SELECT u FROM User u WHERE u.userType = 0 AND u.studentClass IS NOT NULL AND u.studentClass != ''")
    List<User> findStudentsWithClass();
}