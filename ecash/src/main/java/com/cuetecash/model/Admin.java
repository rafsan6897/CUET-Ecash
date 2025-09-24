package com.cuetecash.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "admin")
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admin_id")
    private Long adminID;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String designation;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}