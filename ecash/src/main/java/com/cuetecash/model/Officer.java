package com.cuetecash.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "officer")
public class Officer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "officer_id")
    private Long officerID;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String designation;

    private String department;

    @ManyToOne
    @JoinColumn(name = "added_by_admin_id")
    private Admin addedByAdmin;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}