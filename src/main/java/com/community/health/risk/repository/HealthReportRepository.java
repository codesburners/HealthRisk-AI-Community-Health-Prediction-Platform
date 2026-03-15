package com.community.health.risk.repository;

import com.community.health.risk.entity.HealthReport;
import com.community.health.risk.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface HealthReportRepository extends JpaRepository<HealthReport, Long> {
    List<HealthReport> findByRegionAndTimestampAfter(Region region, LocalDateTime timestamp);
}
