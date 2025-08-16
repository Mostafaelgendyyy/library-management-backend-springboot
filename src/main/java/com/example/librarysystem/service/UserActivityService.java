package com.example.librarysystem.service;

import com.example.librarysystem.entity.ActivityType;
import com.example.librarysystem.entity.UserActivity;
import com.example.librarysystem.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UserActivityService {

    @Autowired
    private UserActivityRepository userActivityRepository;

    public List<UserActivity> getAllActivities() {
        return userActivityRepository.findAll();
    }

    public List<UserActivity> getActivitiesByUser(Long userId) {
        return userActivityRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<UserActivity> getActivitiesByType(ActivityType activityType) {
        return userActivityRepository.findByActivityTypeOrderByCreatedAtDesc(activityType);
    }

    public List<UserActivity> getActivitiesByUserAndType(Long userId, ActivityType activityType) {
        return userActivityRepository.findByUserIdAndActivityTypeOrderByCreatedAtDesc(userId, activityType);
    }

    public List<UserActivity> getActivitiesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return userActivityRepository.findByDateRange(startDate, endDate);
    }

    public List<UserActivity> getActivitiesByUserAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return userActivityRepository.findByUserIdAndDateRange(userId, startDate, endDate);
    }

    public List<UserActivity> getActivitiesByIpAddress(String ipAddress) {
        return userActivityRepository.findByIpAddress(ipAddress);
    }

    public List<UserActivity> getErrorActivities() {
        return userActivityRepository.findErrorActivities();
    }

    public List<UserActivity> getUnauthorizedAccess() {
        return userActivityRepository.findUnauthorizedAccess();
    }

    public List<UserActivity> getSlowRequests(Long thresholdMs) {
        return userActivityRepository.findSlowRequests(thresholdMs);
    }

    public Long countUserLoginsSince(Long userId, LocalDateTime since) {
        return userActivityRepository.countUserLoginsSince(userId, since);
    }

    public List<UserActivity> getRecentActivities(int limit) {
        return userActivityRepository.findAll().stream()
                .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()))
                .limit(limit)
                .toList();
    }
}
