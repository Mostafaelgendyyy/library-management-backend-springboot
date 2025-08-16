package com.example.librarysystem.controller;

import com.example.librarysystem.entity.ActivityType;
import com.example.librarysystem.entity.UserActivity;
import com.example.librarysystem.service.UserActivityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class UserActivityController {

    @Autowired
    private UserActivityService userActivityService;

    @GetMapping
    public ResponseEntity<List<UserActivity>> getAllActivities() {
        List<UserActivity> activities = userActivityService.getAllActivities();
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserActivity>> getActivitiesByUser(@PathVariable Long userId) {
        List<UserActivity> activities = userActivityService.getActivitiesByUser(userId);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/type/{activityType}")
    public ResponseEntity<List<UserActivity>> getActivitiesByType(@PathVariable ActivityType activityType) {
        List<UserActivity> activities = userActivityService.getActivitiesByType(activityType);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/user/{userId}/type/{activityType}")
    public ResponseEntity<List<UserActivity>> getActivitiesByUserAndType(
            @PathVariable Long userId, 
            @PathVariable ActivityType activityType) {
        List<UserActivity> activities = userActivityService.getActivitiesByUserAndType(userId, activityType);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<UserActivity>> getActivitiesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<UserActivity> activities = userActivityService.getActivitiesByDateRange(startDate, endDate);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<List<UserActivity>> getActivitiesByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<UserActivity> activities = userActivityService.getActivitiesByUserAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/ip/{ipAddress}")
    public ResponseEntity<List<UserActivity>> getActivitiesByIpAddress(@PathVariable String ipAddress) {
        List<UserActivity> activities = userActivityService.getActivitiesByIpAddress(ipAddress);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/errors")
    public ResponseEntity<List<UserActivity>> getErrorActivities() {
        List<UserActivity> activities = userActivityService.getErrorActivities();
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/unauthorized")
    public ResponseEntity<List<UserActivity>> getUnauthorizedAccess() {
        List<UserActivity> activities = userActivityService.getUnauthorizedAccess();
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/slow-requests")
    public ResponseEntity<List<UserActivity>> getSlowRequests(@RequestParam(defaultValue = "1000") Long thresholdMs) {
        List<UserActivity> activities = userActivityService.getSlowRequests(thresholdMs);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<UserActivity>> getRecentActivities(@RequestParam(defaultValue = "50") int limit) {
        List<UserActivity> activities = userActivityService.getRecentActivities(limit);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/user/{userId}/login-count")
    public ResponseEntity<Long> countUserLoginsSince(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        Long count = userActivityService.countUserLoginsSince(userId, since);
        return ResponseEntity.ok(count);
    }
}
