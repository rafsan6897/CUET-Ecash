package com.cuetecash.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentID;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "roll_number", unique = true)
    private String rollNumber;

    @Column(length = 50)
    private String department;

    @Column(nullable = false)
    private Integer batch;

    @Column(length = 255)
    private String address;

    @Column(name = "current_semester", nullable = false)
    private Integer currentSemester;

    @Column(name = "mobile_no", length = 20)
    private String mobileNO;

    @ManyToOne
    @JoinColumn(name = "hall_id")
    private Hall hall;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}