package com.cuetecash.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "hall")
public class Hall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hall_id")
    private Long hallID;

    @Column(name = "hall_name", nullable = false)
    private String hallName;

    private Integer capacity;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    private Admin admin;
}