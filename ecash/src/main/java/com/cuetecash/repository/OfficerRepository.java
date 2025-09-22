package com.cuetecash.repository;

import com.cuetecash.model.Officer;
import com.cuetecash.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OfficerRepository extends JpaRepository<Officer, Long> {
    Optional<Officer> findByUser(User user);
}
