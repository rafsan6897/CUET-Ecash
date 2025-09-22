package com.cuetecash.repository;

import com.cuetecash.model.Admin;
import com.cuetecash.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByUser(User user);
}