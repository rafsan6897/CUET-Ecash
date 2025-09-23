package com.cuetecash.controller;

import com.cuetecash.dto.AuthRequest;
import com.cuetecash.dto.AuthResponse;
import com.cuetecash.dto.StudentSignupRequest;
import com.cuetecash.model.Admin;
import com.cuetecash.model.Officer;
import com.cuetecash.model.Student;
import com.cuetecash.model.User;
import com.cuetecash.repository.AdminRepository;
import com.cuetecash.repository.OfficerRepository;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;
import com.cuetecash.security.JwtUtil;
import com.cuetecash.Service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private AdminRepository adminRepository;
    @Autowired
    private OfficerRepository officerRepository;


    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@Valid @RequestBody AuthRequest authRequest) {
        try {
            System.out.println("Login attempt for email: " + authRequest.getEmail());
            
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
            );

            final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getEmail());
            final String jwt = jwtUtil.generateToken(userDetails);
            User user = userRepository.findByEmail(authRequest.getEmail()).orElseThrow();
            
            String name = "";
            switch (user.getRole()) {
                case Student -> {
                    Student student = studentRepository.findByUser(user)
                            .orElseThrow(() -> new RuntimeException("Student not found"));
                    name = student.getFullName();
                }
                case Admin -> {
                    Admin admin = adminRepository.findByUser(user)
                            .orElseThrow(() -> new RuntimeException("Admin not found"));
                    name = admin.getFullName();
                }
                case Officer -> {
                    Officer officer = officerRepository.findByUser(user)
                            .orElseThrow(() -> new RuntimeException("Officer not found"));
                    name = officer.getFullName();
                }
                default -> {
                    System.out.println("Unknown role: " + user.getRole());
                    throw new RuntimeException("Unknown role: " + user.getRole());
                }
            }

            System.out.println("Login successful for: " + authRequest.getEmail());
            return ResponseEntity.ok(new AuthResponse(jwt, user.getRole(), name));
            
        } catch (BadCredentialsException e) {
            System.out.println("Login failed - Bad credentials for: " + authRequest.getEmail());
            return ResponseEntity.badRequest().body("Invalid email or password");
        } catch (Exception e) {
            System.out.println("Login failed - Error: " + e.getMessage());
            return ResponseEntity.badRequest().body("Login failed: " + e.getMessage());
        }
    }

    @PostMapping("/signup/student")
    public ResponseEntity<?> registerStudent(@Valid @RequestBody StudentSignupRequest signupRequest, BindingResult bindingResult) {
        try {
            System.out.println("Student signup attempt for email: " + signupRequest.getEmail());
            
            if (bindingResult.hasErrors()) {
                Map<String, String> errors = new HashMap<>();
                bindingResult.getFieldErrors().forEach(error -> 
                    errors.put(error.getField(), error.getDefaultMessage())
                );
                System.out.println("Validation errors: " + errors);
                return ResponseEntity.badRequest().body(errors);
            }
            
            authService.registerStudent(signupRequest);
            System.out.println("Student registered successfully: " + signupRequest.getEmail());
            return ResponseEntity.ok("Student registered successfully!");
            
        } catch (RuntimeException e) {
            System.out.println("Student signup failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            System.out.println("Student signup error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        try {
            // In a stateless JWT setup, logout is typically handled on the client side
            // by removing the token. But we can provide a confirmation endpoint.
            return ResponseEntity.ok("Logged out successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Logout failed: " + e.getMessage());
        }
    }

    // Temporary debug endpoint - remove after testing
    @GetMapping("/debug/users")
    public ResponseEntity<?> debugUsers() {
        try {
            boolean adminExists = userRepository.existsByEmail("admin@cuet.ac.bd");
            boolean officerExists = userRepository.existsByEmail("officer@cuet.ac.bd");
            
            Map<String, Object> debug = new HashMap<>();
            debug.put("adminExists", adminExists);
            debug.put("officerExists", officerExists);
            debug.put("totalUsers", userRepository.count());
            
            if (adminExists) {
                User admin = userRepository.findByEmail("admin@cuet.ac.bd").get();
                debug.put("adminRole", admin.getRole());
            }
            
            return ResponseEntity.ok(debug);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}
