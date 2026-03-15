package com.community.health.risk.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "RISK_SCORES", indexes = {
    @Index(name = "idx_risk_region", columnList = "region_id"),
    @Index(name = "idx_risk_timestamp", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskScore {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "risk_score_seq")
    @SequenceGenerator(name = "risk_score_seq", sequenceName = "RISK_SCORE_SEQ", allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @Column(nullable = false)
    private Double score;

    @Column(nullable = false)
    private String riskLevel; // LOW, MEDIUM, HIGH

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(length = 2000)
    private String rationale;
}
