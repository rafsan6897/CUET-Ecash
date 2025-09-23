package com.cuetecash.repository;

import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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

    // New methods for admin functionality
    @Query("SELECT p FROM Payment p JOIN FETCH p.student s JOIN FETCH s.user JOIN FETCH s.hall ORDER BY p.paymentDate DESC")
    List<Payment> findAllByOrderByPaymentDateDesc();

    @Query("SELECT p FROM Payment p JOIN FETCH p.student s JOIN FETCH s.user JOIN FETCH s.hall WHERE p.status = :status ORDER BY p.paymentDate DESC")
    List<Payment> findByStatusOrderByPaymentDateDesc(@Param("status") Payment.PaymentStatus status);

    @Query("SELECT p FROM Payment p " +
           "JOIN FETCH p.student s " +
           "JOIN FETCH s.user u " +
           "JOIN FETCH s.hall h " +
           "WHERE (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "       LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(p.transactionId) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:batch IS NULL OR :batch = 0 OR s.batch = :batch) " +
           "AND (:hallId IS NULL OR :hallId = 0 OR h.hallID = :hallId) " +
           "AND (:status IS NULL OR p.status = :status) " +
           "ORDER BY p.paymentDate DESC")
    List<Payment> findPaymentsWithFilters(@Param("searchTerm") String searchTerm,
                                        @Param("batch") Integer batch,
                                        @Param("hallId") Long hallId,
                                        @Param("status") Payment.PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p")
    BigDecimal sumAllPaymentAmounts();

    Long countByStatus(Payment.PaymentStatus status);
}
