package com.community.health.risk.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "ENVIRONMENTAL_DATA", indexes = {
    @Index(name = "idx_env_region", columnList = "region_id"),
    @Index(name = "idx_env_timestamp", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnvironmentalData {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "env_data_seq")
    @SequenceGenerator(name = "env_data_seq", sequenceName = "ENV_DATA_SEQ", allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    private Double temperature;
    private Double humidity;
    
    @Column(name = "aqi")
    private Double airQualityIndex;

    @Column(name = "pollution_level")
    private String pollutionLevel;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
