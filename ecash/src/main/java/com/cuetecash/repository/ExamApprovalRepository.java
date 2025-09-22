package com.cuetecash.repository;

import com.cuetecash.model.ExamApproval;
import com.cuetecash.model.Officer;
import com.cuetecash.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamApprovalRepository extends JpaRepository<ExamApproval, Long> {
    
    List<ExamApproval> findByStatus(ExamApproval.ApprovalStatus status);
    
    List<ExamApproval> findByOfficer(Officer officer);
    
    Optional<ExamApproval> findByPayment(Payment payment);
    
    List<ExamApproval> findByApprovalType(ExamApproval.ApprovalType approvalType);
    
    List<ExamApproval> findByStatusAndApprovalType(ExamApproval.ApprovalStatus status, 
                                                   ExamApproval.ApprovalType approvalType);
}
