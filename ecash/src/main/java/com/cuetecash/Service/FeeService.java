package com.cuetecash.Service;

import com.cuetecash.dto.DuesDto;
import com.cuetecash.dto.FeeStructureRequestDto;
import com.cuetecash.model.FeeStructure;
import com.cuetecash.model.Hall;
import com.cuetecash.model.Payment;
import com.cuetecash.model.Student;
import com.cuetecash.repository.FeeStructureRepository;
import com.cuetecash.repository.HallRepository;
import com.cuetecash.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class FeeService {
    @Autowired
    private FeeStructureRepository feeStructureRepository;

    @Autowired
    private HallRepository hallRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;

    public FeeStructure createFee(FeeStructure.FeeType type, FeeStructureRequestDto dto) {
        FeeStructure fee = new FeeStructure();
        fee.setFeeType(type);
        fee.setBatch(dto.getBatch());
        fee.setSemester(dto.getSemester()); // Set semester from DTO
        fee.setAmount(dto.getAmount());
        fee.setLateFine(dto.getLateFine() != null ? dto.getLateFine() : BigDecimal.ZERO);
        fee.setDeadline(LocalDate.parse(dto.getDeadline(), DateTimeFormatter.ISO_LOCAL_DATE));

        if (type == FeeStructure.FeeType.SEMESTER) {
            if (dto.getDepartment() == null) throw new IllegalArgumentException("Department is required for semester fee.");
            fee.setDepartment(dto.getDepartment());
        } else { // HALL
            if (dto.getHallId() == null) throw new IllegalArgumentException("Hall ID is required for hall fee.");
            Hall hall = hallRepository.findById(dto.getHallId())
                .orElseThrow(() -> new RuntimeException("Hall not found"));
            fee.setHall(hall);
        }

        return feeStructureRepository.save(fee);
    }

    public DuesDto calculateDuesForStudent(Student student) {
        LocalDate today = LocalDate.now();

        // Calculate Semester Dues
        FeeStructure semesterFeeStructure = feeStructureRepository
            .findFirstByFeeTypeAndBatchAndDepartmentOrderByDeadlineDesc(
                FeeStructure.FeeType.SEMESTER, student.getBatch(), student.getDepartment())
            .orElse(null);

        BigDecimal semesterFee = BigDecimal.ZERO;
        BigDecimal semesterLateFine = BigDecimal.ZERO;
        if (semesterFeeStructure != null) {
            semesterFee = semesterFeeStructure.getAmount();
            if (today.isAfter(semesterFeeStructure.getDeadline())) {
                semesterLateFine = semesterFeeStructure.getLateFine();
            }
        }

        // Calculate Hall Dues
        FeeStructure hallFeeStructure = feeStructureRepository
            .findFirstByFeeTypeAndBatchAndHallHallIDOrderByDeadlineDesc(
                FeeStructure.FeeType.HALL, student.getBatch(), student.getHall().getHallID())
            .orElse(null);

        BigDecimal hallFee = BigDecimal.ZERO;
        BigDecimal hallLateFine = BigDecimal.ZERO;
        if (hallFeeStructure != null) {
            hallFee = hallFeeStructure.getAmount();
            if (today.isAfter(hallFeeStructure.getDeadline())) {
                hallLateFine = hallFeeStructure.getLateFine();
            }
        }

        // Calculate total expected amounts
        BigDecimal totalSemesterDue = semesterFee.add(semesterLateFine);
        BigDecimal totalHallDue = hallFee.add(hallLateFine);

        // Get verified payments for this student
        List<Payment> verifiedPayments = paymentRepository.findByStudentAndStatus(
            student, Payment.PaymentStatus.VERIFIED);

        // Calculate paid amounts by payment type
        BigDecimal paidSemesterAmount = BigDecimal.ZERO;
        BigDecimal paidHallAmount = BigDecimal.ZERO;
        BigDecimal paidBothAmount = BigDecimal.ZERO;

        for (Payment payment : verifiedPayments) {
            switch (payment.getPaymentType()) {
                case SEMESTER:
                    paidSemesterAmount = paidSemesterAmount.add(payment.getAmount());
                    break;
                case HALL:
                    paidHallAmount = paidHallAmount.add(payment.getAmount());
                    break;
                case BOTH:
                    paidBothAmount = paidBothAmount.add(payment.getAmount());
                    break;
            }
        }

        // Handle BOTH payment type - distribute proportionally
        if (paidBothAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal totalDue = totalSemesterDue.add(totalHallDue);
            if (totalDue.compareTo(BigDecimal.ZERO) > 0) {
                // Calculate proportional distribution
                BigDecimal semesterProportion = totalSemesterDue.divide(totalDue, 4, BigDecimal.ROUND_HALF_UP);
                BigDecimal hallProportion = totalHallDue.divide(totalDue, 4, BigDecimal.ROUND_HALF_UP);
                
                BigDecimal bothToSemester = paidBothAmount.multiply(semesterProportion);
                BigDecimal bothToHall = paidBothAmount.multiply(hallProportion);
                
                paidSemesterAmount = paidSemesterAmount.add(bothToSemester);
                paidHallAmount = paidHallAmount.add(bothToHall);
            }
        }

        // Calculate remaining dues
        BigDecimal remainingSemesterDue = totalSemesterDue.subtract(paidSemesterAmount);
        BigDecimal remainingHallDue = totalHallDue.subtract(paidHallAmount);

        // Ensure no negative values
        remainingSemesterDue = remainingSemesterDue.max(BigDecimal.ZERO);
        remainingHallDue = remainingHallDue.max(BigDecimal.ZERO);

        // Split remaining semester due back into fee and fine
        BigDecimal remainingSemesterFee = BigDecimal.ZERO;
        BigDecimal remainingSemesterLateFine = BigDecimal.ZERO;
        if (remainingSemesterDue.compareTo(BigDecimal.ZERO) > 0) {
            if (remainingSemesterDue.compareTo(semesterFee) <= 0) {
                remainingSemesterFee = remainingSemesterDue;
            } else {
                remainingSemesterFee = semesterFee;
                remainingSemesterLateFine = remainingSemesterDue.subtract(semesterFee);
            }
        }

        // Split remaining hall due back into fee and fine
        BigDecimal remainingHallFee = BigDecimal.ZERO;
        BigDecimal remainingHallLateFine = BigDecimal.ZERO;
        if (remainingHallDue.compareTo(BigDecimal.ZERO) > 0) {
            if (remainingHallDue.compareTo(hallFee) <= 0) {
                remainingHallFee = remainingHallDue;
            } else {
                remainingHallFee = hallFee;
                remainingHallLateFine = remainingHallDue.subtract(hallFee);
            }
        }

        BigDecimal totalPayable = remainingSemesterDue.add(remainingHallDue);

        // Calculate payment status information
        BigDecimal totalPaidAmount = paidSemesterAmount.add(paidHallAmount);
        boolean semesterFeePaid = remainingSemesterDue.compareTo(BigDecimal.ZERO) == 0;
        boolean hallFeePaid = remainingHallDue.compareTo(BigDecimal.ZERO) == 0;
        boolean allFeesPaid = totalPayable.compareTo(BigDecimal.ZERO) == 0;
        
        String paymentStatus;
        if (allFeesPaid) {
            paymentStatus = "Paid";
        } else if (totalPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            paymentStatus = "Partially Paid";
        } else {
            paymentStatus = "Unpaid";
        }

        System.out.println("Dues calculation for student " + student.getFullName() + ":");
        System.out.println("Original semester due: " + totalSemesterDue + ", Paid: " + paidSemesterAmount + ", Remaining: " + remainingSemesterDue);
        System.out.println("Original hall due: " + totalHallDue + ", Paid: " + paidHallAmount + ", Remaining: " + remainingHallDue);
        System.out.println("Total payable: " + totalPayable + ", Payment status: " + paymentStatus);

        return DuesDto.builder()
                .semesterFee(remainingSemesterFee)
                .semesterLateFine(remainingSemesterLateFine)
                .hallFee(remainingHallFee)
                .hallLateFine(remainingHallLateFine)
                .totalPayable(totalPayable)
                .semesterFeePaid(semesterFeePaid)
                .hallFeePaid(hallFeePaid)
                .allFeesPaid(allFeesPaid)
                .totalPaidAmount(totalPaidAmount)
                .paymentStatus(paymentStatus)
                .build();
    }
}