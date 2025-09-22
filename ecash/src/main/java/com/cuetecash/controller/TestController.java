package com.cuetecash.controller;

import com.cuetecash.repository.HallRepository;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TestController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private HallRepository hallRepository;
    
    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "CUET eCash Backend is running");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/db-status")
    public ResponseEntity<?> databaseStatus() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("database", "Connected");
            response.put("userCount", userRepository.count());
            response.put("hallCount", hallRepository.count());
            response.put("studentCount", studentRepository.count());
            response.put("halls", hallRepository.findAll());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("database", "Error");
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/halls")
    public ResponseEntity<?> getAllHalls() {
        try {
            return ResponseEntity.ok(hallRepository.findAll());
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to fetch halls: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("users", userRepository.findAll());
            response.put("count", userRepository.count());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to fetch users: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("students", studentRepository.findAll());
            response.put("count", studentRepository.count());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to fetch students: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
