package com.community.health.risk.engine;

import com.community.health.risk.entity.*;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class RiskAnalysisEngine {

    public Double calculateRiskScore(List<HealthReport> healthReports,
            List<EnvironmentalData> envData,
            List<WearableSummary> wearableData,
            Region region) {

        double healthScore = calculateHealthScore(healthReports, region);
        double envScore = calculateEnvScore(envData);
        double wearableScore = calculateWearableScore(wearableData);

        // Weighted Aggregation
        // Health (50%), Environmental (30%), Wearable (20%)
        return (healthScore * 0.5) + (envScore * 0.3) + (wearableScore * 0.2);
    }

    private double calculateHealthScore(List<HealthReport> reports, Region region) {
        if (reports.isEmpty())
            return 0.0;
        int totalCases = reports.stream().mapToInt(HealthReport::getReportedCases).sum();

        // Normalize cases per population
        // Threshold: 50 cases per 100,000 people is 100% risk contribution
        Long pop = region.getPopulationCount();
        if (pop == null || pop == 0) {
            // Fallback to density if population count missing
            double density = region.getPopulationDensity() != null ? region.getPopulationDensity() : 100.0;
            return Math.min(100.0, (totalCases / density) * 50.0);
        }

        double casesPer100k = (totalCases * 100000.0) / pop;
        return Math.min(100.0, (casesPer100k / 50.0) * 100.0);
    }

    private double calculateEnvScore(List<EnvironmentalData> data) {
        if (data.isEmpty())
            return 0.0;
        double avgAqi = data.stream().mapToDouble(EnvironmentalData::getAirQualityIndex).average().orElse(0.0);
        // AQI > 150 is high risk
        return Math.min(100.0, (avgAqi / 150.0) * 100.0);
    }

    private double calculateWearableScore(List<WearableSummary> data) {
        if (data.isEmpty())
            return 0.0;
        double avgStress = data.stream().mapToDouble(WearableSummary::getAvgStressLevel).average().orElse(0.0);
        double avgTemp = data.stream().mapToDouble(WearableSummary::getAvgBodyTemperature).average().orElse(37.0);

        // Stress level 1-10, Body temp > 38 is a fever
        double feverFactor = avgTemp > 38.0 ? 50.0 : 0.0;
        double stressFactor = (avgStress / 10.0) * 50.0;

        return feverFactor + stressFactor;
    }

    public String determineRiskLevel(Double score) {
        if (score < 30)
            return "LOW";
        if (score < 70)
            return "MEDIUM";
        return "HIGH";
    }
}
