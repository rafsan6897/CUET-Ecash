package com.cuetecash.controller;

import com.cuetecash.Service.FeeService;
import com.cuetecash.Service.NoticeService;
import com.cuetecash.Service.PaymentService;
import com.cuetecash.dto.DuesDto;
import com.cuetecash.dto.PaymentRequestDto;
import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import com.cuetecash.model.User;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FeeService feeService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private NoticeService noticeService;

    // 🔹 Dashboard Overview (Student Details)
    @GetMapping("/overview")
    public ResponseEntity<?> getStudentOverview(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            System.out.println("Fetching overview for student: " + userDetails.getUsername());
            
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Student student = studentRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            
            // Calculate registration status
            DuesDto dues = feeService.calculateDuesForStudent(student);
            boolean semesterPaid = dues.getSemesterFee().compareTo(BigDecimal.ZERO) == 0;
            boolean hallPaid = dues.getHallFee().compareTo(BigDecimal.ZERO) == 0;
            boolean isRegistrationComplete = semesterPaid && hallPaid;
            
            // Create response with student data and registration status
            Map<String, Object> response = new HashMap<>();
            response.put("student", student);
            response.put("isRegistrationComplete", isRegistrationComplete);
            if (isRegistrationComplete) {
                response.put("status", "Registration Complete");
                response.put("statusClass", "bg-green-100 border-green-500 text-green-800");
                response.put("iconClass", "fas fa-check-circle text-green-500");
            } else {
                response.put("status", "Pending Hall & Dept. Approval");
                response.put("statusClass", "bg-red-100 border-red-500 text-red-800");
                response.put("iconClass", "fas fa-exclamation-circle text-red-500");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error fetching student overview: " + e.getMessage());
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // 🔹 Example: View Payment History
    @GetMapping("/payments")
    public ResponseEntity<?> getPayments(@AuthenticationPrincipal UserDetails userDetails) {
        // এখানে PaymentRepository থেকে student এর সব payment আনতে হবে
        return ResponseEntity.ok("Payment history will go here");
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getStudentProfile() {
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            System.out.println("Fetching profile for student: " + email);
            
            // Find user by email
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Find student by user
            Student student = studentRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Student profile not found"));
            
            // Create response with student data
            Map<String, Object> response = new HashMap<>();
            response.put("studentID", student.getStudentID());
            response.put("fullName", student.getFullName());
            response.put("rollNumber", "Not Set"); // You can add this field to Student model if needed
            response.put("department", student.getDepartment());
            response.put("batch", student.getBatch());
            response.put("currentSemester", student.getCurrentSemester());
            response.put("mobileNO", student.getMobileNO());
            response.put("address", student.getAddress());
            
            // Add hall information
            if (student.getHall() != null) {
                Map<String, Object> hallInfo = new HashMap<>();
                hallInfo.put("hallID", student.getHall().getHallID());
                hallInfo.put("hallName", student.getHall().getHallName());
                response.put("hall", hallInfo);
            }
            
            // Add user information
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("userID", user.getUserId());
            userInfo.put("email", user.getEmail());
            userInfo.put("role", user.getRole());
            response.put("user", userInfo);
            
            System.out.println("Student profile data retrieved successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error fetching student profile: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch student profile");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Add these to a new or existing StudentController

    @GetMapping("/dues")
    public ResponseEntity<?> getStudentDues(Authentication authentication) {
        // Get the email of the logged-in user
        String userEmail = authentication.getName();
        
        // Find the student associated with this user
        Student student = studentRepository.findByUserEmail(userEmail) // Assumes you add this method to StudentRepository
                .orElseThrow(() -> new RuntimeException("Student profile not found for the logged-in user."));
                
        DuesDto dues = feeService.calculateDuesForStudent(student);
        return ResponseEntity.ok(dues);
    }
    @PostMapping("/pay")
public ResponseEntity<?> processPayment(@RequestBody PaymentRequestDto paymentRequest, Authentication authentication) {
    try {
        String userEmail = authentication.getName();
        
        // Convert string values to enums
        Payment.PaymentType paymentType = Payment.PaymentType.valueOf(paymentRequest.getPaymentType().toUpperCase());
        Payment.PaymentMethod paymentMethod = Payment.PaymentMethod.valueOf(paymentRequest.getPaymentMethod().toUpperCase());
        
        Payment payment = paymentService.processPayment(
            userEmail,
            paymentRequest.getAmount(),
            paymentType,
            paymentMethod,
            paymentRequest.getPaymentReference()
        );
        
        return ResponseEntity.ok(payment);
    } catch (Exception e) {
        return ResponseEntity.badRequest().body("Payment failed: " + e.getMessage());
    }
}

    @GetMapping("/payment-history")
    public ResponseEntity<?> getPaymentHistory(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            List<Payment> payments = paymentService.getPaymentHistory(userEmail);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching payment history: " + e.getMessage());
        }
    }

    
    @GetMapping("/registration-status")
public ResponseEntity<?> getRegistrationStatus(Authentication authentication) {
    try {
        String userEmail = authentication.getName();
        
        // Get student dues to check payment status
        Student student = studentRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Student profile not found"));
        
        DuesDto dues = feeService.calculateDuesForStudent(student);
        
        // Create registration status response
        Map<String, Object> response = new HashMap<>();
        
        // Check if both hall and semester fees are paid by checking if amounts are zero
        boolean semesterPaid = dues.getSemesterFee().compareTo(BigDecimal.ZERO) == 0;
        boolean hallPaid = dues.getHallFee().compareTo(BigDecimal.ZERO) == 0;
        boolean isRegistrationComplete = semesterPaid && hallPaid;
        
        if (isRegistrationComplete) {
            response.put("status", "Registration Complete");
            response.put("statusClass", "bg-green-100 border-green-500 text-green-800");
            response.put("iconClass", "fas fa-check-circle text-green-500");
            response.put("isComplete", true);
        } else {
            response.put("status", "Pending Hall & Dept. Approval");
            response.put("statusClass", "bg-red-100 border-red-500 text-red-800");
            response.put("iconClass", "fas fa-exclamation-circle text-red-500");
            response.put("isComplete", false);
        }
        
        // Add debug information
        response.put("semesterFee", dues.getSemesterFee());
        response.put("hallFee", dues.getHallFee());
        response.put("totalPayable", dues.getTotalPayable());
        response.put("debug", "Semester paid: " + semesterPaid + ", Hall paid: " + hallPaid);
        
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        System.err.println("Error fetching registration status: " + e.getMessage());
        e.printStackTrace();
        
        // Return error response
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", "Error loading registration status");
        errorResponse.put("statusClass", "bg-red-100 border-red-500 text-red-800");
        errorResponse.put("iconClass", "fas fa-exclamation-circle text-red-500");
        errorResponse.put("isComplete", false);
        errorResponse.put("error", e.getMessage());
        
        return ResponseEntity.ok(errorResponse);
    }
}

    // 🔹 Get All Notices for Students
    @GetMapping("/notices")
    public ResponseEntity<?> getAllNoticesForStudent() {
        try {
            // Students can view all notices posted by admin
            return ResponseEntity.ok(noticeService.getAllNotices());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching notices: " + e.getMessage());
        }
    }

    // 🔹 Debug endpoint to test notices without authentication
    @GetMapping("/debug/notices")
    public ResponseEntity<?> debugNoticesForStudent() {
        try {
            // Test endpoint that doesn't require authentication
            return ResponseEntity.ok(noticeService.getAllNotices());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching notices: " + e.getMessage());
        }
    }

    // 🔹 Test endpoint under /api/test/ to verify it works
    @GetMapping("/../test/notices")
    public ResponseEntity<?> testNotices() {
        try {
            return ResponseEntity.ok(noticeService.getAllNotices());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}
