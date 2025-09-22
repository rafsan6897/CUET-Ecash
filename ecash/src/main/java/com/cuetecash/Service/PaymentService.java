package com.cuetecash.Service;

import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import com.cuetecash.repository.PaymentRepository;
import com.cuetecash.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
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

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}
