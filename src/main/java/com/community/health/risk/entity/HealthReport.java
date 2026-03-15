package com.community.health.risk.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "HEALTH_REPORTS", indexes = {
    @Index(name = "idx_health_region", columnList = "region_id"),
    @Index(name = "idx_health_timestamp", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealthReport {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "health_report_seq")
    @SequenceGenerator(name = "health_report_seq", sequenceName = "HEALTH_REPORT_SEQ", allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @Column(nullable = false)
    private String diseaseName;

    @Column(nullable = false)
    private Integer reportedCases;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private String severity;
}
