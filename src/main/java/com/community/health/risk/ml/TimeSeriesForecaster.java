package com.community.health.risk.ml;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Time-series forecasting using Holt's Double Exponential Smoothing.
 * 
 * Optimization Concept: The smoothing parameters (alpha, beta) are
 * optimized by minimizing Mean Squared Error (MSE) over historical data
 * using a grid search over the parameter space.
 * 
 * Level equation: L_t = α × Y_t + (1 - α)(L_{t-1} + T_{t-1})
 * Trend equation: T_t = β × (L_t - L_{t-1}) + (1 - β) × T_{t-1}
 * Forecast: F_{t+h} = L_t + h × T_t
 */
@Component
@Slf4j
public class TimeSeriesForecaster {

    private static final double ALPHA_MIN = 0.1;
    private static final double ALPHA_MAX = 0.9;
    private static final double BETA_MIN = 0.05;
    private static final double BETA_MAX = 0.5;
    private static final double STEP = 0.05;

    /**
     * Generates a forecast for the next time step using optimized ETS.
     *
     * @param historicalScores Risk scores ordered oldest → newest
     * @param stepsAhead       Number of steps to forecast ahead
     * @return Detailed forecast result with optimized parameters
     */
    public ForecastResult forecast(List<Double> historicalScores, int stepsAhead) {
        if (historicalScores == null || historicalScores.isEmpty()) {
            return buildDefaultForecast(0.0, historicalScores);
        }

        if (historicalScores.size() == 1) {
            return buildDefaultForecast(historicalScores.get(0), historicalScores);
        }

        if (historicalScores.size() == 2) {
            // With only 2 points, use simple linear extrapolation
            double latest = historicalScores.get(1);
            double trend = historicalScores.get(1) - historicalScores.get(0);
            double forecast = clampScore(latest + trend * stepsAhead);
            return ForecastResult.builder()
                    .forecastScore(forecast)
                    .trendDirection(determineTrend(trend))
                    .confidence(0.5)
                    .upperBound(clampScore(forecast + 15))
                    .lowerBound(clampScore(forecast - 15))
                    .optimizedAlpha(0.5)
                    .optimizedBeta(0.5)
                    .mse(0.0)
                    .historicalScores(historicalScores.stream().mapToDouble(Double::doubleValue).toArray())
                    .build();
        }

        // Optimization: Grid search for optimal alpha and beta
        double bestAlpha = 0.3;
        double bestBeta = 0.1;
        double bestMSE = Double.MAX_VALUE;

        for (double alpha = ALPHA_MIN; alpha <= ALPHA_MAX; alpha += STEP) {
            for (double beta = BETA_MIN; beta <= BETA_MAX; beta += STEP) {
                double mse = calculateMSE(historicalScores, alpha, beta);
                if (mse < bestMSE) {
                    bestMSE = mse;
                    bestAlpha = alpha;
                    bestBeta = beta;
                }
            }
        }

        log.debug("ETS Parameter Optimization: α={}, β={}, MSE={}",
                String.format("%.2f", bestAlpha),
                String.format("%.2f", bestBeta),
                String.format("%.4f", bestMSE));

        // Apply Holt's method with optimal parameters
        double[] result = applyHoltsMethod(historicalScores, bestAlpha, bestBeta);
        double level = result[0];
        double trend = result[1];

        // Forecast h steps ahead
        double forecastScore = clampScore(level + stepsAhead * trend);

        // Confidence interval based on MSE
        double stdError = Math.sqrt(bestMSE);
        double confidenceWidth = 1.96 * stdError; // 95% confidence interval

        // Confidence: higher with more data points, lower MSE
        double confidence = Math.min(0.95,
                0.5 + (0.3 * Math.min(1.0, historicalScores.size() / 15.0))
                        + (0.15 * Math.max(0, 1.0 - bestMSE / 500.0)));

        return ForecastResult.builder()
                .forecastScore(forecastScore)
                .trendDirection(determineTrend(trend))
                .confidence(Math.round(confidence * 100.0) / 100.0)
                .upperBound(clampScore(forecastScore + confidenceWidth))
                .lowerBound(clampScore(forecastScore - confidenceWidth))
                .optimizedAlpha(Math.round(bestAlpha * 100.0) / 100.0)
                .optimizedBeta(Math.round(bestBeta * 100.0) / 100.0)
                .mse(Math.round(bestMSE * 10000.0) / 10000.0)
                .historicalScores(historicalScores.stream().mapToDouble(Double::doubleValue).toArray())
                .build();
    }

    /**
     * Calculates Mean Squared Error for given alpha and beta on historical data.
     * This is the objective function being minimized during parameter optimization.
     */
    private double calculateMSE(List<Double> data, double alpha, double beta) {
        int n = data.size();
        if (n < 3)
            return Double.MAX_VALUE;

        // Initialize level and trend
        double level = data.get(0);
        double trend = data.get(1) - data.get(0);

        double sumSquaredError = 0;
        int errorCount = 0;

        for (int t = 1; t < n; t++) {
            // One-step-ahead forecast
            double forecast = level + trend;
            double actual = data.get(t);
            double error = actual - forecast;
            sumSquaredError += error * error;
            errorCount++;

            // Update level and trend
            double prevLevel = level;
            level = alpha * actual + (1 - alpha) * (level + trend);
            trend = beta * (level - prevLevel) + (1 - beta) * trend;
        }

        return errorCount > 0 ? sumSquaredError / errorCount : Double.MAX_VALUE;
    }

    /**
     * Applies Holt's Double Exponential Smoothing to get final level and trend.
     */
    private double[] applyHoltsMethod(List<Double> data, double alpha, double beta) {
        double level = data.get(0);
        double trend = data.get(1) - data.get(0);

        for (int t = 1; t < data.size(); t++) {
            double prevLevel = level;
            level = alpha * data.get(t) + (1 - alpha) * (level + trend);
            trend = beta * (level - prevLevel) + (1 - beta) * trend;
        }

        return new double[] { level, trend };
    }

    private String determineTrend(double trend) {
        if (trend > 2.0)
            return "RISING";
        if (trend < -2.0)
            return "DECLINING";
        return "STABLE";
    }

    private double clampScore(double score) {
        return Math.max(0.0, Math.min(100.0, score));
    }

    private ForecastResult buildDefaultForecast(double score, List<Double> historical) {
        return ForecastResult.builder()
                .forecastScore(score)
                .trendDirection("STABLE")
                .confidence(0.3)
                .upperBound(clampScore(score + 20))
                .lowerBound(clampScore(score - 20))
                .optimizedAlpha(0.3)
                .optimizedBeta(0.1)
                .mse(0.0)
                .historicalScores(historical != null
                        ? historical.stream().mapToDouble(Double::doubleValue).toArray()
                        : new double[0])
                .build();
    }
}
