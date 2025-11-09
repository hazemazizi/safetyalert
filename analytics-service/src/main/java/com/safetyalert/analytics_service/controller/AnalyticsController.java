package com.safetyalert.analytics_service.controller;

import com.safetyalert.analytics.model.*;
import com.safetyalert.analytics.service.*;
import com.safetyalert.analytics_service.model.*;
import com.safetyalert.analytics_service.service.AnalyticsService;
import com.safetyalert.analytics_service.service.DataAggregationService;
import com.safetyalert.analytics_service.service.ReportGenerationService;
import com.safetyalert.analytics_service.service.TrendAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Analytics Controller for handling analytics API requests.
 * 
 * Provides RESTful endpoints for:
 * - Data aggregation
 * - Analytics queries
 * - Trend analysis
 * - Report generation
 * - Dashboard metrics
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Analytics and reporting endpoints")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private DataAggregationService dataAggregationService;

    @Autowired
    private TrendAnalysisService trendAnalysisService;

    @Autowired
    private ReportGenerationService reportGenerationService;

    // Data Aggregation Endpoints

    @PostMapping("/aggregate")
    @Operation(summary = "Aggregate data from external services", 
              description = "Triggers data aggregation from alert and user services")
    public CompletableFuture<ResponseEntity<AnalyticsData>> aggregateData(
            @Parameter(description = "Type of data to aggregate", required = true)
            @RequestParam String dataType,
            @Parameter(description = "Date for aggregation", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @Parameter(description = "Location data (optional)")
            @RequestBody(required = false) LocationData location) {
        
        return analyticsService.aggregateData(dataType, date, location)
            .thenApply(data -> ResponseEntity.ok(data))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    @PostMapping("/process-alert-statistics")
    @Operation(summary = "Process alert statistics", 
              description = "Processes and calculates alert statistics")
    public CompletableFuture<ResponseEntity<AlertStatistics>> processAlertStatistics(
            @Parameter(description = "Alert type", required = true)
            @RequestParam String alertType,
            @Parameter(description = "Date for statistics", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @Parameter(description = "Location data (optional)")
            @RequestBody(required = false) LocationData location) {
        
        return analyticsService.processAlertStatistics(alertType, date, location)
            .thenApply(stats -> ResponseEntity.ok(stats))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    // Analytics Query Endpoints

    @GetMapping("/data")
    @Operation(summary = "Get analytics data", 
              description = "Retrieves analytics data with filtering and pagination")
    public ResponseEntity<Page<AnalyticsData>> getAnalyticsData(
            @Parameter(description = "Data type filter")
            @RequestParam(required = false) String dataType,
            @Parameter(description = "Start date filter")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date filter")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AnalyticsData> result = analyticsService.getAnalyticsData(dataType, startDate, endDate, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get alert statistics", 
              description = "Retrieves alert statistics with filtering")
    public ResponseEntity<List<AlertStatistics>> getAlertStatistics(
            @Parameter(description = "Alert type filter")
            @RequestParam(required = false) String alertType,
            @Parameter(description = "Start date filter")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date filter")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        List<AlertStatistics> result = analyticsService.getAlertStatistics(alertType, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/nearby")
    @Operation(summary = "Get nearby analytics data", 
              description = "Retrieves analytics data near a specific location")
    public ResponseEntity<List<AnalyticsData>> getNearbyAnalytics(
            @Parameter(description = "Longitude", required = true) @RequestParam double longitude,
            @Parameter(description = "Latitude", required = true) @RequestParam double latitude,
            @Parameter(description = "Maximum distance in meters", required = true) @RequestParam double maxDistanceMeters) {
        
        // This would typically call a service method to get nearby data
        return ResponseEntity.ok(Collections.emptyList());
    }

    // Trend Analysis Endpoints

    @PostMapping("/trend-analysis")
    @Operation(summary = "Generate trend analysis", 
              description = "Creates a new trend analysis")
    public CompletableFuture<ResponseEntity<TrendAnalysis>> generateTrendAnalysis(
            @Parameter(description = "Analysis type", required = true)
            @RequestParam String analysisType,
            @Parameter(description = "Subject of analysis", required = true)
            @RequestParam String subject,
            @Parameter(description = "Date range for analysis", required = true)
            @RequestBody TrendAnalysis.DateRange dateRange) {
        
        return analyticsService.generateTrendAnalysis(analysisType, subject, dateRange)
            .thenApply(analysis -> ResponseEntity.ok(analysis))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    @GetMapping("/trends")
    @Operation(summary = "Get trend analysis", 
              description = "Retrieves existing trend analysis")
    public ResponseEntity<List<TrendAnalysis>> getTrendAnalysis(
            @Parameter(description = "Analysis type filter")
            @RequestParam(required = false) String analysisType,
            @Parameter(description = "Subject filter")
            @RequestParam(required = false) String subject) {
        
        List<TrendAnalysis> result = analyticsService.getTrendAnalysis(analysisType, subject);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/trends/critical")
    @Operation(summary = "Get critical trend analysis", 
              description = "Retrieves trend analysis with high/critical impact")
    public ResponseEntity<List<TrendAnalysis>> getCriticalTrendAnalysis() {
        
        // This would typically call a repository method to get critical trends
        return ResponseEntity.ok(Collections.emptyList());
    }

    @GetMapping("/trends/patterns")
    @Operation(summary = "Get identified patterns", 
              description = "Retrieves all identified patterns from trend analysis")
    public ResponseEntity<List<String>> getIdentifiedPatterns(
            @Parameter(description = "Analysis type filter")
            @RequestParam(required = false) String analysisType) {
        
        List<String> patterns = trendAnalysisService.identifyPatterns(Collections.emptyList());
        return ResponseEntity.ok(patterns);
    }

    // Dashboard Metrics Endpoints

    @PostMapping("/dashboard-metrics")
    @Operation(summary = "Update dashboard metrics", 
              description = "Updates real-time dashboard metrics")
    public CompletableFuture<ResponseEntity<DashboardMetrics>> updateDashboardMetrics(
            @Parameter(description = "Dashboard type", required = true)
            @RequestParam String dashboardType,
            @Parameter(description = "Metric category", required = true)
            @RequestParam String metricCategory,
            @Parameter(description = "Date for metrics", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        
        return analyticsService.updateDashboardMetrics(dashboardType, metricCategory, date)
            .thenApply(metrics -> ResponseEntity.ok(metrics))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard metrics", 
              description = "Retrieves dashboard metrics")
    public ResponseEntity<List<DashboardMetrics>> getDashboardMetrics(
            @Parameter(description = "Dashboard type filter")
            @RequestParam(required = false) String dashboardType,
            @Parameter(description = "Metric category filter")
            @RequestParam(required = false) String metricCategory) {
        
        List<DashboardMetrics> result = analyticsService.getDashboardMetrics(dashboardType, metricCategory);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/dashboard/realtime")
    @Operation(summary = "Get real-time dashboard data", 
              description = "Retrieves current real-time dashboard metrics")
    public ResponseEntity<Map<String, Object>> getRealTimeDashboard() {
        
        Map<String, Object> realTimeData = dataAggregationService.getRealTimeData();
        return ResponseEntity.ok(realTimeData);
    }

    @GetMapping("/dashboard/kpis")
    @Operation(summary = "Get key performance indicators", 
              description = "Retrieves current KPIs for dashboard")
    public ResponseEntity<Map<String, Object>> getKeyPerformanceIndicators() {
        
        Map<String, Object> kpis = dataAggregationService.getRealTimeData();
        return ResponseEntity.ok(kpis);
    }

    @GetMapping("/dashboard/health")
    @Operation(summary = "Get system health metrics", 
              description = "Retrieves system health and status metrics")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        
        Map<String, Object> performanceData = dataAggregationService.getPerformanceMetrics();
        return ResponseEntity.ok(performanceData);
    }

    // Report Generation Endpoints

    @PostMapping("/reports/executive")
    @Operation(summary = "Generate executive summary report", 
              description = "Creates an executive summary report")
    public ResponseEntity<Map<String, Object>> generateExecutiveReport(
            @Parameter(description = "Start date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Map<String, Object> report = reportGenerationService.generateExecutiveReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @PostMapping("/reports/operational")
    @Operation(summary = "Generate operational performance report", 
              description = "Creates an operational performance report")
    public ResponseEntity<Map<String, Object>> generateOperationalReport(
            @Parameter(description = "Start date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Map<String, Object> report = reportGenerationService.generateOperationalReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @PostMapping("/reports/trend")
    @Operation(summary = "Generate trend analysis report", 
              description = "Creates a trend analysis report")
    public ResponseEntity<Map<String, Object>> generateTrendReport(
            @Parameter(description = "Analysis type", required = true)
            @RequestParam String analysisType,
            @Parameter(description = "Start date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Map<String, Object> report = reportGenerationService.generateTrendReport(analysisType, startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @PostMapping("/reports/dashboard")
    @Operation(summary = "Generate dashboard metrics report", 
              description = "Creates a dashboard metrics report")
    public ResponseEntity<Map<String, Object>> generateDashboardReport(
            @Parameter(description = "Dashboard type", required = true)
            @RequestParam String dashboardType,
            @Parameter(description = "Date for report", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        
        Map<String, Object> report = reportGenerationService.generateDashboardReport(dashboardType, date);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/available")
    @Operation(summary = "Get available report types", 
              description = "Retrieves list of available report types")
    public ResponseEntity<Map<String, String>> getAvailableReportTypes() {
        
        Map<String, String> reportTypes = new HashMap<>();
        reportTypes.put("EXECUTIVE_SUMMARY", "High-level overview for executives");
        reportTypes.put("OPERATIONAL_PERFORMANCE", "Detailed operational metrics");
        reportTypes.put("TREND_ANALYSIS", "Pattern and trend analysis");
        reportTypes.put("DASHBOARD_METRICS", "Real-time dashboard data");
        
        return ResponseEntity.ok(reportTypes);
    }

    // Data Source Endpoints

    @GetMapping("/sources")
    @Operation(summary = "Get data sources", 
              description = "Retrieves available data sources")
    public ResponseEntity<Map<String, Object>> getDataSources() {
        
        Map<String, Object> sources = new HashMap<>();
        sources.put("alert-service", "Alert and incident data");
        sources.put("user-service", "User activity and engagement data");
        sources.put("system-metrics", "System performance and health metrics");
        sources.put("geographic-data", "Location and geographic analytics");
        
        return ResponseEntity.ok(sources);
    }

    @GetMapping("/geographic/distribution")
    @Operation(summary = "Get geographic distribution", 
              description = "Retrieves geographic distribution of alerts")
    public ResponseEntity<Map<String, Object>> getGeographicDistribution() {
        
        Map<String, Object> distribution = dataAggregationService.getGeographicDistribution();
        return ResponseEntity.ok(distribution);
    }

    // Health and Status Endpoints

    @GetMapping("/health")
    @Operation(summary = "Get analytics service health", 
              description = "Returns health status of analytics service")
    public ResponseEntity<Map<String, Object>> getHealth() {
        
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Analytics Service");
        health.put("timestamp", LocalDateTime.now());
        health.put("version", "1.0.0");
        
        return ResponseEntity.ok(health);
    }

    @GetMapping("/status")
    @Operation(summary = "Get analytics service status", 
              description = "Returns detailed status information")
    public ResponseEntity<Map<String, Object>> getStatus() {
        
        Map<String, Object> status = new HashMap<>();
        status.put("service", "Analytics Service");
        status.put("status", "RUNNING");
        status.put("uptime", "Running");
        status.put("lastUpdate", LocalDateTime.now());
        
        return ResponseEntity.ok(status);
    }

    // Summary Endpoints

    @GetMapping("/summary")
    @Operation(summary = "Get analytics summary", 
              description = "Returns a summary of available analytics")
    public ResponseEntity<Map<String, Object>> getAnalyticsSummary() {
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalDataPoints", "Available through data endpoints");
        summary.put("supportedAnalyses", Arrays.asList(
            "Pattern Recognition", "Anomaly Detection", "Trend Analysis", "Predictive Analytics"
        ));
        summary.put("reportTypes", Arrays.asList(
            "Executive Summary", "Operational Performance", "Trend Analysis", "Dashboard Metrics"
        ));
        summary.put("realTimeMetrics", true);
        summary.put("lastUpdated", LocalDateTime.now());
        
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/metrics/overview")
    @Operation(summary = "Get metrics overview", 
              description = "Returns overview of available metrics")
    public ResponseEntity<Map<String, Object>> getMetricsOverview() {
        
        Map<String, Object> overview = new HashMap<>();
        overview.put("alertMetrics", Arrays.asList(
            "Total Alerts", "Resolved Alerts", "Response Time", "Resolution Rate"
        ));
        overview.put("systemMetrics", Arrays.asList(
            "System Health", "Uptime", "Performance", "Resource Usage"
        ));
        overview.put("trendMetrics", Arrays.asList(
            "Patterns", "Anomalies", "Predictions", "Confidence Scores"
        ));
        overview.put("geographicMetrics", Arrays.asList(
            "Regional Distribution", "Hotspots", "Response Times by Region"
        ));
        
        return ResponseEntity.ok(overview);
    }
}