package com.safetyalert.analytics_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Dashboard Metrics entity for storing dashboard-specific KPIs and metrics.
 * 
 * This entity stores pre-calculated metrics and KPIs for real-time
 * dashboard displays and performance monitoring.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Document(collection = "dashboard_metrics")
@CompoundIndexes({
    @CompoundIndex(name = "dashboard_date_idx", def = "{'dashboardType': 1, 'date': 1}"),
    @CompoundIndex(name = "location_date_idx", def = "{'location.coordinates': '2dsphere', 'date': 1}")
})
public class DashboardMetrics {

    @Id
    private String id;
    
    @Indexed
    private String dashboardType; // REAL_TIME, OPERATIONAL, EXECUTIVE, PERFORMANCE
    
    @Indexed
    private String metricCategory; // ALERTS, RESPONSE_TIME, RESOURCE_UTILIZATION, LOCATION_ANALYSIS
    
    @Indexed
    private LocalDateTime date;
    
    private LocationData location;
    
    // Key Performance Indicators
    private Map<String, Object> kpis;
    
    // Alert metrics
    private Integer totalAlerts;
    private Integer activeAlerts;
    private Integer resolvedAlerts;
    private Integer escalatedAlerts;
    private Double alertResolutionRate;
    private Double averageResponseTime;
    private Map<String, Integer> alertsByType;
    private Map<String, Integer> alertsByStatus;
    
    // Geographic metrics
    private Integer alertsByLocation;
    private Map<String, Double> geographicDistribution;
    private String hotspotLocation;
    private Double riskScore;
    
    // Time-based metrics
    private Map<String, Integer> alertsByHour;
    private Map<String, Integer> alertsByDay;
    private Map<String, Integer> alertsByMonth;
    private Double peakHourAlerts;
    private String peakTime;
    
    // Performance metrics
    private Double systemUptime;
    private Integer systemHealthScore;
    private Map<String, Double> servicePerformance;
    private Map<String, Object> resourceMetrics;
    
    // Trend indicators
    private Double alertTrendChange; // percentage change
    private String trendDirection; // INCREASING, DECREASING, STABLE
    private List<String> trendInsights;
    
    // Real-time metrics
    private Integer activeUsers;
    private Integer concurrentAlerts;
    private Double systemLoad;
    private String systemStatus; // HEALTHY, WARNING, CRITICAL
    
    // Comparison metrics
    private Map<String, Object> periodComparison; // vs previous period
    private Map<String, Object> targetComparison; // vs targets/goals
    
    // Alert and incident summaries
    private List<String> topAlertTypes;
    private List<String> topLocations;
    private List<String> recentIncidents;
    private Map<String, String> summaryStatistics;
    
    @Indexed
    private LocalDateTime createdAt;
    @Indexed
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String dataSource;
    private String aggregationLevel; // GLOBAL, REGIONAL, LOCAL
    private String refreshInterval; // REAL_TIME, HOURLY, DAILY
    private String version;

