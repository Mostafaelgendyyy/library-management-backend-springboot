package com.example.librarysystem.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Library Management System API");
        response.put("version", "1.0.0");
        response.put("status", "running");
        response.put("database", Map.of(
            "type", "H2 (In-Memory)",
            "console", "http://localhost:8080/h2-console",
            "jdbcUrl", "jdbc:h2:mem:librarydb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
            "username", "sa",
            "password", "password"
        ));
        return response;
    }
}
