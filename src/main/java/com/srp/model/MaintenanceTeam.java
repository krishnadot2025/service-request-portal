package com.srp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "maintenance_teams")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category; // Electrical, IT, Plumbing, Civil, HVAC, General
}
