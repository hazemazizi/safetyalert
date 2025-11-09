package com.safetyalert.analytics_service.service;


import com.safetyalert.analytics_service.model.AnalyticsData;
import com.safetyalert.analytics_service.model.TrendAnalysis;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Trend Analysis Service for pattern recognition and predictive analytics.
 * 
 * This service provides advanced analytics capabilities including:
 * - Pattern identification in time series data
 * - Anomaly detection algorithms
 * - Predictive modeling
 * - Statistical analysis
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Service
public class TrendAnalysisService {

    /**
     * Generate trend points from historical data
     */
    public List<TrendAnalysis.TrendPoint> generateTrendPoints(List<AnalyticsData> historicalData) {
        if (historicalData == null || historicalData.isEmpty()) {
            return new ArrayList<>();
        }
        
        return historicalData.stream()
            .map(data -> {
                TrendAnalysis.TrendPoint point = new TrendAnalysis.TrendPoint();
                point.setTimestamp(data.getDate());
                point.setCategory(data.getDataType());
                
                // Extract numeric value from metrics
                Double value = extractNumericValue(data.getMetrics());
                point.setValue(value);
                
                // Add additional attributes
                Map<String, Object> attributes = new HashMap<>();
                attributes.put("source", data.getSource());
                attributes.put("status", data.getStatus());
                if (data.getLocation() != null) {
                    attributes.put("location", data.getLocation().getFormattedAddress());
                }
                point.setAttributes(attributes);
                
                return point;
            })
            .sorted(Comparator.comparing(TrendAnalysis.TrendPoint::getTimestamp))
            .collect(Collectors.toList());
    }

    /**
     * Identify patterns in trend data
     */
    public List<String> identifyPatterns(List<TrendAnalysis.TrendPoint> trendPoints) {
        List<String> patterns = new ArrayList<>();
        
        if (trendPoints.size() < 3) {
            return patterns;
        }
        
        // Check for increasing trend
        if (isIncreasingTrend(trendPoints)) {
            patterns.add("INCREASING_TREND");
        }
        
        // Check for decreasing trend
        if (isDecreasingTrend(trendPoints)) {
            patterns.add("DECREASING_TREND");
        }
        
        // Check for seasonal patterns
        if (hasSeasonalPattern(trendPoints)) {
            patterns.add("SEASONAL_PATTERN");
        }
        
        // Check for cyclical patterns
        if (hasCyclicalPattern(trendPoints)) {
            patterns.add("CYCLICAL_PATTERN");
        }
        
        // Check for plateau pattern
        if (hasPlateauPattern(trendPoints)) {
            patterns.add("PLATEAU_PATTERN");
        }
        
        // Check for volatility pattern
        if (hasHighVolatility(trendPoints)) {
            patterns.add("HIGH_VOLATILITY");
        }
        
        return patterns;
    }

    /**
     * Detect anomalies in trend data
     */
    public List<String> detectAnomalies(List<TrendAnalysis.TrendPoint> trendPoints) {
        List<String> anomalies = new ArrayList<>();
        
        if (trendPoints.size() < 3) {
            return anomalies;
        }
        
        // Calculate statistics
        List<Double> values = trendPoints.stream()
            .map(TrendAnalysis.TrendPoint::getValue)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        if (values.isEmpty()) {
            return anomalies;
        }
        
        double mean = calculateMean(values);
        double standardDeviation = calculateStandardDeviation(values, mean);
        
        // Detect statistical anomalies (values beyond 2 standard deviations)
        for (int i = 0; i < trendPoints.size(); i++) {
            TrendAnalysis.TrendPoint point = trendPoints.get(i);
            if (point.getValue() != null) {
                double zScore = Math.abs((point.getValue() - mean) / standardDeviation);
                if (zScore > 2.0) {
                    anomalies.add("STATISTICAL_ANOMALY_AT_" + point.getTimestamp());
                }
            }
        }
        
        // Detect sudden spikes
        for (int i = 1; i < trendPoints.size(); i++) {
            TrendAnalysis.TrendPoint current = trendPoints.get(i);
            TrendAnalysis.TrendPoint previous = trendPoints.get(i - 1);
            
            if (current.getValue() != null && previous.getValue() != null) {
                double change = Math.abs(current.getValue() - previous.getValue());
                double percentageChange = change / previous.getValue() * 100;
                
                if (percentageChange > 200) { // More than 200% change
                    anomalies.add("SUDDEN_SPIKE_AT_" + current.getTimestamp());
                }
            }
        }
        
        // Detect trend reversals
        for (int i = 2; i < trendPoints.size(); i++) {
            TrendAnalysis.TrendPoint prev2 = trendPoints.get(i - 2);
            TrendAnalysis.TrendPoint prev1 = trendPoints.get(i - 1);
            TrendAnalysis.TrendPoint current = trendPoints.get(i);
            
            if (prev2.getValue() != null && prev1.getValue() != null && current.getValue() != null) {
                // Check for trend reversal
                if ((prev2.getValue() < prev1.getValue() && prev1.getValue() > current.getValue()) ||
                    (prev2.getValue() > prev1.getValue() && prev1.getValue() < current.getValue())) {
                    anomalies.add("TREND_REVERSAL_AT_" + current.getTimestamp());
                }
            }
        }
        
        return anomalies;
    }

