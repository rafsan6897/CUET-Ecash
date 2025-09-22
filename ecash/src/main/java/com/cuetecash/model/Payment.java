package com.cuetecash.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@Table(name = "Payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @ManyToOne
    @JoinColumn(name = "student_id", referencedColumnName = "student_id")
    private Student student;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false)
    private PaymentType paymentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @Column(name = "transaction_id", nullable = false, unique = true)
    private String transactionId;

    @Column(name = "payment_reference")
    private String paymentReference; // For mobile banking reference

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;

    @ManyToOne
    @JoinColumn(name = "verified_by")
    private Officer verifiedBy;

    @Column(length = 500)
    private String remarks;

    public enum PaymentType {
        SEMESTER, HALL, BOTH
    }

    public enum PaymentMethod {
        BKASH, NAGAD, ROCKET, BANK_TRANSFER
    }

    public enum PaymentStatus {
        PENDING, VERIFIED, REJECTED
    }

    public Payment(Student student, BigDecimal amount, PaymentType paymentType, 
                   PaymentMethod paymentMethod, String transactionId, String paymentReference) {
        this.student = student;
        this.amount = amount;
        this.paymentType = paymentType;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
        this.paymentReference = paymentReference;
        this.status = PaymentStatus.PENDING;
        this.paymentDate = LocalDateTime.now();
    }
}