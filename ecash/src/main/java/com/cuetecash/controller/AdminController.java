package com.cuetecash.controller;

import com.cuetecash.Service.FeeService;
import com.cuetecash.Service.NoticeService;
import com.cuetecash.Service.OfficerService;
import com.cuetecash.Service.PaymentService;
import com.cuetecash.dto.FeeStructureRequestDto;
import com.cuetecash.dto.NoticeRequestDto;
import com.cuetecash.dto.OfficerRequestDto;
import com.cuetecash.model.Admin;
import com.cuetecash.model.FeeStructure;
import com.cuetecash.model.Hall;
import com.cuetecash.model.Notice;
import com.cuetecash.model.Officer;
import com.cuetecash.model.Payment;
import com.cuetecash.model.User;
import com.cuetecash.repository.AdminRepository;
import com.cuetecash.repository.HallRepository;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private FeeService feeService;
    
    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private OfficerService officerService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private HallRepository hallRepository;

    @Autowired
    private StudentRepository studentRepository;

    // 🔹 Dashboard Overview (Admin Details)
    @GetMapping("/overview")
    public ResponseEntity<?> getAdminOverview(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Admin admin = adminRepository.findByUser(user).orElseThrow();
        return ResponseEntity.ok(admin);
    }

    // 🔹 Create Officer Account
    @PostMapping("/create-officer")
    public ResponseEntity<?> createOfficer(@Valid @RequestBody OfficerRequestDto officerDto, 
                                         @AuthenticationPrincipal UserDetails userDetails) {
        try {
            officerService.createOfficer(officerDto, userDetails.getUsername());
            return ResponseEntity.ok("Officer created successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 🔹 Post Notice
    @PostMapping("/notices")
    public ResponseEntity<?> postNotice(@Valid @RequestBody NoticeRequestDto noticeDto,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        try {
            System.out.println("🔹 POST /api/admin/notices called");
            System.out.println("🔹 User: " + (userDetails != null ? userDetails.getUsername() : "null"));
            System.out.println("🔹 Notice data: " + noticeDto);
            
            Notice savedNotice = noticeService.createNotice(noticeDto, userDetails.getUsername());
            System.out.println("🔹 Notice saved with ID: " + savedNotice.getNoticeId());
            return ResponseEntity.ok("Notice posted successfully!");
        } catch (Exception e) {
            System.out.println("🔹 Error posting notice: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 🔹 Get All Notices
    @GetMapping("/notices")
    public ResponseEntity<?> getAllNotices() {
        return ResponseEntity.ok(noticeService.getAllNotices());
    }

    // 🔹 Get Single Notice by ID
    @GetMapping("/notices/{noticeId}")
    public ResponseEntity<?> getNoticeById(@PathVariable Long noticeId) {
        try {
            Notice notice = noticeService.getNoticeById(noticeId);
            return ResponseEntity.ok(notice);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching notice: " + e.getMessage());
        }
    }

    // 🔹 Update Notice
    @PutMapping("/notices/{noticeId}")
    public ResponseEntity<?> updateNotice(@PathVariable Long noticeId,
                                        @Valid @RequestBody NoticeRequestDto noticeDto,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            noticeService.updateNotice(noticeId, noticeDto, userDetails.getUsername());
            return ResponseEntity.ok("Notice updated successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating notice: " + e.getMessage());
        }
    }

    // 🔹 Delete Notice
    @DeleteMapping("/notices/{noticeId}")
    public ResponseEntity<?> deleteNotice(@PathVariable Long noticeId,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            noticeService.deleteNotice(noticeId, userDetails.getUsername());
            return ResponseEntity.ok("Notice deleted successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting notice: " + e.getMessage());
        }
    }

    // 🔹 Get All Officers
    @GetMapping("/officers")
    public ResponseEntity<?> getAllOfficers() {
        try {
            List<Officer> officers = officerService.getAllOfficers();
            return ResponseEntity.ok(officers);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching officers: " + e.getMessage());
        }
    }

    // 🔹 Example: View All Students
    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents() {
        // StudentRepository.findAll() দিয়ে সব students আনতে হবে
        return ResponseEntity.ok("All students list will go here");
    }

    @PostMapping("/fees/semester")
    public ResponseEntity<?> addSemesterFee(@Valid @RequestBody FeeStructureRequestDto feeDto) {
        try {
            feeService.createFee(FeeStructure.FeeType.SEMESTER, feeDto);
            return ResponseEntity.ok("Semester fee structure saved successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/fees/hall")
    public ResponseEntity<?> addHallFee(@Valid @RequestBody FeeStructureRequestDto feeDto) {
        try {
            feeService.createFee(FeeStructure.FeeType.HALL, feeDto);
            return ResponseEntity.ok("Hall fee structure saved successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 🔹 Test endpoint to create a sample notice
    @PostMapping("/test-notice")
    public ResponseEntity<?> createTestNotice() {
        try {
            NoticeRequestDto testNotice = new NoticeRequestDto();
            testNotice.setTitle("Test Notice from Admin");
            testNotice.setContent("This is a test notice to verify the notice system is working properly.");
            testNotice.setNoticeType("general");
            testNotice.setPostedAt("2025-09-23");
            
            noticeService.createNotice(testNotice, "admin@cuet.ac.bd");
            return ResponseEntity.ok("Test notice created successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating test notice: " + e.getMessage());
        }
    }

    // 🔹 Debug endpoint to check notices
    @GetMapping("/debug/notices")
    public ResponseEntity<?> debugNotices() {
        try {
            return ResponseEntity.ok(noticeService.getAllNotices());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching notices: " + e.getMessage());
        }
    }

    // 🔹 Payment Management Endpoints

    // Get all payments
    @GetMapping("/payments")
    public ResponseEntity<?> getAllPayments() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching payments: " + e.getMessage());
        }
    }

    // Search payments with filters
    @GetMapping("/payments/search")
    public ResponseEntity<?> searchPayments(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) Integer batch,
            @RequestParam(required = false) Long hallId,
            @RequestParam(required = false) String status) {
        try {
            List<Payment> payments = paymentService.searchPayments(searchTerm, batch, hallId, status);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error searching payments: " + e.getMessage());
        }
    }

    // Get payment statistics
    @GetMapping("/payments/stats")
    public ResponseEntity<?> getPaymentStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPayments", paymentService.getTotalPaymentCount());
            stats.put("totalAmount", paymentService.getTotalPaymentAmount());
            stats.put("pendingCount", paymentService.getPaymentCountByStatus(Payment.PaymentStatus.PENDING));
            stats.put("verifiedCount", paymentService.getPaymentCountByStatus(Payment.PaymentStatus.VERIFIED));
            stats.put("rejectedCount", paymentService.getPaymentCountByStatus(Payment.PaymentStatus.REJECTED));
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching payment statistics: " + e.getMessage());
        }
    }

    // Get payments by status
    @GetMapping("/payments/status/{status}")
    public ResponseEntity<?> getPaymentsByStatus(@PathVariable String status) {
        try {
            Payment.PaymentStatus paymentStatus = Payment.PaymentStatus.valueOf(status.toUpperCase());
            List<Payment> payments = paymentService.getPaymentsByStatus(paymentStatus);
            return ResponseEntity.ok(payments);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid payment status: " + status);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching payments by status: " + e.getMessage());
        }
    }

    // Get all halls for filter dropdown
    @GetMapping("/halls")
    public ResponseEntity<?> getAllHalls() {
        try {
            List<Hall> halls = hallRepository.findAll();
            return ResponseEntity.ok(halls);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching halls: " + e.getMessage());
        }
    }

    // Get all batches for filter dropdown
    @GetMapping("/batches")
    public ResponseEntity<?> getAllBatches() {
        try {
            List<Integer> batches = studentRepository.findDistinctBatches();
            return ResponseEntity.ok(batches);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching batches: " + e.getMessage());
        }
    }

}
