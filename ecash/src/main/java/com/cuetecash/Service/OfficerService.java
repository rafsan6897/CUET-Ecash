package com.cuetecash.Service;

import com.cuetecash.dto.OfficerRequestDto;
import com.cuetecash.model.Admin;
import com.cuetecash.model.Officer;
import com.cuetecash.model.User;
import com.cuetecash.repository.AdminRepository;
import com.cuetecash.repository.OfficerRepository;
import com.cuetecash.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OfficerService {

    @Autowired
    private OfficerRepository officerRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    public Officer createOfficer(OfficerRequestDto officerDto, String adminEmail) {
        // Check if email already exists
        if (userRepository.findByEmail(officerDto.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        
        // Find admin
        User adminUser = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        Admin admin = adminRepository.findByUser(adminUser)
                .orElseThrow(() -> new RuntimeException("Admin profile not found"));

        // Create User account
        User user = new User();
        user.setEmail(officerDto.getEmail());
        user.setPassword(passwordEncoder.encode(officerDto.getPassword()));
        user.setRole(User.Role.Officer);
        user = userRepository.save(user);

        // Create Officer profile
        Officer officer = new Officer();
        officer.setFullName(officerDto.getFullName());
        officer.setDesignation(officerDto.getDesignation());
        officer.setDepartment(officerDto.getDepartment());
        officer.setUser(user);
        officer.setAddedByAdmin(admin);

        return officerRepository.save(officer);
    }

    public List<Officer> getAllOfficers() {
        return officerRepository.findAll();
    }
}
