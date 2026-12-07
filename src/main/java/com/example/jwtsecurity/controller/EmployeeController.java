package com.example.jwtsecurity.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    // USER ONLY
    @GetMapping("/user")
    public ResponseEntity<String> userApi() {

        return ResponseEntity.ok(
            "Welcome! You have USER access."
        );
    }

    // ADMIN ONLY
    @GetMapping("/admin")
    public ResponseEntity<String> adminApi() {

        return ResponseEntity.ok(
            "Welcome! You have ADMIN access."
        );
    }
}
