package com.cuetecash.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class OfficerRequestDto {
    @NotEmpty
    private String fullName;
    
    @NotEmpty
    private String designation;
    
    private String department;
    
    @NotEmpty
    @Email
    private String email;
    
    @NotEmpty
    private String password;
}
