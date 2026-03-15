package com.community.health.risk.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "WEARABLE_SUMMARY", indexes = {
    @Index(name = "idx_wearable_region", columnList = "region_id"),
    @Index(name = "idx_wearable_timestamp", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WearableSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "wearable_seq")
    @SequenceGenerator(name = "wearable_seq", sequenceName = "WEARABLE_SEQ", allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @Column(name = "avg_heart_rate")
    private Double avgHeartRate;

    @Column(name = "avg_body_temp")
    private Double avgBodyTemperature;

    @Column(name = "avg_sleep_hours")
    private Double avgSleepHours;

    @Column(name = "stress_level")
    private Double avgStressLevel;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
