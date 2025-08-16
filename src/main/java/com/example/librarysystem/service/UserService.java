package com.example.librarysystem.service;

import com.example.librarysystem.dto.UserDto;
import com.example.librarysystem.entity.ActivityType;
import com.example.librarysystem.entity.User;
import com.example.librarysystem.entity.UserRole;
import com.example.librarysystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationService authenticationService;
    
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public Optional<UserDto> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public Optional<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::convertToDto);
    }
    
    public List<UserDto> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<UserDto> getActiveUsers() {
        return userRepository.findByIsActive(true).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public UserDto createUser(UserDto userDto) {
        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = convertToEntity(userDto);
        // Encrypt password
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        
        User savedUser = userRepository.save(user);
        
        // Log user creation
        authenticationService.logUserActivity(savedUser, ActivityType.CREATE_USER, 
            "Created new user: " + savedUser.getUsername());
        
        return convertToDto(savedUser);
    }
    
    public UserDto registerUser(UserDto userDto, String ipAddress, String userAgent) {
        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = convertToEntity(userDto);
        // Set default role for new registrations (LIBRARIAN)
        user.setRole(UserRole.LIBRARIAN);
        user.setActive(true);
        // Encrypt password
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        
        User savedUser = userRepository.save(user);
        
        // Log user registration with IP and user agent
        String activityDetails = String.format("User registered: %s from IP: %s, User-Agent: %s", 
            savedUser.getUsername(), ipAddress, userAgent);
        authenticationService.logUserActivity(savedUser, ActivityType.CREATE_USER, activityDetails);
        
        return convertToDto(savedUser);
    }
    
    public UserDto updateUser(Long id, UserDto userDto) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        User user = existingUser.get();
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        user.setRole(userDto.getRole());
        user.setActive(userDto.isActive());
        
        // Only update password if provided
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        
        User savedUser = userRepository.save(user);
        
        // Log user update
        authenticationService.logUserActivity(savedUser, ActivityType.UPDATE_USER, 
            "Updated user: " + savedUser.getUsername());
        
        return convertToDto(savedUser);
    }
    
    public void deleteUser(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        String username = user.get().getUsername();
        userRepository.deleteById(id);
        
        // Log user deletion
        authenticationService.logUserActivity(user.get(), ActivityType.DELETE_USER, 
            "Deleted user: " + username);
    }
    
    public void deactivateUser(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            user.get().setActive(false);
            User savedUser = userRepository.save(user.get());
            
            // Log user deactivation
            authenticationService.logUserActivity(savedUser, ActivityType.UPDATE_USER, 
                "Deactivated user: " + savedUser.getUsername());
        }
    }
    
    public void activateUser(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            user.get().setActive(true);
            User savedUser = userRepository.save(user.get());
            
            // Log user activation
            authenticationService.logUserActivity(savedUser, ActivityType.UPDATE_USER, 
                "Activated user: " + savedUser.getUsername());
        }
    }
    
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        User userEntity = user.get();
        
        // Verify old password
        if (!passwordEncoder.matches(oldPassword, userEntity.getPassword())) {
            throw new RuntimeException("Invalid old password");
        }
        
        // Update password
        userEntity.setPassword(passwordEncoder.encode(newPassword));
        User savedUser = userRepository.save(userEntity);
        
        // Log password change
        authenticationService.logUserActivity(savedUser, ActivityType.PASSWORD_CHANGE, 
            "Password changed for user: " + savedUser.getUsername());
    }
    
    public List<UserDto> searchUsersByName(String name) {
        return userRepository.findByNameContaining(name).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        // Don't include password in DTO for security
        return dto;
    }
    
    private User convertToEntity(UserDto dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword()); // Will be encrypted in service method
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setRole(dto.getRole());
        user.setActive(dto.isActive());
        return user;
    }
}
