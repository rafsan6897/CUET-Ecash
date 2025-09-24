package com.cuetecash.controller;

import com.cuetecash.Service.NoticeService;
import com.cuetecash.dto.NoticeRequestDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class SimpleTestController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Server is working!");
    }

    @PostMapping("/notice-simple")
    public ResponseEntity<String> postNoticeSimple(@RequestBody NoticeRequestDto noticeDto) {
        try {
            System.out.println("🔹 Simple test endpoint called");
            System.out.println("🔹 Notice data: " + noticeDto);
            
            // Use hardcoded admin email for testing
            noticeService.createNotice(noticeDto, "admin@cuet.ac.bd");
            return ResponseEntity.ok("Notice posted successfully via simple endpoint!");
        } catch (Exception e) {
            System.out.println("🔹 Error in simple endpoint: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}