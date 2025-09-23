package com.cuetecash.Service;

import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import com.cuetecash.repository.PaymentRepository;
import com.cuetecash.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Transactional
    public Payment processPayment(String studentEmail, BigDecimal amount, 
                                Payment.PaymentType paymentType, 
                                Payment.PaymentMethod paymentMethod, 
                                String paymentReference) {
        
        // Find student
        Student student = studentRepository.findByUserEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Generate unique transaction ID
        String transactionId = generateTransactionId();
        
        // Ensure transaction ID is unique
        while (paymentRepository.existsByTransactionId(transactionId)) {
            transactionId = generateTransactionId();
        }

        // Create payment record
        Payment payment = new Payment(student, amount, paymentType, paymentMethod, 
                                    transactionId, paymentReference);

        return paymentRepository.save(payment);
    }

    public List<Payment> getPaymentHistory(String studentEmail) {
        Student student = studentRepository.findByUserEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        return paymentRepository.findByStudentOrderByPaymentDateDesc(student);
    }

    public List<Payment> getPendingPayments() {
        return paymentRepository.findByStatusWithStudent(Payment.PaymentStatus.PENDING);
    }

    // New methods for admin functionality
    public List<Payment> getAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc();
    }

    public List<Payment> getPaymentsByStatus(Payment.PaymentStatus status) {
        return paymentRepository.findByStatusOrderByPaymentDateDesc(status);
    }

    public List<Payment> searchPayments(String searchTerm, Integer batch, Long hallId, String status) {
        // If all filters are empty, return all payments
        if ((searchTerm == null || searchTerm.trim().isEmpty()) && 
            (batch == null || batch == 0) && 
            (hallId == null || hallId == 0) && 
            (status == null || status.equals("All Status"))) {
            return getAllPayments();
        }

        // Convert status string to enum
        Payment.PaymentStatus paymentStatus = null;
        if (status != null && !status.equals("All Status")) {
            try {
                paymentStatus = Payment.PaymentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid status, ignore
            }
        }

        return paymentRepository.findPaymentsWithFilters(searchTerm, batch, hallId, paymentStatus);
    }

    public Long getTotalPaymentCount() {
        return paymentRepository.count();
    }

    public BigDecimal getTotalPaymentAmount() {
        return paymentRepository.sumAllPaymentAmounts();
    }

    public Long getPaymentCountByStatus(Payment.PaymentStatus status) {
        return paymentRepository.countByStatus(status);
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}