    // Constructors
    public DashboardMetrics() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.version = "1.0";
        this.dataSource = "aggregated";
        this.refreshInterval = "REAL_TIME";
        this.systemStatus = "HEALTHY";
    }

    public DashboardMetrics(String dashboardType, String metricCategory, LocalDateTime date) {
        this();
        this.dashboardType = dashboardType;
        this.metricCategory = metricCategory;
        this.date = date;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDashboardType() {
        return dashboardType;
    }

    public void setDashboardType(String dashboardType) {
        this.dashboardType = dashboardType;
    }

    public String getMetricCategory() {
        return metricCategory;
    }

    public void setMetricCategory(String metricCategory) {
        this.metricCategory = metricCategory;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public LocationData getLocation() {
        return location;
    }

    public void setLocation(LocationData location) {
        this.location = location;
    }

    public Map<String, Object> getKpis() {
        return kpis;
    }

    public void setKpis(Map<String, Object> kpis) {
        this.kpis = kpis;
    }

    public Integer getTotalAlerts() {
        return totalAlerts;
    }

    public void setTotalAlerts(Integer totalAlerts) {
        this.totalAlerts = totalAlerts;
    }

    public Integer getActiveAlerts() {
        return activeAlerts;
    }

    public void setActiveAlerts(Integer activeAlerts) {
        this.activeAlerts = activeAlerts;
    }

    public Integer getResolvedAlerts() {
        return resolvedAlerts;
    }

    public void setResolvedAlerts(Integer resolvedAlerts) {
        this.resolvedAlerts = resolvedAlerts;
    }

    public Integer getEscalatedAlerts() {
        return escalatedAlerts;
    }

    public void setEscalatedAlerts(Integer escalatedAlerts) {
        this.escalatedAlerts = escalatedAlerts;
    }

    public Double getAlertResolutionRate() {
        return alertResolutionRate;
    }

    public void setAlertResolutionRate(Double alertResolutionRate) {
        this.alertResolutionRate = alertResolutionRate;
    }

    public Double getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public Map<String, Integer> getAlertsByType() {
        return alertsByType;
    }

    public void setAlertsByType(Map<String, Integer> alertsByType) {
        this.alertsByType = alertsByType;
    }

    public Map<String, Integer> getAlertsByStatus() {
        return alertsByStatus;
    }

    public void setAlertsByStatus(Map<String, Integer> alertsByStatus) {
        this.alertsByStatus = alertsByStatus;
    }

    public Integer getAlertsByLocation() {
        return alertsByLocation;
    }

    public void setAlertsByLocation(Integer alertsByLocation) {
        this.alertsByLocation = alertsByLocation;
    }

    public Map<String, Double> getGeographicDistribution() {
        return geographicDistribution;
    }

    public void setGeographicDistribution(Map<String, Double> geographicDistribution) {
        this.geographicDistribution = geographicDistribution;
    }

    public String getHotspotLocation() {
        return hotspotLocation;
    }

    public void setHotspotLocation(String hotspotLocation) {
        this.hotspotLocation = hotspotLocation;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public Map<String, Integer> getAlertsByHour() {
        return alertsByHour;
    }

    public void setAlertsByHour(Map<String, Integer> alertsByHour) {
        this.alertsByHour = alertsByHour;
    }

    public Map<String, Integer> getAlertsByDay() {
        return alertsByDay;
    }

    public void setAlertsByDay(Map<String, Integer> alertsByDay) {
        this.alertsByDay = alertsByDay;
    }

    public Map<String, Integer> getAlertsByMonth() {
        return alertsByMonth;
    }

    public void setAlertsByMonth(Map<String, Integer> alertsByMonth) {
        this.alertsByMonth = alertsByMonth;
    }

    public Double getPeakHourAlerts() {
        return peakHourAlerts;
    }

    public void setPeakHourAlerts(Double peakHourAlerts) {
        this.peakHourAlerts = peakHourAlerts;
    }

    public String getPeakTime() {
        return peakTime;
    }

    public void setPeakTime(String peakTime) {
        this.peakTime = peakTime;
    }

    public Double getSystemUptime() {
        return systemUptime;
    }

    public void setSystemUptime(Double systemUptime) {
        this.systemUptime = systemUptime;
    }

    public Integer getSystemHealthScore() {
        return systemHealthScore;
    }

    public void setSystemHealthScore(Integer systemHealthScore) {
        this.systemHealthScore = systemHealthScore;
    }

    public Map<String, Double> getServicePerformance() {
        return servicePerformance;
    }

    public void setServicePerformance(Map<String, Double> servicePerformance) {
        this.servicePerformance = servicePerformance;
    }

    public Map<String, Object> getResourceMetrics() {
        return resourceMetrics;
    }

    public void setResourceMetrics(Map<String, Object> resourceMetrics) {
        this.resourceMetrics = resourceMetrics;
    }

    public Double getAlertTrendChange() {
        return alertTrendChange;
    }

    public void setAlertTrendChange(Double alertTrendChange) {
        this.alertTrendChange = alertTrendChange;
    }

    public String getTrendDirection() {
        return trendDirection;
    }

    public void setTrendDirection(String trendDirection) {
        this.trendDirection = trendDirection;
    }

    public List<String> getTrendInsights() {
        return trendInsights;
    }

    public void setTrendInsights(List<String> trendInsights) {
        this.trendInsights = trendInsights;
    }

    public Integer getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }

    public Integer getConcurrentAlerts() {
        return concurrentAlerts;
    }

    public void setConcurrentAlerts(Integer concurrentAlerts) {
        this.concurrentAlerts = concurrentAlerts;
    }

    public Double getSystemLoad() {
        return systemLoad;
    }

    public void setSystemLoad(Double systemLoad) {
        this.systemLoad = systemLoad;
    }

    public String getSystemStatus() {
        return systemStatus;
    }

    public void setSystemStatus(String systemStatus) {
        this.systemStatus = systemStatus;
    }

    public Map<String, Object> getPeriodComparison() {
        return periodComparison;
    }

    public void setPeriodComparison(Map<String, Object> periodComparison) {
        this.periodComparison = periodComparison;
    }

    public Map<String, Object> getTargetComparison() {
        return targetComparison;
    }

    public void setTargetComparison(Map<String, Object> targetComparison) {
        this.targetComparison = targetComparison;
    }

    public List<String> getTopAlertTypes() {
        return topAlertTypes;
    }

    public void setTopAlertTypes(List<String> topAlertTypes) {
        this.topAlertTypes = topAlertTypes;
    }

    public List<String> getTopLocations() {
        return topLocations;
    }

    public void setTopLocations(List<String> topLocations) {
        this.topLocations = topLocations;
    }

    public List<String> getRecentIncidents() {
        return recentIncidents;
    }

    public void setRecentIncidents(List<String> recentIncidents) {
        this.recentIncidents = recentIncidents;
    }

    public Map<String, String> getSummaryStatistics() {
        return summaryStatistics;
    }

    public void setSummaryStatistics(Map<String, String> summaryStatistics) {
        this.summaryStatistics = summaryStatistics;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getAggregationLevel() {
        return aggregationLevel;
    }

    public void setAggregationLevel(String aggregationLevel) {
        this.aggregationLevel = aggregationLevel;
    }

    public String getRefreshInterval() {
        return refreshInterval;
    }

    public void setRefreshInterval(String refreshInterval) {
        this.refreshInterval = refreshInterval;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "DashboardMetrics{" +
                "id='" + id + '\'' +
                ", dashboardType='" + dashboardType + '\'' +
                ", metricCategory='" + metricCategory + '\'' +
                ", date=" + date +
                ", totalAlerts=" + totalAlerts +
                ", activeAlerts=" + activeAlerts +
                ", systemStatus='" + systemStatus + '\'' +
                ", trendDirection='" + trendDirection + '\'' +
                '}';
    }

    /**
     * Check if the dashboard metrics indicate critical conditions
     */
    public boolean isCritical() {
        return "CRITICAL".equals(systemStatus) || 
               (riskScore != null && riskScore > 0.8) ||
               (activeAlerts != null && activeAlerts > 100);
    }

    /**
     * Get the health status description
     */
    public String getHealthStatusDescription() {
        if (isCritical()) return "System requires immediate attention";
        if ("WARNING".equals(systemStatus)) return "System performance degraded";
        if (systemHealthScore != null && systemHealthScore < 70) return "System health below optimal";
        return "System operating normally";
    }
}