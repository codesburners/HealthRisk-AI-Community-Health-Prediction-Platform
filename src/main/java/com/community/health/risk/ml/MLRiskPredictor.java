package com.community.health.risk.ml;

import com.community.health.risk.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Orchestrates ML-based risk prediction.
 * Supports both Random Forest and Logistic Regression models.
 * Combines feature extraction, normalization, and inference.
 * Provides fallback to rule-based system if ML is unavailable.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MLRiskPredictor {

    private final MLModelLoader modelLoader;
    private final FeatureExtractor featureExtractor;
    private final RandomForestInference rfInference;
    private final LogisticRegressionInference lrInference;

    @Value("${ml.enabled:true}")
    private boolean mlEnabled;

    @Value("${ml.weight:0.4}")
    private double mlWeight;

    @Value("${rule.weight:0.6}")
    private double ruleWeight;

    private static final String[] FEATURE_NAMES = {
            "total_cases", "case_rate", "avg_aqi", "avg_temperature",
            "avg_humidity", "avg_stress", "avg_body_temp", "population_density"
    };

    /**
     * Predicts risk using ML model and combines with rule-based score.
     * Automatically routes to Random Forest or Logistic Regression inference.
     */
    public double predictWithML(List<HealthReport> healthReports,
            List<EnvironmentalData> envData,
            List<WearableSummary> wearableData,
            Region region,
            double ruleBasedScore) {

        if (!mlEnabled || !modelLoader.isModelAvailable()) {
            log.debug("ML prediction disabled or unavailable, using rule-based score only");
            return ruleBasedScore;
        }

        try {
            // Extract and normalize features
            double[] features = featureExtractor.extractFeatures(healthReports, envData, wearableData, region);
            MLModelParams modelParams = modelLoader.getModelParams();
            double[] normalizedFeatures = featureExtractor.normalize(features, modelParams.getNormalization());

            // Route to appropriate inference engine
            double[] probabilities;
            String modelType = modelLoader.getModelType();

            if ("RANDOM_FOREST".equals(modelType)) {
                probabilities = rfInference.predict(normalizedFeatures, modelParams.getTrees());
            } else {
                double[] logits = lrInference.calculateLogits(normalizedFeatures, modelParams);
                probabilities = lrInference.softmax(logits);
            }

            // Calculate ML score from probabilities
            double mlScore;
            if ("RANDOM_FOREST".equals(modelType)) {
                mlScore = rfInference.calculateMLScore(probabilities, modelParams.getClasses());
            } else {
                mlScore = lrInference.calculateMLScore(probabilities, modelParams.getClasses());
            }

            // Find predicted category
            String[] classes = modelParams.getClasses();
            int maxProbIdx = 0;
            double maxProb = probabilities[0];
            for (int i = 1; i < probabilities.length; i++) {
                if (probabilities[i] > maxProb) {
                    maxProb = probabilities[i];
                    maxProbIdx = i;
                }
            }
            String predictedCategory = classes[maxProbIdx];

            // Combine ML score with rule-based score (weighted fusion)
            double finalScore = (ruleBasedScore * ruleWeight) + (mlScore * mlWeight);

            log.debug("ML Prediction [{}] - Rule: {}, ML: {}, Final: {}, Category: {}, Confidence: {}",
                    modelType,
                    String.format("%.2f", ruleBasedScore),
                    String.format("%.2f", mlScore),
                    String.format("%.2f", finalScore),
                    predictedCategory,
                    String.format("%.2f", maxProb));

            return finalScore;

        } catch (Exception e) {
            log.error("ML prediction failed, falling back to rule-based score", e);
            return ruleBasedScore;
        }
    }

    /**
     * Gets detailed ML prediction result with explainability information.
     * Includes feature importance for Random Forest models.
     */
    public MLPrediction getDetailedPrediction(List<HealthReport> healthReports,
            List<EnvironmentalData> envData,
            List<WearableSummary> wearableData,
            Region region) {

        if (!mlEnabled || !modelLoader.isModelAvailable()) {
            return null;
        }

        try {
            double[] features = featureExtractor.extractFeatures(healthReports, envData, wearableData, region);
            MLModelParams modelParams = modelLoader.getModelParams();
            double[] normalizedFeatures = featureExtractor.normalize(features, modelParams.getNormalization());

            String modelType = modelLoader.getModelType();
            double[] probabilities;
            double[] logits = null;

            if ("RANDOM_FOREST".equals(modelType)) {
                probabilities = rfInference.predict(normalizedFeatures, modelParams.getTrees());
            } else {
                logits = lrInference.calculateLogits(normalizedFeatures, modelParams);
                probabilities = lrInference.softmax(logits);
            }

            double mlScore;
            if ("RANDOM_FOREST".equals(modelType)) {
                mlScore = rfInference.calculateMLScore(probabilities, modelParams.getClasses());
            } else {
                mlScore = lrInference.calculateMLScore(probabilities, modelParams.getClasses());
            }

            String[] classes = modelParams.getClasses();
            int maxProbIdx = 0;
            double maxProb = probabilities[0];
            for (int i = 1; i < probabilities.length; i++) {
                if (probabilities[i] > maxProb) {
                    maxProb = probabilities[i];
                    maxProbIdx = i;
                }
            }

            return MLPrediction.builder()
                    .mlScore(mlScore)
                    .probabilities(probabilities)
                    .logits(logits)
                    .predictedCategory(classes[maxProbIdx])
                    .confidence(maxProb)
                    .modelType(modelType)
                    .featureImportance(modelParams.getFeatureImportance())
                    .featureNames(FEATURE_NAMES)
                    .build();

        } catch (Exception e) {
            log.error("Failed to generate detailed ML prediction", e);
            return null;
        }
    }
}
