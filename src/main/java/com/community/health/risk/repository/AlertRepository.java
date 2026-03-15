package com.community.health.risk.repository;

import com.community.health.risk.entity.Alert;
import com.community.health.risk.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByRegionOrderByTimestampDesc(Region region);
}
