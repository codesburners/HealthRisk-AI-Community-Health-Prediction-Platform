package com.community.health.risk.controller;

import com.community.health.risk.entity.*;
import com.community.health.risk.ml.ForecastResult;
import com.community.health.risk.repository.*;
import com.community.health.risk.service.RiskService;
import com.community.health.risk.service.WhoApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Community Health API", description = "Endpoints for risk scores, alerts, resource allocation, and ML predictions")
@CrossOrigin(origins = "*")
public class HealthController {

    private final RiskService riskService;
    private final RegionRepository regionRepository;
    private final AlertRepository alertRepository;
    private final MedicalResourceRepository medicalResourceRepository;
    private final RiskScoreRepository riskScoreRepository;
    private final WhoApiService whoApiService;
    private final com.community.health.risk.service.IngestionService ingestionService;

    @GetMapping("/regions")
    @Operation(summary = "Get all regions")
    public List<Region> getAllRegions() {
        return regionRepository.findAll();
    }

    @GetMapping("/risk-scores/{regionId}")
    @Operation(summary = "Get risk scores for a region")
    public List<RiskScore> getRiskScores(@PathVariable Long regionId) {
        Region region = regionRepository.findById(regionId).orElseThrow();
        return riskScoreRepository.findByRegionOrderByTimestampDesc(region);
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get all alerts")
    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    @GetMapping("/resources/{regionId}")
    @Operation(summary = "Get optimized resource allocation for a region")
    public MedicalResource getResources(@PathVariable Long regionId) {
        Region region = regionRepository.findById(regionId).orElseThrow();
        return medicalResourceRepository.findByRegion(region).orElse(null);
    }

    @GetMapping("/prediction/{regionId}")
    @Operation(summary = "Predict future risk using Exponential Smoothing")
    public Double getPrediction(@PathVariable Long regionId) {
        return riskService.predictFutureRisk(regionId);
    }

    @GetMapping("/prediction/forecast/{regionId}")
    @Operation(summary = "Get detailed ETS forecast with trend analysis and optimized parameters")
    public ForecastResult getDetailedForecast(@PathVariable Long regionId) {
        return riskService.getDetailedForecast(regionId);
    }

    @GetMapping("/prediction/ml/{regionId}")
    @Operation(summary = "Get detailed ML prediction with feature importance")
    public com.community.health.risk.ml.MLPrediction getDetailedMLPrediction(@PathVariable Long regionId) {
        return riskService.getDetailedMLPrediction(regionId);
    }

    @GetMapping("/data/reset")
    @Operation(summary = "Force clear and re-initialize regional data")
    public org.springframework.http.ResponseEntity<String> resetData() {
        try {
            ingestionService.scheduleIngestion();
            return org.springframework.http.ResponseEntity
                    .ok("Data reset successfully executed. All 17 districts re-initialized.");
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.status(500).body("Reset failed: " + e.getMessage());
        }
    }

    @GetMapping("/who/fetch")
    public String triggerWhoFetch() {
        whoApiService.fetchLatestHealthData();
        return "WHO data fetch triggered";
    }
}
