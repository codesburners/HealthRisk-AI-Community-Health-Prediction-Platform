package com.community.health.risk.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of ML model prediction.
 * Contains risk score, probabilities, and explainability information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLPrediction {
    /**
     * ML-based risk score (0-100)
     */
    private Double mlScore;

    /**
     * Probability distribution over risk categories
     * [P(LOW), P(MEDIUM), P(HIGH)]
     */
    private double[] probabilities;

    /**
     * Raw logits before softmax (Logistic Regression only)
     */
    private double[] logits;

    /**
     * Most likely risk category
     */
    private String predictedCategory;

    /**
     * Confidence in prediction (max probability)
     */
    private Double confidence;

    /**
     * Model type used: "RANDOM_FOREST" or "LOGISTIC_REGRESSION"
     */
    private String modelType;

    /**
     * Feature importance scores from Random Forest
     */
    private double[] featureImportance;

    /**
     * Feature names corresponding to importance scores
     */
    private String[] featureNames;
}