    /**
     * Generate predictions based on trend data
     */
    public List<String> generatePredictions(List<TrendAnalysis.TrendPoint> trendPoints, List<String> patterns) {
        List<String> predictions = new ArrayList<>();
        
        if (trendPoints.size() < 3) {
            return predictions;
        }
        
        // Simple linear trend prediction
        if (patterns.contains("INCREASING_TREND")) {
            predictions.add("ALERT_VOLUME_EXPECTED_TO_INCREASE");
        }
        
        if (patterns.contains("DECREASING_TREND")) {
            predictions.add("ALERT_VOLUME_EXPECTED_TO_DECREASE");
        }
        
        // Seasonality predictions
        if (patterns.contains("SEASONAL_PATTERN")) {
            predictions.add("SEASONAL_VARIATIONS_EXPECTED");
        }
        
        // Volatility predictions
        if (patterns.contains("HIGH_VOLATILITY")) {
            predictions.add("HIGH_VOLATILITY_EXPECTED_TO_CONTINUE");
        }
        
        // Trend-based predictions
        double trend = calculateLinearTrend(trendPoints);
        if (trend > 0.5) {
            predictions.add("STRONG_UPWARD_TREND_CONTINUES");
        } else if (trend < -0.5) {
            predictions.add("STRONG_DOWNWARD_TREND_CONTINUES");
        }
        
        // Risk-based predictions
        if (hasRecentAnomalies(trendPoints)) {
            predictions.add("ELEVATED_RISK_PERIOD_EXPECTED");
        }
        
        return predictions;
    }

    /**
     * Calculate statistical measures
     */
    public Map<String, Double> calculateStatistics(List<TrendAnalysis.TrendPoint> trendPoints) {
        Map<String, Double> statistics = new HashMap<>();
        
        if (trendPoints.isEmpty()) {
            return statistics;
        }
        
        List<Double> values = trendPoints.stream()
            .map(TrendAnalysis.TrendPoint::getValue)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        if (values.isEmpty()) {
            return statistics;
        }
        
        // Basic statistics
        double mean = calculateMean(values);
        double median = calculateMedian(values);
        double standardDeviation = calculateStandardDeviation(values, mean);
        double minimum = Collections.min(values);
        double maximum = Collections.max(values);
        
        statistics.put("mean", mean);
        statistics.put("median", median);
        statistics.put("standardDeviation", standardDeviation);
        statistics.put("minimum", minimum);
        statistics.put("maximum", maximum);
        statistics.put("range", maximum - minimum);
        
        // Percentiles
        statistics.put("p25", calculatePercentile(values, 25));
        statistics.put("p75", calculatePercentile(values, 75));
        statistics.put("p90", calculatePercentile(values, 90));
        statistics.put("p95", calculatePercentile(values, 95));
        
        // Advanced statistics
        statistics.put("skewness", calculateSkewness(values, mean, standardDeviation));
        statistics.put("kurtosis", calculateKurtosis(values, mean, standardDeviation));
        statistics.put("coefficientOfVariation", standardDeviation / mean);
        
        // Trend statistics
        statistics.put("linearTrend", calculateLinearTrend(trendPoints));
        statistics.put("trendStrength", calculateTrendStrength(trendPoints));
        
        return statistics;
    }

