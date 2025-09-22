package com.cuetecash.repository;

import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStudent(Student student);
    List<Payment> findByStudentOrderByPaymentDateDesc(Student student);
    List<Payment> findByStudentAndStatus(Student student, Payment.PaymentStatus status);
    Optional<Payment> findByTransactionId(String transactionId);
    List<Payment> findByStatus(Payment.PaymentStatus status);
    boolean existsByTransactionId(String transactionId);
    
    @Query("SELECT p FROM Payment p JOIN FETCH p.student WHERE p.status = :status ORDER BY p.paymentDate DESC")
    List<Payment> findByStatusWithStudent(Payment.PaymentStatus status);
}
