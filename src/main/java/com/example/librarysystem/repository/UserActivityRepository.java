package com.example.librarysystem.repository;

import com.example.librarysystem.entity.UserActivity;
import com.example.librarysystem.entity.ActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {
    
    List<UserActivity> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<UserActivity> findByActivityTypeOrderByCreatedAtDesc(ActivityType activityType);
    
    List<UserActivity> findByUserIdAndActivityTypeOrderByCreatedAtDesc(Long userId, ActivityType activityType);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.createdAt BETWEEN :startDate AND :endDate ORDER BY ua.createdAt DESC")
    List<UserActivity> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.user.id = :userId AND ua.createdAt BETWEEN :startDate AND :endDate ORDER BY ua.createdAt DESC")
    List<UserActivity> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.ipAddress = :ipAddress ORDER BY ua.createdAt DESC")
    List<UserActivity> findByIpAddress(@Param("ipAddress") String ipAddress);
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.statusCode >= 400 ORDER BY ua.createdAt DESC")
    List<UserActivity> findErrorActivities();
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.activityType = 'UNAUTHORIZED_ACCESS' ORDER BY ua.createdAt DESC")
    List<UserActivity> findUnauthorizedAccess();
    
    @Query("SELECT ua FROM UserActivity ua WHERE ua.executionTimeMs > :threshold ORDER BY ua.createdAt DESC")
    List<UserActivity> findSlowRequests(@Param("threshold") Long threshold);
    
    @Query("SELECT COUNT(ua) FROM UserActivity ua WHERE ua.user.id = :userId AND ua.activityType = 'LOGIN' AND ua.createdAt >= :since")
    Long countUserLoginsSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
