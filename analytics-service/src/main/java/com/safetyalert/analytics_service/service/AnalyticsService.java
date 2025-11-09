package com.safetyalert.analytics_service.service;


import com.safetyalert.analytics_service.model.*;
import com.safetyalert.analytics_service.repository.AlertStatisticsRepository;
import com.safetyalert.analytics_service.repository.AnalyticsDataRepository;
import com.safetyalert.analytics_service.repository.DashboardMetricsRepository;
import com.safetyalert.analytics_service.repository.TrendAnalysisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Point;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * Core Analytics Service for data aggregation and processing.
 * 
 * This service provides comprehensive analytics capabilities including:
 * - Data aggregation from multiple sources
 * - Real-time metrics calculation
 * - Trend analysis and pattern recognition
 * - Dashboard metrics generation
 * - Predictive analytics
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Service
@Transactional
public class AnalyticsService {

    @Autowired
    private AnalyticsDataRepository analyticsDataRepository;

    @Autowired
    private AlertStatisticsRepository alertStatisticsRepository;

    @Autowired
    private TrendAnalysisRepository trendAnalysisRepository;

    @Autowired
    private DashboardMetricsRepository dashboardMetricsRepository;

    @Autowired
    private DataAggregationService dataAggregationService;

    @Autowired
    private TrendAnalysisService trendAnalysisService;

    @Autowired
    private ReportGenerationService reportGenerationService;

    @Autowired
    @Qualifier("analyticsExecutor")
    private Executor analyticsExecutor;

    @Autowired
    @Qualifier("analyticsProcessorExecutor")
    private Executor analyticsProcessorExecutor;

    @Autowired
    @Qualifier("reportExecutor")
    private Executor reportExecutor;

    // Feign Clients for external service communication
    @Autowired
    private AlertServiceFeignClient alertServiceClient;

    @Autowired
    private UserServiceFeignClient userServiceClient;

    /**
     * Aggregate data from alert service and other sources
     */
    @Async("analyticsExecutor")
    public CompletableFuture<AnalyticsData> aggregateData(String dataType, LocalDateTime date, LocationData location) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Fetch data from alert service
                Map<String, Object> metrics = dataAggregationService.aggregateFromAlertService(dataType, date);
                
                AnalyticsData analyticsData = new AnalyticsData(dataType, date, location, metrics, "alert-service");
                analyticsData.setCounts(calculateCounts(metrics));
                analyticsData.setTags(generateTags(dataType, metrics));
                analyticsData.setDescription(generateDescription(dataType, metrics));
                
