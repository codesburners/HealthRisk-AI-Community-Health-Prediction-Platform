package com.community.health.risk.repository;

import com.community.health.risk.entity.WhoData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WhoDataRepository extends JpaRepository<WhoData, Long> {
    Optional<WhoData> findByIndicatorCodeAndSpatialDimAndTimeDim(String indicatorCode, String spatialDim,
            Integer timeDim);
}
