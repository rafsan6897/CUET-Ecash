package com.cuetecash.repository;

import com.cuetecash.model.Student;
import com.cuetecash.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
    
    @Query("SELECT s FROM Student s WHERE s.user.email = :email")
    Optional<Student> findByUserEmail(@Param("email") String email);
    
    // Search by roll number or name (case insensitive) - Custom query for better reliability
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Student> findByRollNumberContainingOrFullNameContainingIgnoreCase(@Param("query") String query);
    
    // Alternative method using the original Spring Data JPA method naming
    List<Student> findByRollNumberContainingIgnoreCaseOrFullNameContainingIgnoreCase(String rollNumber, String fullName);
    
    // Search by roll number range
    @Query("SELECT s FROM Student s WHERE s.rollNumber >= :startRoll AND s.rollNumber <= :endRoll ORDER BY s.rollNumber")
    List<Student> findByRollNumberBetween(@Param("startRoll") String startRoll, @Param("endRoll") String endRoll);
    
    // Find by roll number exactly
    Optional<Student> findByRollNumber(String rollNumber);
    
    // Find by batch - corrected to use Integer instead of String
    List<Student> findByBatch(Integer batch);
    
    // Find by department
    List<Student> findByDepartment(String department);

    // Get distinct batches for filter dropdown
    @Query("SELECT DISTINCT s.batch FROM Student s ORDER BY s.batch")
    List<Integer> findDistinctBatches();
}
