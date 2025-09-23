package com.cuetecash.controller;

import com.cuetecash.repository.HallRepository;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;
import com.cuetecash.repository.NoticeRepository;
import com.cuetecash.repository.FeeStructureRepository;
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

    @Autowired
    private NoticeRepository noticeRepository;

    @Autowired
    private FeeStructureRepository feeStructureRepository;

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
    
    @GetMapping("/notices")
    public ResponseEntity<?> getAllNotices() {
        try {
            return ResponseEntity.ok(noticeRepository.findAll());
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to fetch notices: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/add-sample-notice")
    public ResponseEntity<?> addSampleNotice() {
        try {
            // Create a sample notice for testing
            com.cuetecash.model.Notice notice = new com.cuetecash.model.Notice();
            notice.setTitle("Welcome to CUET eCash System");
            notice.setContent("This is a sample notice to test the notice display functionality. All students and officers can view this notice.");
            notice.setNoticeType("GENERAL");
            notice.setPostedAt(java.time.LocalDateTime.now());
            
            // Save the notice
            com.cuetecash.model.Notice savedNotice = noticeRepository.save(notice);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Sample notice created successfully");
            response.put("notice", savedNotice);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to create sample notice: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/fee-structures")
    public ResponseEntity<?> getAllFeeStructures() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("feeStructures", feeStructureRepository.findAll());
            response.put("count", feeStructureRepository.count());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to fetch fee structures: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
