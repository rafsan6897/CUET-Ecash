package com.cuetecash.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequestDto {
    @NotNull
    @Positive
    private BigDecimal amount;
    
    @NotEmpty
    private String paymentType; // "SEMESTER", "HALL", "BOTH"
    
    @NotEmpty
    private String paymentMethod; // "BKASH", "NAGAD", "ROCKET", "BANK_TRANSFER"
    
    @NotEmpty
    private String paymentReference; // Mobile banking reference number
}
