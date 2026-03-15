package com.community.health.risk.ml;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.InputStream;

/**
 * Loads ML model parameters from JSON file at application startup.
 * Supports both Random Forest and Logistic Regression model types.
 * Provides fallback behavior if model file is missing or invalid.
 */
@Component
@Slf4j
public class MLModelLoader {

    private static final String MODEL_FILE = "ml-model-params.json";
    private MLModelParams modelParams;
    private boolean modelAvailable = false;

    @PostConstruct
    public void loadModel() {
        try {
            ClassPathResource resource = new ClassPathResource(MODEL_FILE);
            if (!resource.exists()) {
                log.warn("ML model file {} not found. ML predictions will be disabled.", MODEL_FILE);
                return;
            }

            ObjectMapper mapper = new ObjectMapper();
            try (InputStream is = resource.getInputStream()) {
                modelParams = mapper.readValue(is, MLModelParams.class);
                validateModelParams(modelParams);
                modelAvailable = true;

                String modelType = getModelType();
                log.info("ML model loaded successfully. Type: {}, Version: {}, Accuracy: {}%",
                        modelType,
                        modelParams.getModelVersion(),
                        String.format("%.2f", modelParams.getAccuracy() * 100));

                if ("RANDOM_FOREST".equals(modelType)) {
                    log.info("Random Forest: {} trees, Feature importance available",
                            modelParams.getTreeCount());
                    if (modelParams.getBestHyperparameters() != null) {
                        log.info("Optimized hyperparameters: {}", modelParams.getBestHyperparameters());
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to load ML model from {}. ML predictions will be disabled.", MODEL_FILE, e);
            modelAvailable = false;
        }
    }

    private void validateModelParams(MLModelParams params) {
        if (params == null) {
            throw new IllegalArgumentException("Model parameters cannot be null");
        }
        if (params.getFeatureCount() == null || params.getFeatureCount() != 8) {
            throw new IllegalArgumentException("Expected 8 features, got: " + params.getFeatureCount());
        }
        if (params.getClassCount() == null || params.getClassCount() != 3) {
            throw new IllegalArgumentException("Expected 3 classes, got: " + params.getClassCount());
        }
        if (params.getNormalization() == null) {
            throw new IllegalArgumentException("Normalization parameters are required");
        }

        // Validate based on model type
        String modelType = getModelType();
        if ("RANDOM_FOREST".equals(modelType)) {
            if (params.getTrees() == null || params.getTrees().isEmpty()) {
                throw new IllegalArgumentException("Random Forest model requires decision trees");
            }
            log.debug("Validated Random Forest model with {} trees", params.getTrees().size());
        } else {
            // Logistic Regression validation (backward compat)
            if (params.getCoefficients() == null || params.getCoefficients().size() != 3) {
                throw new IllegalArgumentException("Logistic Regression model requires 3 class coefficient arrays");
            }
        }
    }

    /**
     * Detects model type from loaded parameters.
     */
    public String getModelType() {
        if (modelParams == null)
            return "UNKNOWN";
        if (modelParams.getModelType() != null)
            return modelParams.getModelType();
        // Auto-detect: if trees are present, it's RF; otherwise LR
        if (modelParams.getTrees() != null && !modelParams.getTrees().isEmpty()) {
            return "RANDOM_FOREST";
        }
        return "LOGISTIC_REGRESSION";
    }

    public MLModelParams getModelParams() {
        return modelParams;
    }

    public boolean isModelAvailable() {
        return modelAvailable;
    }
}
