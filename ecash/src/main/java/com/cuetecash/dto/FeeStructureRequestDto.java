package com.cuetecash.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class FeeStructureRequestDto {
    @NotNull
    private Integer batch;
    
    // For both Semester and Hall Fee
    private Integer semester;
    
    // For Semester Fee
    private String department;
    
    // For Hall Fee
    private Long hallId;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal amount;

    @DecimalMin("0.0")
    private BigDecimal lateFine;

    @NotEmpty
    private String deadline; // "YYYY-MM-DD"
}