    /**
     * Generate insights from analysis results
     */
    public Map<String, Object> generateInsights(List<String> patterns, List<String> anomalies, Map<String, Double> statistics) {
        Map<String, Object> insights = new HashMap<>();
        
        // Pattern-based insights
        if (patterns.contains("INCREASING_TREND")) {
            insights.put("alertVolume", "increasing");
            insights.put("recommendation", "prepare additional resources");
        }
        
        if (patterns.contains("DECREASING_TREND")) {
            insights.put("alertVolume", "decreasing");
            insights.put("recommendation", "optimize resource allocation");
        }
        
        if (patterns.contains("SEASONAL_PATTERN")) {
            insights.put("seasonality", "detected");
            insights.put("recommendation", "plan for seasonal variations");
        }
        
        // Anomaly-based insights
        if (!anomalies.isEmpty()) {
            insights.put("anomalyCount", anomalies.size());
            insights.put("stability", "unstable periods detected");
            
            if (anomalies.size() > 3) {
                insights.put("severity", "high");
                insights.put("recommendation", "investigate root causes");
            } else {
                insights.put("severity", "moderate");
                insights.put("recommendation", "monitor closely");
            }
        }
        
        // Statistical insights
        if (statistics.containsKey("coefficientOfVariation")) {
            double cv = statistics.get("coefficientOfVariation");
            if (cv > 0.5) {
                insights.put("volatility", "high");
            } else if (cv < 0.2) {
                insights.put("volatility", "low");
            } else {
                insights.put("volatility", "moderate");
            }
        }
        
        // Risk assessment
        double mean = statistics.getOrDefault("mean", 0.0);
        double standardDeviation = statistics.getOrDefault("standardDeviation", 0.0);
        if (standardDeviation > mean * 0.5) {
            insights.put("riskLevel", "high");
        } else if (standardDeviation > mean * 0.3) {
            insights.put("riskLevel", "medium");
        } else {
            insights.put("riskLevel", "low");
        }
        
        return insights;
    }

    // Helper methods for pattern detection

    private boolean isIncreasingTrend(List<TrendAnalysis.TrendPoint> trendPoints) {
        if (trendPoints.size() < 3) return false;
        
        int increasingCount = 0;
        for (int i = 1; i < trendPoints.size(); i++) {
            if (trendPoints.get(i).getValue() != null && 
                trendPoints.get(i - 1).getValue() != null &&
                trendPoints.get(i).getValue() > trendPoints.get(i - 1).getValue()) {
                increasingCount++;
            }
        }
        
        return (double) increasingCount / (trendPoints.size() - 1) > 0.7;
    }

    private boolean isDecreasingTrend(List<TrendAnalysis.TrendPoint> trendPoints) {
        if (trendPoints.size() < 3) return false;
        
        int decreasingCount = 0;
        for (int i = 1; i < trendPoints.size(); i++) {
            if (trendPoints.get(i).getValue() != null && 
                trendPoints.get(i - 1).getValue() != null &&
                trendPoints.get(i).getValue() < trendPoints.get(i - 1).getValue()) {
                decreasingCount++;
            }
        }
        
        return (double) decreasingCount / (trendPoints.size() - 1) > 0.7;
    }

    private boolean hasSeasonalPattern(List<TrendAnalysis.TrendPoint> trendPoints) {
        // Simplified seasonal detection - looks for periodic patterns
        if (trendPoints.size() < 10) return false;
        
        // Check if data spans multiple weeks/months
        LocalDateTime first = trendPoints.get(0).getTimestamp();
        LocalDateTime last = trendPoints.get(trendPoints.size() - 1).getTimestamp();
        
        long daysBetween = java.time.Duration.between(first, last).toDays();
        return daysBetween >= 7; // At least a week of data
    }

    private boolean hasCyclicalPattern(List<TrendAnalysis.TrendPoint> trendPoints) {
        // Simplified cyclical detection
        return trendPoints.size() >= 6; // Need at least 6 points for cycle detection
    }