                return analyticsDataRepository.save(analyticsData);
            } catch (Exception e) {
                throw new RuntimeException("Failed to aggregate data: " + e.getMessage(), e);
            }
        }, analyticsExecutor);
    }

    /**
     * Process alert statistics
     */
    @Async("analyticsProcessorExecutor")
    public CompletableFuture<AlertStatistics> processAlertStatistics(String alertType, LocalDateTime date, LocationData location) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                AlertStatistics stats = new AlertStatistics(alertType, date, location);
                
                // Fetch alert data from alert service
                Map<String, Object> alertData = dataAggregationService.getAlertData(alertType, date);
                
                // Calculate statistics
                stats.setTotalAlerts((Integer) alertData.getOrDefault("totalAlerts", 0));
                stats.setResolvedAlerts((Integer) alertData.getOrDefault("resolvedAlerts", 0));
                stats.setPendingAlerts((Integer) alertData.getOrDefault("pendingAlerts", 0));
                stats.setEscalatedAlerts((Integer) alertData.getOrDefault("escalatedAlerts", 0));
                stats.setCancelledAlerts((Integer) alertData.getOrDefault("cancelledAlerts", 0));
                
                // Response time statistics
                Double avgResponseTime = (Double) alertData.get("averageResponseTime");
                stats.setAverageResponseTimeMinutes(avgResponseTime);
                stats.setMedianResponseTimeMinutes(calculateMedianResponseTime(alertData));
                stats.setMinResponseTimeMinutes(((Number) alertData.getOrDefault("minResponseTime", 0)).longValue());
                stats.setMaxResponseTimeMinutes(((Number) alertData.getOrDefault("maxResponseTime", 0)).longValue());
                
                // Performance metrics
                stats.setResolutionRate(calculateResolutionRate(stats));
                stats.setEscalationRate(calculateEscalationRate(stats));
                stats.setCancellationRate(calculateCancellationRate(stats));
                
                // Time-based distributions
                stats.setHourlyDistribution(getHourlyDistribution(alertData));
                stats.setDailyDistribution(getDailyDistribution(alertData));
                stats.setMonthlyDistribution(getMonthlyDistribution(alertData));
                
                // Geographic distributions
                stats.setCityCounts(getCityCounts(alertData));
                stats.setRegionCounts(getRegionCounts(alertData));
                
                stats.setAlertStatus("PROCESSED");
                stats.setAggregationPeriod("HOURLY");
                
                return alertStatisticsRepository.save(stats);
            } catch (Exception e) {
                throw new RuntimeException("Failed to process alert statistics: " + e.getMessage(), e);
            }
        }, analyticsProcessorExecutor);
    }

    /**
     * Generate trend analysis
     */
    @Async("analyticsProcessorExecutor")
    public CompletableFuture<TrendAnalysis> generateTrendAnalysis(String analysisType, String subject, DateRange dateRange) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                TrendAnalysis analysis = new TrendAnalysis(analysisType, subject, dateRange);
                
                // Fetch historical data for trend analysis
                List<AnalyticsData> historicalData = analyticsDataRepository
                    .findByDataTypeAndDateBetween(subject, dateRange.getStart(), dateRange.getEnd());
                
                // Generate trend points
                List<TrendPoint> trendPoints = trendAnalysisService.generateTrendPoints(historicalData);
                analysis.setTrendPoints(trendPoints);
                
                // Identify patterns
                List<String> patterns = trendAnalysisService.identifyPatterns(trendPoints);
                analysis.setIdentifiedPatterns(patterns);
                
                // Detect anomalies
                List<String> anomalies = trendAnalysisService.detectAnomalies(trendPoints);
                analysis.setAnomalies(anomalies);
                
                // Generate predictions
                List<String> predictions = trendAnalysisService.generatePredictions(trendPoints, patterns);
                analysis.setPredictions(predictions);
                
                // Calculate statistics
                Map<String, Double> statistics = trendAnalysisService.calculateStatistics(trendPoints);
                analysis.setStatistics(statistics);
                
                // Generate insights
                Map<String, Object> insights = trendAnalysisService.generateInsights(patterns, anomalies, statistics);
                analysis.setInsights(insights);
                
                // Calculate confidence levels
                analysis.setPatternConfidence(calculatePatternConfidence(patterns));
                analysis.setAnomalyConfidence(calculateAnomalyConfidence(anomalies));
                analysis.setPredictionConfidence(calculatePredictionConfidence(predictions, statistics));
                
                // Assess impact
                analysis.setImpactLevel(assessImpactLevel(statistics, anomalies));
                analysis.setImpactMetrics(calculateImpactMetrics(statistics));
                
                // Generate recommendations
                Map<String, String> recommendations = generateRecommendations(patterns, anomalies, insights);
                analysis.setRecommendations(recommendations);
                
                analysis.setStatus("COMPLETED");
                analysis.setAnalysisMethod("MACHINE_LEARNING");
                
                return trendAnalysisRepository.save(analysis);
            } catch (Exception e) {
                throw new RuntimeException("Failed to generate trend analysis: " + e.getMessage(), e);
            }
        }, analyticsProcessorExecutor);
    }

    /**
     * Update dashboard metrics
     */
    @Async("analyticsExecutor")
    public CompletableFuture<DashboardMetrics> updateDashboardMetrics(String dashboardType, String metricCategory, LocalDateTime date) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                DashboardMetrics metrics = new DashboardMetrics(dashboardType, metricCategory, date);
                
                // Fetch real-time data
                Map<String, Object> realTimeData = dataAggregationService.getRealTimeData();
                
                // Set alert metrics
                metrics.setTotalAlerts((Integer) realTimeData.getOrDefault("totalAlerts", 0));
                metrics.setActiveAlerts((Integer) realTimeData.getOrDefault("activeAlerts", 0));
                metrics.setResolvedAlerts((Integer) realTimeData.getOrDefault("resolvedAlerts", 0));
                metrics.setEscalatedAlerts((Integer) realTimeData.getOrDefault("escalatedAlerts", 0));
                
                // Calculate rates
                metrics.setAlertResolutionRate(calculateAlertResolutionRate(realTimeData));
                metrics.setAverageResponseTime((Double) realTimeData.getOrDefault("averageResponseTime", 0.0));
                
                // Set performance metrics
                metrics.setSystemUptime((Double) realTimeData.getOrDefault("systemUptime", 100.0));
                metrics.setSystemHealthScore((Integer) realTimeData.getOrDefault("systemHealthScore", 100));
                metrics.setSystemLoad((Double) realTimeData.getOrDefault("systemLoad", 0.5));
                metrics.setSystemStatus(determineSystemStatus(metrics));
                
                // Set real-time metrics
                metrics.setActiveUsers((Integer) realTimeData.getOrDefault("activeUsers", 0));
                metrics.setConcurrentAlerts((Integer) realTimeData.getOrDefault("concurrentAlerts", 0));
                
                // Calculate trend
                Double trendChange = calculateAlertTrendChange();
                metrics.setAlertTrendChange(trendChange);
                metrics.setTrendDirection(determineTrendDirection(trendChange));
                
                // Set KPIs
                Map<String, Object> kpis = generateKpis(realTimeData);
                metrics.setKpis(kpis);
                
                // Set geographic distribution
                metrics.setGeographicDistribution(getGeographicDistribution());
                metrics.setRiskScore(calculateRiskScore(realTimeData));
                
                // Generate insights
                metrics.setTrendInsights(generateTrendInsights(trendChange, metrics));
                
                return dashboardMetricsRepository.save(metrics);
            } catch (Exception e) {
                throw new RuntimeException("Failed to update dashboard metrics: " + e.getMessage(), e);
            }
        }, analyticsExecutor);
    }

    // Helper methods

    private Map<String, Integer> calculateCounts(Map<String, Object> metrics) {
        Map<String, Integer> counts = new HashMap<>();
        metrics.forEach((key, value) -> {
            if (value instanceof Number) {
                counts.put(key, ((Number) value).intValue());
            }
        });
        return counts;
    }

    private List<String> generateTags(String dataType, Map<String, Object> metrics) {
        List<String> tags = new ArrayList<>();
        tags.add(dataType.toLowerCase());
        tags.add("analytics");
        tags.add("aggregated");
        
        // Add tags based on metrics
        if (metrics.getOrDefault("totalAlerts", 0) instanceof Number) {
            Integer totalAlerts = ((Number) metrics.get("totalAlerts")).intValue();
            if (totalAlerts > 100) tags.add("high-volume");
            else if (totalAlerts > 10) tags.add("medium-volume");
            else tags.add("low-volume");
        }
        
        return tags;
    }

    private String generateDescription(String dataType, Map<String, Object> metrics) {
        Integer totalAlerts = (Integer) metrics.getOrDefault("totalAlerts", 0);
        return String.format("Analytics data for %s with %d alerts processed", dataType, totalAlerts);
    }

    private Double calculateMedianResponseTime(Map<String, Object> alertData) {
        // Simplified median calculation - in real implementation, fetch sorted response times
        return (Double) alertData.getOrDefault("averageResponseTime", 0.0);
    }

    private Double calculateResolutionRate(AlertStatistics stats) {
        if (stats.getTotalAlerts() == null || stats.getTotalAlerts() == 0) return 0.0;
        return (double) stats.getResolvedAlerts() / stats.getTotalAlerts() * 100;
    }

    private Double calculateEscalationRate(AlertStatistics stats) {
        if (stats.getTotalAlerts() == null || stats.getTotalAlerts() == 0) return 0.0;
        return (double) stats.getEscalatedAlerts() / stats.getTotalAlerts() * 100;
    }

    private Double calculateCancellationRate(AlertStatistics stats) {
        if (stats.getTotalAlerts() == null || stats.getTotalAlerts() == 0) return 0.0;
        return (double) stats.getCancelledAlerts() / stats.getTotalAlerts() * 100;
    }

    private Map<String, Integer> getHourlyDistribution(Map<String, Object> alertData) {
        // Return mock hourly distribution - in real implementation, calculate from data
        Map<String, Integer> distribution = new HashMap<>();
        for (int i = 0; i < 24; i++) {
            distribution.put(String.format("%02d:00", i), (int) (Math.random() * 20));
        }
        return distribution;
    }

    private Map<String, Integer> getDailyDistribution(Map<String, Object> alertData) {
        // Return mock daily distribution
        Map<String, Integer> distribution = new HashMap<>();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        for (String day : days) {
            distribution.put(day, (int) (Math.random() * 100));
        }
        return distribution;
    }

    private Map<String, Integer> getMonthlyDistribution(Map<String, Object> alertData) {
        // Return mock monthly distribution
        Map<String, Integer> distribution = new HashMap<>();
        for (int i = 1; i <= 12; i++) {
            distribution.put(String.format("Month %02d", i), (int) (Math.random() * 500));
        }
        return distribution;
    }

    private Map<String, Integer> getCityCounts(Map<String, Object> alertData) {
        // Return mock city counts
        Map<String, Integer> counts = new HashMap<>();
        counts.put("New York", 150);
        counts.put("Los Angeles", 120);
        counts.put("Chicago", 90);
        counts.put("Houston", 80);
        return counts;
    }

    private Map<String, Integer> getRegionCounts(Map<String, Object> alertData) {
        // Return mock region counts
        Map<String, Integer> counts = new HashMap<>();
        counts.put("Northeast", 400);
        counts.put("Southeast", 350);
        counts.put("Midwest", 300);
        counts.put("West", 280);
        return counts;
    }

    private Double calculatePatternConfidence(List<String> patterns) {
        if (patterns.isEmpty()) return 0.0;
        return Math.min(0.95, patterns.size() * 0.2);
    }

    private Double calculateAnomalyConfidence(List<String> anomalies) {
        if (anomalies.isEmpty()) return 0.0;
        return Math.min(0.90, anomalies.size() * 0.15);
    }

    private Double calculatePredictionConfidence(List<String> predictions, Map<String, Double> statistics) {
        if (predictions.isEmpty()) return 0.0;
        Double stdDev = statistics.getOrDefault("standardDeviation", 0.0);
        return Math.max(0.5, 1.0 - (stdDev / 100.0));
    }

    private String assessImpactLevel(Map<String, Double> statistics, List<String> anomalies) {
        if (anomalies.size() > 5) return "CRITICAL";
        if (anomalies.size() > 3) return "HIGH";
        if (anomalies.size() > 1) return "MEDIUM";
        return "LOW";
    }

    private Map<String, Object> calculateImpactMetrics(Map<String, Double> statistics) {
        Map<String, Object> impactMetrics = new HashMap<>();
        impactMetrics.put("affectedAlerts", (int) (statistics.getOrDefault("mean", 0.0) * 10));
        impactMetrics.put("estimatedCost", statistics.getOrDefault("mean", 0.0) * 50);
        impactMetrics.put("responseTimeImpact", statistics.getOrDefault("standardDeviation", 0.0));
        return impactMetrics;
    }

    private Map<String, String> generateRecommendations(List<String> patterns, List<String> anomalies, Map<String, Object> insights) {
        Map<String, String> recommendations = new HashMap<>();
        
        if (!patterns.isEmpty()) {
            recommendations.put("pattern", "Monitor identified patterns for proactive management");
        }
        
        if (!anomalies.isEmpty()) {
            recommendations.put("anomaly", "Investigate anomalies and implement corrective measures");
        }
        
        recommendations.put("general", "Continue monitoring and data collection for improved analytics");
        
        return recommendations;
    }

    private Double calculateAlertResolutionRate(Map<String, Object> realTimeData) {
        Integer totalAlerts = (Integer) realTimeData.getOrDefault("totalAlerts", 0);
        Integer resolvedAlerts = (Integer) realTimeData.getOrDefault("resolvedAlerts", 0);
        return totalAlerts > 0 ? (double) resolvedAlerts / totalAlerts * 100 : 0.0;
    }

    private String determineSystemStatus(DashboardMetrics metrics) {
        if (metrics.getSystemHealthScore() < 50) return "CRITICAL";
        if (metrics.getSystemHealthScore() < 70) return "WARNING";
        return "HEALTHY";
    }

    private Double calculateAlertTrendChange() {
        // Mock trend calculation - in real implementation, compare current vs previous period
        return (Math.random() - 0.5) * 20; // -10% to +10%
    }

    private String determineTrendDirection(Double trendChange) {
        if (trendChange > 5) return "INCREASING";
        if (trendChange < -5) return "DECREASING";
        return "STABLE";
    }

    private Map<String, Object> generateKpis(Map<String, Object> realTimeData) {
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalAlerts", realTimeData.getOrDefault("totalAlerts", 0));
        kpis.put("activeAlerts", realTimeData.getOrDefault("activeAlerts", 0));
        kpis.put("resolutionRate", calculateAlertResolutionRate(realTimeData));
        kpis.put("avgResponseTime", realTimeData.getOrDefault("averageResponseTime", 0.0));
        return kpis;
    }

    private Map<String, Double> getGeographicDistribution() {
        // Return mock geographic distribution
        Map<String, Double> distribution = new HashMap<>();
        distribution.put("Northeast", 0.25);
        distribution.put("Southeast", 0.30);
        distribution.put("Midwest", 0.20);
        distribution.put("West", 0.25);
        return distribution;
    }

    private Double calculateRiskScore(Map<String, Object> realTimeData) {
        Integer activeAlerts = (Integer) realTimeData.getOrDefault("activeAlerts", 0);
        Double avgResponseTime = (Double) realTimeData.getOrDefault("averageResponseTime", 0.0);
        return Math.min(1.0, (activeAlerts * 0.01) + (avgResponseTime * 0.001));
    }

    private List<String> generateTrendInsights(Double trendChange, DashboardMetrics metrics) {
        List<String> insights = new ArrayList<>();
        
        if (trendChange > 5) {
            insights.add("Alert volume is increasing - consider resource allocation");
        } else if (trendChange < -5) {
            insights.add("Alert volume is decreasing - positive trend");
        }
        
        if (metrics.getAverageResponseTime() > 30) {
            insights.add("Response times are above target - investigate bottlenecks");
        }
        
        return insights;
    }

    // Query methods for external use

    public Page<AnalyticsData> getAnalyticsData(String dataType, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        if (dataType != null && startDate != null && endDate != null) {
            return analyticsDataRepository.findByDataTypeAndDateBetween(dataType, startDate, endDate, pageable);
        } else if (dataType != null) {
            return analyticsDataRepository.findByDataType(dataType, pageable);
        } else if (startDate != null && endDate != null) {
            return analyticsDataRepository.findByDateBetween(startDate, endDate, pageable);
        } else {
            return analyticsDataRepository.findAll(pageable);
        }
    }

    public List<AlertStatistics> getAlertStatistics(String alertType, LocalDateTime startDate, LocalDateTime endDate) {
        if (alertType != null && startDate != null && endDate != null) {
            return alertStatisticsRepository.findByAlertTypeAndDateBetween(alertType, startDate, endDate);
        } else if (alertType != null) {
            return alertStatisticsRepository.findByAlertType(alertType);
        } else if (startDate != null && endDate != null) {
            return alertStatisticsRepository.findByDateBetween(startDate, endDate);
        } else {
            return alertStatisticsRepository.findAll();
        }
    }

    public List<TrendAnalysis> getTrendAnalysis(String analysisType, String subject) {
        if (analysisType != null && subject != null) {
            return trendAnalysisRepository.findByAnalysisTypeAndSubject(analysisType, subject);
        } else if (analysisType != null) {
            return trendAnalysisRepository.findByAnalysisType(analysisType);
        } else if (subject != null) {
            return trendAnalysisRepository.findBySubject(subject);
        } else {
            return trendAnalysisRepository.findAll();
        }
    }

    public List<DashboardMetrics> getDashboardMetrics(String dashboardType, String metricCategory) {
        if (dashboardType != null && metricCategory != null) {
            return dashboardMetricsRepository.findByDashboardTypeAndMetricCategory(dashboardType, metricCategory);
        } else if (dashboardType != null) {
            return dashboardMetricsRepository.findByDashboardType(dashboardType);
        } else if (metricCategory != null) {
            return dashboardMetricsRepository.findByMetricCategory(metricCategory);
        } else {
            return dashboardMetricsRepository.findAll();
        }
    }
}