package com.community.health.risk.ml;

import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Pure Java Random Forest inference engine.
 * Traverses exported decision trees and aggregates votes
 * to produce class probabilities — no external ML libraries needed.
 */
@Component
public class RandomForestInference {

    /**
     * Predicts class probabilities by aggregating votes from all trees.
     * Each tree independently traverses its nodes based on feature values,
     * and the final prediction is the average of all leaf distributions.
     *
     * @param normalizedFeatures Feature values (normalized to [0,1])
     * @param trees              List of decision trees from the model
     * @return Class probability distribution [P(LOW), P(MEDIUM), P(HIGH)]
     */
    public double[] predict(double[] normalizedFeatures, List<MLModelParams.DecisionTreeNode> trees) {
        if (trees == null || trees.isEmpty()) {
            throw new IllegalArgumentException("No decision trees available for prediction");
        }

        int numClasses = 3; // LOW, MEDIUM, HIGH
        double[] aggregatedVotes = new double[numClasses];

        // Each tree casts a vote (its leaf probability distribution)
        for (MLModelParams.DecisionTreeNode tree : trees) {
            double[] treeVote = traverseTree(tree, normalizedFeatures);
            if (treeVote != null && treeVote.length == numClasses) {
                for (int i = 0; i < numClasses; i++) {
                    aggregatedVotes[i] += treeVote[i];
                }
            }
        }

        // Average the votes across all trees
        int treeCount = trees.size();
        double[] probabilities = new double[numClasses];
        double total = 0;
        for (int i = 0; i < numClasses; i++) {
            probabilities[i] = aggregatedVotes[i] / treeCount;
            total += probabilities[i];
        }

        // Normalize to ensure probabilities sum to 1.0
        if (total > 0) {
            for (int i = 0; i < numClasses; i++) {
                probabilities[i] /= total;
            }
        } else {
            // Uniform distribution fallback
            for (int i = 0; i < numClasses; i++) {
                probabilities[i] = 1.0 / numClasses;
            }
        }

        return probabilities;
    }

    /**
     * Traverses a single decision tree to reach a leaf node.
     * At each internal node: if feature[i] <= threshold, go left; else go right.
     *
     * @param node     Current tree node
     * @param features Normalized feature vector
     * @return Leaf node's class probability distribution
     */
    private double[] traverseTree(MLModelParams.DecisionTreeNode node, double[] features) {
        if (node == null) {
            return new double[] { 1.0 / 3, 1.0 / 3, 1.0 / 3 }; // Fallback
        }

        // Base case: reached a leaf node
        if (Boolean.TRUE.equals(node.getLeaf())) {
            return node.getValue();
        }

        // Internal node: split on feature[i] <= threshold
        int featureIdx = node.getFeature();
        double threshold = node.getThreshold();

        if (featureIdx < 0 || featureIdx >= features.length) {
            // Invalid feature index — return uniform
            return new double[] { 1.0 / 3, 1.0 / 3, 1.0 / 3 };
        }

        double featureValue = features[featureIdx];

        // Handle NaN values — go left by convention
        if (Double.isNaN(featureValue)) {
            return traverseTree(node.getLeft(), features);
        }

        // Decision: left if <= threshold, right if > threshold
        if (featureValue <= threshold) {
            return traverseTree(node.getLeft(), features);
        } else {
            return traverseTree(node.getRight(), features);
        }
    }

    /**
     * Converts class probabilities to a weighted risk score.
     * Score = P(HIGH) × 100 + P(MEDIUM) × 50 + P(LOW) × 10
     */
    public double calculateMLScore(double[] probabilities, String[] classes) {
        if (probabilities.length != classes.length) {
            throw new IllegalArgumentException("Probabilities and classes length mismatch");
        }

        double score = 0.0;
        for (int i = 0; i < classes.length; i++) {
            switch (classes[i].toUpperCase()) {
                case "HIGH":
                    score += probabilities[i] * 100.0;
                    break;
                case "MEDIUM":
                    score += probabilities[i] * 50.0;
                    break;
                case "LOW":
                    score += probabilities[i] * 10.0;
                    break;
                default:
                    break;
            }
        }

        return Math.max(0.0, Math.min(100.0, score));
    }
}
