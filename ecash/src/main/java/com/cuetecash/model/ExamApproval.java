package com.cuetecash.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "exam_approval")
@Data
public class ExamApproval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approval_id")
    private Long approvalId;

    @Column(name = "request_date")
    private LocalDate requestDate;
    
    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApprovalStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_type", nullable = false)
    private ApprovalType approvalType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officer_id")
    private Officer officer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    // Constructors
    public ExamApproval() {}

    public ExamApproval(Payment payment, ApprovalType approvalType, LocalDate requestDate) {
        this.payment = payment;
        this.approvalType = approvalType;
        this.requestDate = requestDate;
        this.status = ApprovalStatus.Pending;
    }

    public enum ApprovalStatus {
        Pending, Approved, Rejected
    }

    public enum ApprovalType {
        HallFee, SemesterFee
    }
}