package com.community.health.risk.repository;

import com.community.health.risk.entity.MedicalResource;
import com.community.health.risk.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MedicalResourceRepository extends JpaRepository<MedicalResource, Long> {
    Optional<MedicalResource> findByRegion(Region region);
}
