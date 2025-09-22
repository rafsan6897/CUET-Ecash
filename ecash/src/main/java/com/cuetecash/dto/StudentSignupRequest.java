package com.cuetecash.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StudentSignupRequest {
    @NotEmpty(message = "Full name is required")
    private String fullName;

    @NotEmpty(message = "Roll number is required")
    private String rollNumber; // Using String to accommodate different formats

    @NotEmpty(message = "Department is required")
    private String department;

    @NotNull(message = "Batch is required")
    @Min(1)
    private Integer batch;

    @NotNull(message = "Current semester is required")
    @Min(1) @Max(12)
    private Integer currentSemester;

    @NotEmpty(message = "Mobile number is required")
    @Pattern(regexp = "^01[3-9]\\d{8}$", message = "Invalid mobile number format. Use: 01XXXXXXXXX")
    private String mobileNumber;

    @NotNull(message = "Hall ID is required")
    private Long hallId;

    @NotEmpty(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotEmpty(message = "Address is required")
    private String address;

    @NotEmpty(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}