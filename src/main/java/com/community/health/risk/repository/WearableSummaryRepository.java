package com.community.health.risk.repository;

import com.community.health.risk.entity.Region;
import com.community.health.risk.entity.WearableSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface WearableSummaryRepository extends JpaRepository<WearableSummary, Long> {
    List<WearableSummary> findByRegionAndTimestampAfter(Region region, LocalDateTime timestamp);
}