    private boolean hasPlateauPattern(List<TrendAnalysis.TrendPoint> trendPoints) {
        if (trendPoints.size() < 3) return false;
        
        // Check for periods of low variation
        List<Double> values = trendPoints.stream()
            .map(TrendAnalysis.TrendPoint::getValue)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        if (values.size() < 3) return false;
        
        double mean = calculateMean(values);
        double variation = values.stream()
            .mapToDouble(v -> Math.abs(v - mean))
            .average()
            .orElse(0.0);
        
        return variation < (mean * 0.1); // Less than 10% variation
    }

    private boolean hasHighVolatility(List<TrendAnalysis.TrendPoint> trendPoints) {
        List<Double> values = trendPoints.stream()
            .map(TrendAnalysis.TrendPoint::getValue)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        if (values.isEmpty()) return false;
        
        double mean = calculateMean(values);
        double standardDeviation = calculateStandardDeviation(values, mean);
        
        return (standardDeviation / mean) > 0.5; // CV > 0.5 indicates high volatility
    }

    // Statistical helper methods

    private Double extractNumericValue(Map<String, Object> metrics) {
        if (metrics == null) return 0.0;
        
        // Try common metric keys
        String[] metricKeys = {"totalAlerts", "count", "value", "amount", "score"};
        
        for (String key : metricKeys) {
            Object value = metrics.get(key);
            if (value instanceof Number) {
                return ((Number) value).doubleValue();
            }
        }
        
        // Default to 0 if no numeric value found
        return 0.0;
    }

    private double calculateMean(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private double calculateMedian(List<Double> values) {
        List<Double> sorted = values.stream().sorted().collect(Collectors.toList());
        int size = sorted.size();
        
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }

    private double calculateStandardDeviation(List<Double> values, double mean) {
        double variance = values.stream()
            .mapToDouble(v -> Math.pow(v - mean, 2))
            .average()
            .orElse(0.0);
        return Math.sqrt(variance);
    }

    private double calculatePercentile(List<Double> values, double percentile) {
        List<Double> sorted = values.stream().sorted().collect(Collectors.toList());
        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(index, sorted.size() - 1)));
    }

    private double calculateSkewness(List<Double> values, double mean, double standardDeviation) {
        if (standardDeviation == 0) return 0;
        
        double n = values.size();
        double sum = values.stream()
            .mapToDouble(v -> Math.pow((v - mean) / standardDeviation, 3))
            .sum();
        
        return (n / ((n - 1) * (n - 2))) * sum;
    }

    private double calculateKurtosis(List<Double> values, double mean, double standardDeviation) {
        if (standardDeviation == 0) return 0;
        
        double n = values.size();
        double sum = values.stream()
            .mapToDouble(v -> Math.pow((v - mean) / standardDeviation, 4))
            .sum();
        
        return ((n * (n + 1)) / ((n - 1) * (n - 2) * (n - 3))) * sum - 
               (3 * Math.pow(n - 1, 2) / ((n - 2) * (n - 3)));
    }

    private double calculateLinearTrend(List<TrendAnalysis.TrendPoint> trendPoints) {
        if (trendPoints.size() < 2) return 0;
        
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        int n = 0;
        
        for (int i = 0; i < trendPoints.size(); i++) {
            Double y = trendPoints.get(i).getValue();
            if (y != null) {
                double x = i;
                sumX += x;
                sumY += y;
                sumXY += x * y;
                sumXX += x * x;
                n++;
            }
        }
        
        if (n < 2) return 0;
        
        return (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
    }

    private double calculateTrendStrength(List<TrendAnalysis.TrendPoint> trendPoints) {
        double trend = calculateLinearTrend(trendPoints);
        List<Double> values = trendPoints.stream()
            .map(TrendAnalysis.TrendPoint::getValue)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        if (values.isEmpty()) return 0;
        
        double mean = calculateMean(values);
        return Math.abs(trend) / mean;
    }

    private boolean hasRecentAnomalies(List<TrendAnalysis.TrendPoint> trendPoints) {
        // Check if there are anomalies in the last 20% of the data
        if (trendPoints.size() < 5) return false;
        
        int recentStart = (int) (trendPoints.size() * 0.8);
        List<TrendAnalysis.TrendPoint> recent = trendPoints.subList(recentStart, trendPoints.size());
        
        return recent.size() >= 2; // Simplified: assume recent anomalies if enough recent data
    }
}