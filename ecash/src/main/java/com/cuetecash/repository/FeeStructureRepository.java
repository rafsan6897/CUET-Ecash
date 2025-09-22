package com.cuetecash.repository;

import com.cuetecash.model.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    // Finds the most recently defined semester fee for a student's criteria
    Optional<FeeStructure> findFirstByFeeTypeAndBatchAndDepartmentOrderByDeadlineDesc(
            FeeStructure.FeeType feeType, Integer batch, String department);

    // Finds the most recently defined hall fee for a student's criteria
    Optional<FeeStructure> findFirstByFeeTypeAndBatchAndHallHallIDOrderByDeadlineDesc(
            FeeStructure.FeeType feeType, Integer batch, Long hallID);
}