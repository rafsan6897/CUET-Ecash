package com.cuetecash.Service;

import com.cuetecash.model.ExamApproval;
import com.cuetecash.model.Officer;
import com.cuetecash.model.Payment;
import com.cuetecash.repository.ExamApprovalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExamApprovalService {

    @Autowired
    private ExamApprovalRepository examApprovalRepository;

    @Transactional
    public ExamApproval createApprovalRequest(Payment payment, ExamApproval.ApprovalType approvalType) {
        System.out.println("=== ExamApprovalService: Creating approval request ===");
        System.out.println("Payment ID: " + payment.getPaymentId());
        System.out.println("Approval Type: " + approvalType);
        
        ExamApproval examApproval = new ExamApproval(payment, approvalType, LocalDate.now());
        
        System.out.println("ExamApproval object created, saving to database...");
        ExamApproval saved = examApprovalRepository.save(examApproval);
        
        System.out.println("ExamApproval saved with ID: " + saved.getApprovalId());
        System.out.println("Status: " + saved.getStatus());
        System.out.println("=== End createApprovalRequest ===");
        
        return saved;
    }

    @Transactional
    public ExamApproval approveRequest(Long approvalId, Officer officer) {
        ExamApproval examApproval = examApprovalRepository.findById(approvalId)
                .orElseThrow(() -> new RuntimeException("Exam approval request not found"));
        
        examApproval.setStatus(ExamApproval.ApprovalStatus.Approved);
        examApproval.setApprovalDate(LocalDate.now());
        examApproval.setOfficer(officer);
        
        return examApprovalRepository.save(examApproval);
    }

    @Transactional
    public ExamApproval rejectRequest(Long approvalId, Officer officer) {
        ExamApproval examApproval = examApprovalRepository.findById(approvalId)
                .orElseThrow(() -> new RuntimeException("Exam approval request not found"));
        
        examApproval.setStatus(ExamApproval.ApprovalStatus.Rejected);
        examApproval.setApprovalDate(LocalDate.now());
        examApproval.setOfficer(officer);
        
        return examApprovalRepository.save(examApproval);
    }

    @Transactional
    public ExamApproval approveByPayment(Payment payment, Officer officer) {
        System.out.println("=== ExamApprovalService: approveByPayment ===");
        System.out.println("Payment ID: " + payment.getPaymentId());
        System.out.println("Officer ID: " + officer.getOfficerID());
        
        // Find existing approval request for this payment
        ExamApproval examApproval = examApprovalRepository.findByPayment(payment)
                .orElse(null);
        
        if (examApproval == null) {
            System.out.println("No existing approval found, creating new one...");
            // Create new approval record if none exists
            ExamApproval.ApprovalType approvalType = determineApprovalType(payment);
            examApproval = createApprovalRequest(payment, approvalType);
        } else {
            System.out.println("Found existing approval with ID: " + examApproval.getApprovalId());
        }
        
        examApproval.setStatus(ExamApproval.ApprovalStatus.Approved);
        examApproval.setApprovalDate(LocalDate.now());
        examApproval.setOfficer(officer);
        
        System.out.println("Updating approval status to Approved...");
        ExamApproval saved = examApprovalRepository.save(examApproval);
        
        System.out.println("Final ExamApproval ID: " + saved.getApprovalId());
        System.out.println("Final Status: " + saved.getStatus());
        System.out.println("=== End approveByPayment ===");
        
        return saved;
    }

    @Transactional
    public ExamApproval rejectByPayment(Payment payment, Officer officer) {
        System.out.println("=== ExamApprovalService: rejectByPayment ===");
        System.out.println("Payment ID: " + payment.getPaymentId());
        System.out.println("Officer ID: " + officer.getOfficerID());
        
        // Find existing approval request for this payment
        ExamApproval examApproval = examApprovalRepository.findByPayment(payment)
                .orElse(null);
        
        if (examApproval == null) {
            System.out.println("No existing approval found, creating new one...");
            // Create new approval record if none exists
            ExamApproval.ApprovalType approvalType = determineApprovalType(payment);
            examApproval = createApprovalRequest(payment, approvalType);
        } else {
            System.out.println("Found existing approval with ID: " + examApproval.getApprovalId());
        }
        
        examApproval.setStatus(ExamApproval.ApprovalStatus.Rejected);
        examApproval.setApprovalDate(LocalDate.now());
        examApproval.setOfficer(officer);
        
        System.out.println("Updating approval status to Rejected...");
        ExamApproval saved = examApprovalRepository.save(examApproval);
        
        System.out.println("Final ExamApproval ID: " + saved.getApprovalId());
        System.out.println("Final Status: " + saved.getStatus());
        System.out.println("=== End rejectByPayment ===");
        
        return saved;
    }

    public List<ExamApproval> getPendingApprovals() {
        return examApprovalRepository.findByStatus(ExamApproval.ApprovalStatus.Pending);
    }

    public List<ExamApproval> getApprovalsByOfficer(Officer officer) {
        return examApprovalRepository.findByOfficer(officer);
    }

    private ExamApproval.ApprovalType determineApprovalType(Payment payment) {
        switch (payment.getPaymentType()) {
            case HALL:
                return ExamApproval.ApprovalType.HallFee;
            case SEMESTER:
                return ExamApproval.ApprovalType.SemesterFee;
            case BOTH:
                // Default to SemesterFee for BOTH type
                return ExamApproval.ApprovalType.SemesterFee;
            default:
                return ExamApproval.ApprovalType.SemesterFee;
        }
    }
}
