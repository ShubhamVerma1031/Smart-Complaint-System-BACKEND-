package com.smartcomplaint.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    /** ID of the Officer user assigned to handle this department's complaints */
    @Column(name = "assigned_officer_id")
    private Long assignedOfficerId;

    /** Denormalised name for quick display — updated when officer is assigned */
    @Column(name = "assigned_officer_name")
    private String assignedOfficerName;
}
