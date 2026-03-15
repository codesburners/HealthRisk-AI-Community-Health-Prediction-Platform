package com.community.health.risk.ml;

import com.community.health.risk.entity.*;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Extracts 8 normalized features from aggregated health data.
 * Features are extracted from existing data sources without introducing
 * new ingestion pipelines.
 */
@Component
public class FeatureExtractor {

    /**
     * Extracts 8 features from aggregated data:
     * 1. Total health cases
     * 2. Case rate per population
     * 3. Average AQI
     * 4. Average temperature
     * 5. Average humidity
     * 6. Average stress level
     * 7. Average body temperature
     * 8. Population density (normalized)
     */
    public double[] extractFeatures(List<HealthReport> healthReports,
            List<EnvironmentalData> envData,
            List<WearableSummary> wearableData,
            Region region) {
        double[] features = new double[8];

        // F1: Total health cases
        int totalCases = healthReports.stream()
                .mapToInt(HealthReport::getReportedCases)
                .sum();
        features[0] = totalCases;

        // F2: Case rate per population (cases per 100,000 people)
        double populationDensity = region.getPopulationDensity() != null ? region.getPopulationDensity() : 100.0;
        Long popCount = region.getPopulationCount();
        if (popCount != null && popCount > 0) {
            features[1] = (totalCases * 100000.0) / popCount;
        } else {
            features[1] = populationDensity > 0 ? (totalCases / populationDensity) : 0.0;
        }

        // F3: Average AQI
        features[2] = envData.stream()
                .filter(e -> e.getAirQualityIndex() != null)
                .mapToDouble(EnvironmentalData::getAirQualityIndex)
                .average()
                .orElse(0.0);

        // F4: Average temperature
        features[3] = envData.stream()
                .filter(e -> e.getTemperature() != null)
                .mapToDouble(EnvironmentalData::getTemperature)
                .average()
                .orElse(25.0); // Default: room temperature

        // F5: Average humidity
        features[4] = envData.stream()
                .filter(e -> e.getHumidity() != null)
                .mapToDouble(EnvironmentalData::getHumidity)
                .average()
                .orElse(50.0); // Default: moderate humidity

        // F6: Average stress level
        features[5] = wearableData.stream()
                .filter(w -> w.getAvgStressLevel() != null)
                .mapToDouble(WearableSummary::getAvgStressLevel)
                .average()
                .orElse(0.0);

        // F7: Average body temperature
        features[6] = wearableData.stream()
                .filter(w -> w.getAvgBodyTemperature() != null)
                .mapToDouble(WearableSummary::getAvgBodyTemperature)
                .average()
                .orElse(37.0); // Default: normal body temperature

        // F8: Population density (raw value, will be normalized later)
        features[7] = populationDensity;

        return features;
    }

    /**
     * Normalizes features using min-max scaling.
     * Handles missing values and division by zero.
     */
    public double[] normalize(double[] features, MLModelParams.NormalizationParams normParams) {
        if (normParams == null || normParams.getMin() == null || normParams.getMax() == null) {
            return features; // Return raw features if normalization params missing
        }

        double[] normalized = new double[features.length];
        double[] min = normParams.getMin();
        double[] max = normParams.getMax();

        for (int i = 0; i < features.length; i++) {
            // Handle NaN or infinite values
            if (Double.isNaN(features[i]) || Double.isInfinite(features[i])) {
                normalized[i] = 0.5; // Default to middle of range
                continue;
            }

            // Min-max normalization: (x - min) / (max - min)
            double range = max[i] - min[i];
            if (range > 0.0001) { // Avoid division by zero
                normalized[i] = (features[i] - min[i]) / range;
                // Clamp to [0, 1]
                normalized[i] = Math.max(0.0, Math.min(1.0, normalized[i]));
            } else {
                normalized[i] = 0.5; // Default if range is too small
            }
        }

        return normalized;
    }
}
