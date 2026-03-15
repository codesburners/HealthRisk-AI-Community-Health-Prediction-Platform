package com.community.health.risk.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

/**
 * Model parameters supporting both Random Forest and Logistic Regression.
 * Loaded from JSON file at application startup.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLModelParams {
    private String modelType; // "RANDOM_FOREST" or "LOGISTIC_REGRESSION"
    private String modelVersion;
    private String trainedDate;
    private Double accuracy;
    private Integer featureCount;
    private Integer classCount;
    private String[] classes;
    private String[] featureNames;
    private NormalizationParams normalization;

    // Random Forest fields
    private Integer treeCount;
    private List<DecisionTreeNode> trees;
    private double[] featureImportance;
    private double[] mutualInformation;
    private Map<String, Object> bestHyperparameters;

    // Logistic Regression fields (backward compatibility)
    private Map<String, double[]> coefficients;
    private Map<String, Double> intercepts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NormalizationParams {
        private double[] min;
        private double[] max;
    }

    /**
     * Decision tree node structure.
     * Internal nodes: feature index + threshold + left/right children.
     * Leaf nodes: class probability distribution.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DecisionTreeNode {
        private Boolean leaf;
        private Integer feature; // Feature index for split (internal nodes)
        private Double threshold; // Split threshold (internal nodes)
        private DecisionTreeNode left; // Left child (feature <= threshold)
        private DecisionTreeNode right; // Right child (feature > threshold)
        private double[] value; // Class probabilities (leaf nodes)
    }
}
