package com.example.librarysystem.service;

import com.example.librarysystem.dto.LoginRequestDto;
import com.example.librarysystem.dto.LoginResponseDto;
import com.example.librarysystem.entity.ActivityType;
import com.example.librarysystem.entity.User;
import com.example.librarysystem.entity.UserActivity;
import com.example.librarysystem.repository.UserActivityRepository;
import com.example.librarysystem.repository.UserRepository;
import com.example.librarysystem.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthenticationService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserActivityRepository userActivityRepository;

    public LoginResponseDto login(LoginRequestDto loginRequest, String ipAddress, String userAgent) {
        try {
            // Authenticate user
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
            
            // Get user entity for additional details
            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate JWT token
            String token = jwtTokenUtil.generateToken(userDetails.getUsername(), user.getRole().name());

            // Log successful login
            logUserActivity(user, ActivityType.LOGIN, "User logged in successfully", ipAddress, userAgent, null, null, null);

            return new LoginResponseDto(
                token,
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name()
            );

        } catch (DisabledException e) {
            // Log failed login attempt
            User user = userRepository.findByUsername(loginRequest.getUsername()).orElse(null);
            if (user != null) {
                logUserActivity(user, ActivityType.UNAUTHORIZED_ACCESS, "Login failed - Account disabled", ipAddress, userAgent, null, null, null);
            }
            throw new RuntimeException("User account is disabled");
        } catch (BadCredentialsException e) {
            // Log failed login attempt
            User user = userRepository.findByUsername(loginRequest.getUsername()).orElse(null);
            if (user != null) {
                logUserActivity(user, ActivityType.UNAUTHORIZED_ACCESS, "Login failed - Invalid credentials", ipAddress, userAgent, null, null, null);
            }
            throw new RuntimeException("Invalid username or password");
        }
    }

    public void logout(String username, String ipAddress, String userAgent) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            logUserActivity(user, ActivityType.LOGOUT, "User logged out", ipAddress, userAgent, null, null, null);
        }
    }

    public void logUserActivity(User user, ActivityType activityType, String description, 
                               String ipAddress, String userAgent, String endpoint, 
                               String httpMethod, Integer statusCode) {
        UserActivity activity = new UserActivity();
        activity.setUser(user);
        activity.setActivityType(activityType);
        activity.setDescription(description);
        activity.setIpAddress(ipAddress);
        activity.setUserAgent(userAgent);
        activity.setEndpoint(endpoint);
        activity.setHttpMethod(httpMethod);
        activity.setStatusCode(statusCode);
        activity.setCreatedAt(LocalDateTime.now());
        
        userActivityRepository.save(activity);
    }

    public void logUserActivity(User user, ActivityType activityType, String description) {
        logUserActivity(user, activityType, description, null, null, null, null, null);
    }
}
