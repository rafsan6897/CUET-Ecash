package com.cuetecash.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class DuesDto {
    private BigDecimal semesterFee;
    private BigDecimal hallFee;
    private BigDecimal semesterLateFine;
    private BigDecimal hallLateFine;
    private BigDecimal totalPayable;
    
    // Additional fields for better frontend display
    @Builder.Default
    private boolean semesterFeePaid = false;
    
    @Builder.Default
    private boolean hallFeePaid = false;
    
    @Builder.Default
    private boolean allFeesPaid = false;
    
    private BigDecimal totalPaidAmount;
    private String paymentStatus; // "Paid", "Partially Paid", "Unpaid"
}