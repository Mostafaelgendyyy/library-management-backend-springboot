package com.example.librarysystem.config;

import com.example.librarysystem.entity.User;
import com.example.librarysystem.entity.UserRole;
import com.example.librarysystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create default users if they don't exist
        createDefaultUsers();
    }

    private void createDefaultUsers() {
        // Create ADMIN user
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setEmail("admin@library.com");
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }

        // Create LIBRARIAN user
        if (!userRepository.existsByUsername("librarian")) {
            User librarian = new User();
            librarian.setUsername("librarian");
            librarian.setPassword(passwordEncoder.encode("librarian123"));
            librarian.setFirstName("John");
            librarian.setLastName("Librarian");
            librarian.setEmail("librarian@library.com");
            librarian.setRole(UserRole.LIBRARIAN);
            librarian.setActive(true);
            userRepository.save(librarian);
        }

        // Create STAFF user
        if (!userRepository.existsByUsername("staff")) {
            User staff = new User();
            staff.setUsername("staff");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setFirstName("Jane");
            staff.setLastName("Staff");
            staff.setEmail("staff@library.com");
            staff.setRole(UserRole.STAFF);
            staff.setActive(true);
            userRepository.save(staff);
        }
    }
}
