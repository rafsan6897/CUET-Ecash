package com.cuetecash.controller;

import com.cuetecash.Service.ExamApprovalService;
import com.cuetecash.Service.NoticeService;
import com.cuetecash.Service.PaymentService;
import com.cuetecash.model.ExamApproval;
import com.cuetecash.model.Officer;
import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import com.cuetecash.model.User;
import com.cuetecash.repository.OfficerRepository;
import com.cuetecash.repository.PaymentRepository;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;
import com.cuetecash.Service.FeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.cuetecash.dto.DuesDto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/officer")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class OfficerController {

    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OfficerRepository officerRepository;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private ExamApprovalService examApprovalService;
    
    @Autowired
    private FeeService feeService;
    
    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/overview")
    public ResponseEntity<?> getOfficerOverview(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Officer officer = officerRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Officer profile not found"));
            
            return ResponseEntity.ok(officer);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching officer data: " + e.getMessage());
        }
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<?> getPendingApprovals(@RequestParam(required = false) String type) {
        try {
            List<Payment> pendingPayments = paymentService.getPendingPayments();
            System.out.println("Found " + pendingPayments.size() + " pending payments");
            for (Payment payment : pendingPayments) {
                System.out.println("Payment ID: " + payment.getPaymentId() + 
                                 ", Status: " + payment.getStatus() + 
                                 ", Student: " + (payment.getStudent() != null ? payment.getStudent().getFullName() : "null"));
            }
            return ResponseEntity.ok(pendingPayments);
        } catch (Exception e) {
            System.err.println("Error fetching pending approvals: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error fetching pending approvals: " + e.getMessage());
        }
    }

    // Debug endpoint - remove after testing
    @GetMapping("/debug/all-payments")
    public ResponseEntity<?> getAllPayments() {
        try {
            List<Payment> allPayments = paymentRepository.findAll();
            System.out.println("Total payments in database: " + allPayments.size());
            for (Payment payment : allPayments) {
                System.out.println("Payment ID: " + payment.getPaymentId() + 
                                 ", Status: " + payment.getStatus() + 
                                 ", Amount: " + payment.getAmount() +
                                 ", Student: " + (payment.getStudent() != null ? payment.getStudent().getFullName() : "null"));
            }
            return ResponseEntity.ok(allPayments);
        } catch (Exception e) {
            System.err.println("Error fetching all payments: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/approve/{paymentId}")
    public ResponseEntity<?> approvePayment(@PathVariable Long paymentId, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Officer officer = officerRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Officer profile not found"));

            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Update payment status
            payment.setStatus(Payment.PaymentStatus.VERIFIED);
            payment.setVerifiedDate(LocalDateTime.now());
            payment.setVerifiedBy(officer);

            paymentRepository.save(payment);

            // Create or update exam approval record
            ExamApproval examApproval = examApprovalService.approveByPayment(payment, officer);
            
            System.out.println("Payment approved and ExamApproval record created/updated: " + examApproval.getApprovalId());

            return ResponseEntity.ok("Payment approved successfully");
        } catch (Exception e) {
            System.err.println("Error approving payment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error approving payment: " + e.getMessage());
        }
    }

    @PostMapping("/reject/{paymentId}")
    public ResponseEntity<?> rejectPayment(@PathVariable Long paymentId, 
                                         @RequestParam String reason,
                                         Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Officer officer = officerRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Officer profile not found"));

            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Update payment status
            payment.setStatus(Payment.PaymentStatus.REJECTED);
            payment.setVerifiedDate(LocalDateTime.now());
            payment.setVerifiedBy(officer);

            paymentRepository.save(payment);

            // Create or update exam approval record
            ExamApproval examApproval = examApprovalService.rejectByPayment(payment, officer);
            
            System.out.println("Payment rejected and ExamApproval record created/updated: " + examApproval.getApprovalId());

            return ResponseEntity.ok("Payment rejected successfully");
        } catch (Exception e) {
            System.err.println("Error rejecting payment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error rejecting payment: " + e.getMessage());
        }
    }

    // New endpoint to get exam approvals
    @GetMapping("/exam-approvals")
    public ResponseEntity<?> getExamApprovals(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Officer officer = officerRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Officer profile not found"));

            List<ExamApproval> examApprovals = examApprovalService.getApprovalsByOfficer(officer);
            return ResponseEntity.ok(examApprovals);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching exam approvals: " + e.getMessage());
        }
    }

    // New endpoint to get pending exam approvals
    @GetMapping("/pending-exam-approvals")
    public ResponseEntity<?> getPendingExamApprovals() {
        try {
            List<ExamApproval> pendingApprovals = examApprovalService.getPendingApprovals();
            return ResponseEntity.ok(pendingApprovals);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching pending exam approvals: " + e.getMessage());
        }
    }

    // Debug endpoint to test ExamApproval creation
    @PostMapping("/debug/create-exam-approval/{paymentId}")
    public ResponseEntity<?> debugCreateExamApproval(@PathVariable Long paymentId, Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Officer officer = officerRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Officer profile not found"));

            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            System.out.println("=== DEBUG: Creating ExamApproval ===");
            System.out.println("Payment ID: " + payment.getPaymentId());
            System.out.println("Payment Type: " + payment.getPaymentType());
            System.out.println("Officer ID: " + officer.getOfficerID());
            
            // Test creating exam approval
            ExamApproval examApproval = examApprovalService.approveByPayment(payment, officer);
            
            System.out.println("ExamApproval created with ID: " + examApproval.getApprovalId());
            System.out.println("Status: " + examApproval.getStatus());
            System.out.println("Approval Type: " + examApproval.getApprovalType());
            
            return ResponseEntity.ok(examApproval);
        } catch (Exception e) {
            System.err.println("=== DEBUG: Error creating ExamApproval ===");
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error creating exam approval: " + e.getMessage());
        }
    }

    // Debug endpoint to check all exam approvals
    @GetMapping("/debug/all-exam-approvals")
    public ResponseEntity<?> getAllExamApprovals() {
        try {
            List<ExamApproval> allApprovals = examApprovalService.getPendingApprovals();
            System.out.println("Total ExamApproval records: " + allApprovals.size());
            for (ExamApproval approval : allApprovals) {
                System.out.println("Approval ID: " + approval.getApprovalId() + 
                                 ", Status: " + approval.getStatus() + 
                                 ", Type: " + approval.getApprovalType() +
                                 ", Payment ID: " + (approval.getPayment() != null ? approval.getPayment().getPaymentId() : "null"));
            }
            return ResponseEntity.ok(allApprovals);
        } catch (Exception e) {
            System.err.println("Error fetching all exam approvals: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // Debug endpoint to check all students
    @GetMapping("/debug/all-students")
    public ResponseEntity<?> getAllStudents() {
        try {
            List<Student> allStudents = studentRepository.findAll();
            System.out.println("=== ALL STUDENTS DEBUG ===");
            System.out.println("Total students in database: " + allStudents.size());
            
            List<Map<String, Object>> studentList = new ArrayList<>();
            for (Student student : allStudents) {
                Map<String, Object> studentInfo = new HashMap<>();
                studentInfo.put("studentId", student.getStudentID());
                studentInfo.put("rollNumber", student.getRollNumber());
                studentInfo.put("fullName", student.getFullName());
                studentInfo.put("batch", student.getBatch());
                studentInfo.put("department", student.getDepartment());
                studentInfo.put("email", student.getUser() != null ? student.getUser().getEmail() : "No User");
                studentList.add(studentInfo);
                
                System.out.println("Student: " + student.getFullName() + 
                                 ", Roll: " + student.getRollNumber() + 
                                 ", Batch: " + student.getBatch() + 
                                 ", Dept: " + student.getDepartment());
            }
            System.out.println("=== END ALL STUDENTS DEBUG ===");
            
            return ResponseEntity.ok(studentList);
        } catch (Exception e) {
            System.err.println("Error fetching all students: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // Search students by roll number or name
    @GetMapping("/search-students")
    public ResponseEntity<?> searchStudents(@RequestParam String query) {
        try {
            System.out.println("=== SEARCH STUDENTS DEBUG ===");
            System.out.println("Search query received: " + query);
            
            List<Student> students = studentRepository.findByRollNumberContainingOrFullNameContainingIgnoreCase(query);
            System.out.println("Students found from repository: " + students.size());
            
            // Create response with student data and dues information
            List<Map<String, Object>> studentResults = new ArrayList<>();
            
            for (Student student : students) {
                System.out.println("Processing student: " + student.getFullName() + " (Roll: " + student.getRollNumber() + ")");
                
                Map<String, Object> studentData = new HashMap<>();
                studentData.put("studentId", student.getStudentID());
                studentData.put("rollNumber", student.getRollNumber());
                studentData.put("fullName", student.getFullName());
                studentData.put("batch", student.getBatch());
                studentData.put("currentSemester", student.getCurrentSemester());
                studentData.put("department", student.getDepartment());
                studentData.put("hall", student.getHall() != null ? student.getHall().getHallName() : "Not Assigned");
                studentData.put("email", student.getUser() != null ? student.getUser().getEmail() : "Not Available");
                studentData.put("mobile", student.getMobileNO());
                studentData.put("address", student.getAddress());
                
                // Calculate dues status
                try {
                    DuesDto dues = feeService.calculateDuesForStudent(student);
                    boolean hasDues = dues.getTotalPayable().compareTo(BigDecimal.ZERO) > 0;
                    studentData.put("duesStatus", hasDues ? "Due" : "Paid");
                    studentData.put("totalDues", dues.getTotalPayable());
                    studentData.put("semesterFee", dues.getSemesterFee());
                    studentData.put("hallFee", dues.getHallFee());
                    System.out.println("Dues calculated for " + student.getFullName() + ": " + dues.getTotalPayable());
                } catch (Exception e) {
                    System.err.println("Error calculating dues for student " + student.getFullName() + ": " + e.getMessage());
                    studentData.put("duesStatus", "Error");
                    studentData.put("totalDues", BigDecimal.ZERO);
                }
                
                studentResults.add(studentData);
            }
            
            System.out.println("Total student results prepared: " + studentResults.size());
            System.out.println("=== END SEARCH DEBUG ===");
            
            return ResponseEntity.ok(studentResults);
        } catch (Exception e) {
            System.err.println("Error searching students: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error searching students: " + e.getMessage());
        }
    }

    // Search students by roll number range
    @GetMapping("/search-students-range")
    public ResponseEntity<?> searchStudentsByRange(@RequestParam String startRoll, @RequestParam String endRoll) {
        try {
            List<Student> students = studentRepository.findByRollNumberBetween(startRoll, endRoll);
            
            // Create response with student data and dues information
            List<Map<String, Object>> studentResults = new ArrayList<>();
            
            for (Student student : students) {
                Map<String, Object> studentData = new HashMap<>();
                studentData.put("studentId", student.getStudentID());
                studentData.put("rollNumber", student.getRollNumber());
                studentData.put("fullName", student.getFullName());
                studentData.put("batch", student.getBatch());
                studentData.put("currentSemester", student.getCurrentSemester());
                studentData.put("department", student.getDepartment());
                studentData.put("hall", student.getHall() != null ? student.getHall().getHallName() : "Not Assigned");
                studentData.put("email", student.getUser() != null ? student.getUser().getEmail() : "Not Available");
                studentData.put("mobile", student.getMobileNO());
                studentData.put("address", student.getAddress());
                
                // Calculate dues status
                try {
                    DuesDto dues = feeService.calculateDuesForStudent(student);
                    boolean hasDues = dues.getTotalPayable().compareTo(BigDecimal.ZERO) > 0;
                    studentData.put("duesStatus", hasDues ? "Due" : "Paid");
                    studentData.put("totalDues", dues.getTotalPayable());
                    studentData.put("semesterFee", dues.getSemesterFee());
                    studentData.put("hallFee", dues.getHallFee());
                } catch (Exception e) {
                    studentData.put("duesStatus", "Error");
                    studentData.put("totalDues", BigDecimal.ZERO);
                }
                
                studentResults.add(studentData);
            }
            
            return ResponseEntity.ok(studentResults);
        } catch (Exception e) {
            System.err.println("Error searching students by range: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error searching students by range: " + e.getMessage());
        }
    }

    // Get detailed student information by ID
    @GetMapping("/student-details/{studentId}")
    public ResponseEntity<?> getStudentDetails(@PathVariable Long studentId) {
        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("studentId", student.getStudentID());
            studentData.put("rollNumber", student.getRollNumber());
            studentData.put("fullName", student.getFullName());
            studentData.put("batch", student.getBatch());
            studentData.put("currentSemester", student.getCurrentSemester());
            studentData.put("department", student.getDepartment());
            studentData.put("hall", student.getHall() != null ? student.getHall().getHallName() : "Not Assigned");
            studentData.put("email", student.getUser() != null ? student.getUser().getEmail() : "Not Available");
            studentData.put("mobile", student.getMobileNO());
            studentData.put("address", student.getAddress());
            
            // Calculate dues information
            DuesDto dues = feeService.calculateDuesForStudent(student);
            studentData.put("duesStatus", dues.getTotalPayable().compareTo(BigDecimal.ZERO) > 0 ? "Due" : "Paid");
            studentData.put("totalDues", dues.getTotalPayable());
            studentData.put("semesterFee", dues.getSemesterFee());
            studentData.put("hallFee", dues.getHallFee());
            studentData.put("semesterLateFine", dues.getSemesterLateFine());
            studentData.put("hallLateFine", dues.getHallLateFine());
            
            // Get payment history
            List<Payment> payments = paymentRepository.findByStudent(student);
            List<Map<String, Object>> paymentHistory = new ArrayList<>();
            
            for (Payment payment : payments) {
                Map<String, Object> paymentData = new HashMap<>();
                paymentData.put("paymentId", payment.getPaymentId());
                paymentData.put("amount", payment.getAmount());
                paymentData.put("paymentType", payment.getPaymentType());
                paymentData.put("paymentMethod", payment.getPaymentMethod());
                paymentData.put("status", payment.getStatus());
                paymentData.put("transactionId", payment.getTransactionId());
                paymentData.put("paymentDate", payment.getPaymentDate());
                paymentData.put("verifiedDate", payment.getVerifiedDate());
                paymentHistory.add(paymentData);
            }
            
            studentData.put("paymentHistory", paymentHistory);
            
            return ResponseEntity.ok(studentData);
        } catch (Exception e) {
            System.err.println("Error fetching student details: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error fetching student details: " + e.getMessage());
        }
    }

    // 🔹 Get All Notices for Officers
    @GetMapping("/notices")
    public ResponseEntity<?> getAllNoticesForOfficer() {
        try {
            // Officers can view all notices posted by admin
            return ResponseEntity.ok(noticeService.getAllNotices());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching notices: " + e.getMessage());
        }
    }

    // 🔹 Debug endpoint to test notices without authentication  
    @GetMapping("/debug/notices")
    public ResponseEntity<?> debugNoticesForOfficer() {
        try {
            // Test endpoint that doesn't require authentication
            return ResponseEntity.ok(noticeService.getAllNotices());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching notices: " + e.getMessage());
        }
    }
}
