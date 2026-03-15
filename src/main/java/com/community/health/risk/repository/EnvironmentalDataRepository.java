package com.community.health.risk.repository;

import com.community.health.risk.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// I'll group them for briefly but usually they are separate files.
// To follow the user's "modular" requirement, I'll put them in separate files but I'll write them one by one.
public interface EnvironmentalDataRepository extends JpaRepository<EnvironmentalData, Long> {
    List<EnvironmentalData> findByRegionAndTimestampAfter(Region region, LocalDateTime timestamp);
}
