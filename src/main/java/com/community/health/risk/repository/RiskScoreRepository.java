package com.community.health.risk.repository;

import com.community.health.risk.entity.Region;
import com.community.health.risk.entity.RiskScore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RiskScoreRepository extends JpaRepository<RiskScore, Long> {
    List<RiskScore> findByRegionOrderByTimestampDesc(Region region);

    /**
     * Fetch the most recent 20 risk scores for time-series forecasting.
     */
    List<RiskScore> findTop20ByRegionOrderByTimestampDesc(Region region);
}
