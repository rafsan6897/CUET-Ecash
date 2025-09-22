package com.cuetecash.Service;

import com.cuetecash.dto.StudentSignupRequest;
import com.cuetecash.model.Hall;
import com.cuetecash.model.Student;
import com.cuetecash.model.User;
import com.cuetecash.repository.HallRepository;
import com.cuetecash.repository.StudentRepository;
import com.cuetecash.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private HallRepository hallRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Student registerStudent(StudentSignupRequest signupRequest) {
        System.out.println("Starting student registration for: " + signupRequest.getEmail());
        System.out.println("Hall ID received: " + signupRequest.getHallId());
        
        try {
            if (userRepository.existsByEmail(signupRequest.getEmail())) {
                System.out.println("Email already exists: " + signupRequest.getEmail());
                throw new RuntimeException("Error: Email is already in use!");
            }

            // Validate hall exists
            Hall hall = hallRepository.findById(signupRequest.getHallId())
                    .orElseThrow(() -> {
                        System.out.println("Hall not found with ID: " + signupRequest.getHallId());
                        System.out.println("Available halls: " + hallRepository.findAll());
                        return new RuntimeException("Error: Hall not found with ID: " + signupRequest.getHallId());
                    });
            
            System.out.println("Found hall: " + hall.getHallName());

            // Create user
            User user = new User(
                    signupRequest.getEmail(),
                    passwordEncoder.encode(signupRequest.getPassword()),
                    User.Role.Student
            );
            
            System.out.println("Saving user...");
            user = userRepository.save(user);
            entityManager.flush(); // Force immediate database write
            System.out.println("User saved with ID: " + user.getUserId());

            // Create student
            Student student = new Student();
            student.setUser(user);
            student.setFullName(signupRequest.getFullName());
            student.setRollNumber(signupRequest.getRollNumber());
            student.setDepartment(signupRequest.getDepartment());
            student.setBatch(signupRequest.getBatch());
            student.setCurrentSemester(signupRequest.getCurrentSemester());
            student.setMobileNO(signupRequest.getMobileNumber());
            student.setAddress(signupRequest.getAddress());
            student.setHall(hall);
            
            System.out.println("Saving student...");
            student = studentRepository.save(student);
            entityManager.flush(); // Force immediate database write
            System.out.println("Student saved with ID: " + student.getStudentID());
            
            // Verify the data was actually saved
            long userCount = userRepository.count();
            long studentCount = studentRepository.count();
            System.out.println("Total users in database: " + userCount);
            System.out.println("Total students in database: " + studentCount);
            
            return student;
            
        } catch (Exception e) {
            System.err.println("Error during student registration: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}