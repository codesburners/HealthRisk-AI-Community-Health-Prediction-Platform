package com.community.health.risk.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "MEDICAL_RESOURCES")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalResource {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "med_resource_seq")
    @SequenceGenerator(name = "med_resource_seq", sequenceName = "MED_RESOURCE_SEQ", allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    private Integer ambulances;

    @Column(name = "mobile_clinics")
    private Integer mobileClinics;

    @Column(name = "vaccination_units")
    private Integer vaccinationUnits;

    @Column(name = "diagnostic_camps")
    private Integer diagnosticCamps;

    @Column(length = 1000)
    private String strategy;

    private String status; // IDLE, DEPLOYED, RESERVED
}
