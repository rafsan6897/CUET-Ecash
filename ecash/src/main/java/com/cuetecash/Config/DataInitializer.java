package com.cuetecash.Config;

import com.cuetecash.model.Admin;
import com.cuetecash.model.Hall;
import com.cuetecash.model.Officer;
import com.cuetecash.model.User;
import com.cuetecash.repository.AdminRepository;
import com.cuetecash.repository.HallRepository;
import com.cuetecash.repository.OfficerRepository;
import com.cuetecash.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private OfficerRepository officerRepository;
    
    @Autowired
    private HallRepository hallRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("Starting data initialization...");
        
        // Create default halls if not exist
        if (hallRepository.count() == 0) {
            System.out.println("Creating default halls...");
            Hall[] halls = {
                createHall("Dr. Qudrat-e-Khuda Hall", 200),
                createHall("Shahid Tareq Hall", 180),
                createHall("Kazi Nazrul Islam Hall", 150),
                createHall("Moktijudda Hall", 300),
                createHall("Shahid Abu Sayed Hall", 250),
                createHall("Sofia Kamal Hall", 220),
                createHall("Shahid Mohammad Shah Hall", 280),
                createHall("Begum Shamsun Nahar Hall", 300)
           
            };
            
            for (Hall hall : halls) {
                hallRepository.save(hall);
                System.out.println("Created hall: " + hall.getHallName());
            }
        }
        
        // Create default admin if not exists
        if (!userRepository.existsByEmail("admin@cuet.ac.bd")) {
            System.out.println("Creating default admin...");
            User adminUser = new User(
                "admin@cuet.ac.bd",
                passwordEncoder.encode("admin123"),
                User.Role.Admin
            );
            System.out.println("Admin user role before save: " + adminUser.getRole());
            userRepository.save(adminUser);
            System.out.println("Admin user role after save: " + adminUser.getRole());
            
            Admin admin = new Admin();
            admin.setUser(adminUser);
            admin.setFullName("System Administrator");
            admin.setDesignation("System Admin");
            adminRepository.save(admin);
            
            System.out.println("Default admin created: admin@cuet.ac.bd / admin123");
        } else {
            System.out.println("Admin already exists, checking role...");
            User existingAdmin = userRepository.findByEmail("admin@cuet.ac.bd").orElse(null);
            if (existingAdmin != null) {
                System.out.println("Existing admin role: " + existingAdmin.getRole());
            }
        }
        
        // Create default officer if not exists
        if (!userRepository.existsByEmail("officer@cuet.ac.bd")) {
            System.out.println("Creating default officer...");
            User officerUser = new User(
                "officer@cuet.ac.bd",
                passwordEncoder.encode("officer123"),
                User.Role.Officer
            );
            userRepository.save(officerUser);
            
            Officer officer = new Officer();
            officer.setUser(officerUser);
            officer.setFullName("Hall Officer");
            officer.setDesignation("Assistant Registrar");
            officer.setDepartment("Administration");
            officerRepository.save(officer);
            
            System.out.println("Default officer created: officer@cuet.ac.bd / officer123");
        }
        
        System.out.println("Data initialization completed!");
    }
    
    private Hall createHall(String name, int capacity) {
        Hall hall = new Hall();
        hall.setHallName(name);
        hall.setCapacity(capacity);
        return hall;
    }
}
