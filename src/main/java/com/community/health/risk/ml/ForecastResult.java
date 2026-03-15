package com.community.health.risk.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of time-series forecasting using Exponential Smoothing.
 * Contains the forecast, trend analysis, and optimized parameters.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForecastResult {

    /**
     * Predicted risk score for the next time step (0-100)
     */
    private Double forecastScore;

    /**
     * Trend direction: RISING, STABLE, or DECLINING
     */
    private String trendDirection;

    /**
     * Confidence in the forecast (0.0 to 1.0)
     */
    private Double confidence;

    /**
     * Upper bound of 95% confidence interval
     */
    private Double upperBound;

    /**
     * Lower bound of 95% confidence interval
     */
    private Double lowerBound;

    /**
     * Optimized alpha (level smoothing parameter)
     * Found by minimizing MSE over historical data
     */
    private Double optimizedAlpha;

    /**
     * Optimized beta (trend smoothing parameter)
     * Found by minimizing MSE over historical data
     */
    private Double optimizedBeta;

    /**
     * Mean Squared Error of the optimized model on historical data
     */
    private Double mse;

    /**
     * Historical scores used for forecasting (oldest to newest)
     */
    private double[] historicalScores;
}
