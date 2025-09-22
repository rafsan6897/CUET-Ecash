package com.cuetecash.dto;

import com.cuetecash.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String jwt;
    private User.Role role;
    private String name;
}