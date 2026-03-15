package com.community.health.risk.ml;

import org.springframework.stereotype.Component;
import java.util.Map;

/**
 * Performs logistic regression inference using softmax activation.
 * Implements multinomial classification for 3 risk categories.
 */
@Component
public class LogisticRegressionInference {
    
    /**
     * Calculates logits (linear combination) for each class.
     * logit[class] = intercept[class] + sum(coefficient[class][i] * feature[i])
     */
    public double[] calculateLogits(double[] normalizedFeatures, MLModelParams modelParams) {
        Map<String, double[]> coefficients = modelParams.getCoefficients();
        Map<String, Double> intercepts = modelParams.getIntercepts();
        String[] classes = modelParams.getClasses();
        
        double[] logits = new double[classes.length];
        
        for (int classIdx = 0; classIdx < classes.length; classIdx++) {
            String className = classes[classIdx];
            double[] classCoeffs = coefficients.get(className);
            Double intercept = intercepts.get(className);
            
            if (classCoeffs == null || intercept == null) {
                throw new IllegalArgumentException("Missing coefficients or intercept for class: " + className);
            }
            
            // Linear combination: intercept + sum(coefficient * feature)
            double sum = intercept;
            for (int featIdx = 0; featIdx < normalizedFeatures.length; featIdx++) {
                sum += classCoeffs[featIdx] * normalizedFeatures[featIdx];
            }
            logits[classIdx] = sum;
        }
        
        return logits;
    }
    
    /**
     * Applies softmax function to convert logits to probabilities.
     * P(class_i) = exp(logit_i) / sum(exp(logit_j)) for all j
     * 
     * Uses numerical stability trick: subtract max logit before exp
     */
    public double[] softmax(double[] logits) {
        if (logits == null || logits.length == 0) {
            throw new IllegalArgumentException("Logits array cannot be null or empty");
        }
        
        // Find max logit for numerical stability
        double maxLogit = Double.NEGATIVE_INFINITY;
        for (double logit : logits) {
            if (Double.isNaN(logit) || Double.isInfinite(logit)) {
                throw new IllegalArgumentException("Invalid logit value: " + logit);
            }
            maxLogit = Math.max(maxLogit, logit);
        }
        
        // Calculate exp(logit - maxLogit) for each class
        double[] expLogits = new double[logits.length];
        double sumExp = 0.0;
        
        for (int i = 0; i < logits.length; i++) {
            expLogits[i] = Math.exp(logits[i] - maxLogit);
            sumExp += expLogits[i];
        }
        
        // Normalize to probabilities
        if (sumExp < 1e-10) { // Avoid division by zero
            // If all logits are very negative, assign uniform probability
            double uniformProb = 1.0 / logits.length;
            for (int i = 0; i < logits.length; i++) {
                expLogits[i] = uniformProb;
            }
        } else {
            for (int i = 0; i < logits.length; i++) {
                expLogits[i] /= sumExp;
            }
        }
        
        return expLogits;
    }
    
    /**
     * Converts probabilities to risk score.
     * Score = P(HIGH) * 100 + P(MEDIUM) * 50 + P(LOW) * 10
     */
    public double calculateMLScore(double[] probabilities, String[] classes) {
        if (probabilities.length != classes.length) {
            throw new IllegalArgumentException("Probabilities and classes length mismatch");
        }
        
        double score = 0.0;
        for (int i = 0; i < classes.length; i++) {
            String className = classes[i];
            double prob = probabilities[i];
            
            switch (className.toUpperCase()) {
                case "HIGH":
                    score += prob * 100.0;
                    break;
                case "MEDIUM":
                    score += prob * 50.0;
                    break;
                case "LOW":
                    score += prob * 10.0;
                    break;
                default:
                    // Unknown class, skip
                    break;
            }
        }
        
        return Math.max(0.0, Math.min(100.0, score)); // Clamp to [0, 100]
    }
}

