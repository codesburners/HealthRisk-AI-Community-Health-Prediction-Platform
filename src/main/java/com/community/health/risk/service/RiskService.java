package com.community.health.risk.service;

import com.community.health.risk.engine.MedicalOptimizationEngine;
import com.community.health.risk.engine.RiskAnalysisEngine;
import com.community.health.risk.entity.*;
import com.community.health.risk.ml.ForecastResult;
import com.community.health.risk.ml.MLPrediction;
import com.community.health.risk.ml.MLRiskPredictor;
import com.community.health.risk.ml.TimeSeriesForecaster;
import com.community.health.risk.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RiskService {

    private final RegionRepository regionRepository;
    private final HealthReportRepository healthReportRepository;
    private final EnvironmentalDataRepository environmentalDataRepository;
    private final WearableSummaryRepository wearableSummaryRepository;
    private final RiskScoreRepository riskScoreRepository;
    private final MedicalResourceRepository medicalResourceRepository;
    private final AlertRepository alertRepository;

    private final RiskAnalysisEngine riskEngine;
    private final MedicalOptimizationEngine optimizationEngine;
    private final MLRiskPredictor mlRiskPredictor;
    private final TimeSeriesForecaster timeSeriesForecaster;

    @Scheduled(fixedRate = 120000) // Every 2 minutes
    @Transactional
    public void processRiskAnalysis() {
        log.info("Starting risk analysis process...");
        List<Region> regions = regionRepository.findAll();
        LocalDateTime lookback = LocalDateTime.now().minusHours(24);

        for (Region region : regions) {
            List<HealthReport> health = healthReportRepository.findByRegionAndTimestampAfter(region, lookback);
            List<EnvironmentalData> env = environmentalDataRepository.findByRegionAndTimestampAfter(region, lookback);
            List<WearableSummary> wearables = wearableSummaryRepository.findByRegionAndTimestampAfter(region, lookback);

            // Calculate rule-based score
            Double ruleBasedScore = riskEngine.calculateRiskScore(health, env, wearables, region);

            // Augment with ML prediction if available
            Double score = mlRiskPredictor.predictWithML(health, env, wearables, region, ruleBasedScore);
            String level = riskEngine.determineRiskLevel(score);

            RiskScore riskScore = RiskScore.builder()
                    .region(region)
                    .score(score)
                    .riskLevel(level)
                    .timestamp(LocalDateTime.now())
                    .rationale(String.format(
                            "Calculated based on %d health reports and current environmental/wearable trends. " +
                                    "Score combines rule-based (%.2f) with ML-enhanced prediction.",
                            health.size(), ruleBasedScore))
                    .build();
            riskScoreRepository.save(riskScore);

            // Optimize resources using constrained optimization
            MedicalResource optimized = optimizationEngine.optimizeAllocation(riskScore, region.getPopulationDensity());
            // Update or Save
            medicalResourceRepository.findByRegion(region).ifPresentOrElse(
                    existing -> {
                        existing.setAmbulances(optimized.getAmbulances());
                        existing.setMobileClinics(optimized.getMobileClinics());
                        existing.setVaccinationUnits(optimized.getVaccinationUnits());
                        existing.setDiagnosticCamps(optimized.getDiagnosticCamps());
                        existing.setStatus(optimized.getStatus());
                        medicalResourceRepository.save(existing);
                    },
                    () -> medicalResourceRepository.save(optimized));

            // Generate Alerts if high
            if ("HIGH".equals(level) || "MEDIUM".equals(level)) {
                generateAlert(region, level, score);
            }
        }
    }

    private void generateAlert(Region region, String level, Double score) {
        Alert alert = Alert.builder()
                .region(region)
                .severity("HIGH".equals(level) ? "CRITICAL" : "WARNING")
                .message(String.format("High health risk detected in %s. Risk Score: %.2f", region.getName(), score))
                .timestamp(LocalDateTime.now())
                .acknowledged(false)
                .build();
        alertRepository.save(alert);
    }

    public List<RiskScore> getLatestRiskScores(Long regionId) {
        Region region = regionRepository.findById(regionId).orElseThrow();
        return riskScoreRepository.findByRegionOrderByTimestampDesc(region);
    }

    /**
     * Predict future risk using Holt's Double Exponential Smoothing.
     * Replaces the naive 2-point linear extrapolation with MSE-optimized ETS.
     */
    public Double predictFutureRisk(Long regionId) {
        Region region = regionRepository.findById(regionId).orElseThrow();
        List<RiskScore> history = riskScoreRepository.findTop20ByRegionOrderByTimestampDesc(region);

        if (history.isEmpty()) {
            return 0.0;
        }

        // Convert to chronological order (oldest first) for time-series analysis
        List<Double> scores = new ArrayList<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            scores.add(history.get(i).getScore());
        }

        ForecastResult forecast = timeSeriesForecaster.forecast(scores, 1);
        log.debug("ETS Forecast for region {}: score={}, trend={}, α={}, β={}, MSE={}",
                region.getName(),
                String.format("%.2f", forecast.getForecastScore()),
                forecast.getTrendDirection(),
                forecast.getOptimizedAlpha(),
                forecast.getOptimizedBeta(),
                String.format("%.4f", forecast.getMse()));

        return forecast.getForecastScore();
    }

    /**
     * Get detailed forecast including trend analysis, confidence intervals,
     * and the optimized ETS parameters (alpha, beta).
     */
    public ForecastResult getDetailedForecast(Long regionId) {
        Region region = regionRepository.findById(regionId).orElseThrow();
        List<RiskScore> history = riskScoreRepository.findTop20ByRegionOrderByTimestampDesc(region);

        // Convert to chronological order
        List<Double> scores = new ArrayList<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            scores.add(history.get(i).getScore());
        }

        return timeSeriesForecaster.forecast(scores, 1);
    }

    public MLPrediction getDetailedMLPrediction(Long regionId) {
        Region region = regionRepository.findById(regionId).orElseThrow();
        LocalDateTime lookback = LocalDateTime.now().minusHours(24);

        List<HealthReport> health = healthReportRepository.findByRegionAndTimestampAfter(region, lookback);
        List<EnvironmentalData> env = environmentalDataRepository.findByRegionAndTimestampAfter(region, lookback);
        List<WearableSummary> wearables = wearableSummaryRepository.findByRegionAndTimestampAfter(region, lookback);

        return mlRiskPredictor.getDetailedPrediction(health, env, wearables, region);
    }
}
