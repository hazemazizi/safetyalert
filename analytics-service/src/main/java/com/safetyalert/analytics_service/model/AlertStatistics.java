package com.safetyalert.analytics_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Alert Statistics entity for storing aggregated alert analytics.
 * 
 * This entity stores statistical data about alerts including
 * counts by type, status, location, and time periods.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Document(collection = "alert_statistics")
@CompoundIndexes({
    @CompoundIndex(name = "date_type_idx", def = "{'date': 1, 'alertType': 1}"),
    @CompoundIndex(name = "location_date_idx", def = "{'location.coordinates': '2dsphere', 'date': 1}"),
    @CompoundIndex(name = "status_date_idx", def = "{'alertStatus': 1, 'date': 1}")
})
public class AlertStatistics {

    @Id
    private String id;
    
    @Indexed
    private String alertType; // FIRE, MEDICAL, SECURITY, etc.
    
    @Indexed
    private String alertStatus; // PENDING, ACKNOWLEDGED, RESOLVED, etc.
    
    @Indexed
    private LocalDateTime date;
    
    private LocationData location;
    
    // Statistics
    private Integer totalAlerts;
    private Integer resolvedAlerts;
    private Integer pendingAlerts;
    private Integer escalatedAlerts;
    private Integer cancelledAlerts;
    
    // Response time statistics
    private Double averageResponseTimeMinutes;
    private Double medianResponseTimeMinutes;
    private Long minResponseTimeMinutes;
    private Long maxResponseTimeMinutes;
    
    // Severity statistics
    private Map<String, Integer> severityCounts;
    private Map<String, Double> severityPercentages;
    
    // Time-based statistics
    private Map<String, Integer> hourlyDistribution;
    private Map<String, Integer> dailyDistribution;
    private Map<String, Integer> monthlyDistribution;
    
    // Geographic statistics
    private Map<String, Integer> cityCounts;
    private Map<String, Integer> regionCounts;
    
    // Performance metrics
    private Double resolutionRate;
    private Double escalationRate;
    private Double cancellationRate;
    
    @Indexed
    private LocalDateTime createdAt;
    @Indexed
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String dataSource; // direct/aggregated
    private String aggregationPeriod; // HOUR, DAY, WEEK, MONTH, YEAR
    private String version;

    // Constructors
    public AlertStatistics() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.version = "1.0";
        this.dataSource = "aggregated";
    }

    public AlertStatistics(String alertType, LocalDateTime date, LocationData location) {
        this();
        this.alertType = alertType;
        this.date = date;
        this.location = location;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getAlertStatus() {
        return alertStatus;
    }

    public void setAlertStatus(String alertStatus) {
        this.alertStatus = alertStatus;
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

    public Integer getTotalAlerts() {
        return totalAlerts;
    }

    public void setTotalAlerts(Integer totalAlerts) {
        this.totalAlerts = totalAlerts;
    }

    public Integer getResolvedAlerts() {
        return resolvedAlerts;
    }

    public void setResolvedAlerts(Integer resolvedAlerts) {
        this.resolvedAlerts = resolvedAlerts;
    }

    public Integer getPendingAlerts() {
        return pendingAlerts;
    }

    public void setPendingAlerts(Integer pendingAlerts) {
        this.pendingAlerts = pendingAlerts;
    }

    public Integer getEscalatedAlerts() {
        return escalatedAlerts;
    }

    public void setEscalatedAlerts(Integer escalatedAlerts) {
        this.escalatedAlerts = escalatedAlerts;
    }

    public Integer getCancelledAlerts() {
        return cancelledAlerts;
    }

    public void setCancelledAlerts(Integer cancelledAlerts) {
        this.cancelledAlerts = cancelledAlerts;
    }

    public Double getAverageResponseTimeMinutes() {
        return averageResponseTimeMinutes;
    }

    public void setAverageResponseTimeMinutes(Double averageResponseTimeMinutes) {
        this.averageResponseTimeMinutes = averageResponseTimeMinutes;
    }

    public Double getMedianResponseTimeMinutes() {
        return medianResponseTimeMinutes;
    }

    public void setMedianResponseTimeMinutes(Double medianResponseTimeMinutes) {
        this.medianResponseTimeMinutes = medianResponseTimeMinutes;
    }

    public Long getMinResponseTimeMinutes() {
        return minResponseTimeMinutes;
    }

    public void setMinResponseTimeMinutes(Long minResponseTimeMinutes) {
        this.minResponseTimeMinutes = minResponseTimeMinutes;
    }

    public Long getMaxResponseTimeMinutes() {
        return maxResponseTimeMinutes;
    }

    public void setMaxResponseTimeMinutes(Long maxResponseTimeMinutes) {
        this.maxResponseTimeMinutes = maxResponseTimeMinutes;
    }

    public Map<String, Integer> getSeverityCounts() {
        return severityCounts;
    }

    public void setSeverityCounts(Map<String, Integer> severityCounts) {
        this.severityCounts = severityCounts;
    }

    public Map<String, Double> getSeverityPercentages() {
        return severityPercentages;
    }

    public void setSeverityPercentages(Map<String, Double> severityPercentages) {
        this.severityPercentages = severityPercentages;
    }

    public Map<String, Integer> getHourlyDistribution() {
        return hourlyDistribution;
    }

    public void setHourlyDistribution(Map<String, Integer> hourlyDistribution) {
        this.hourlyDistribution = hourlyDistribution;
    }

    public Map<String, Integer> getDailyDistribution() {
        return dailyDistribution;
    }

    public void setDailyDistribution(Map<String, Integer> dailyDistribution) {
        this.dailyDistribution = dailyDistribution;
    }

    public Map<String, Integer> getMonthlyDistribution() {
        return monthlyDistribution;
    }

    public void setMonthlyDistribution(Map<String, Integer> monthlyDistribution) {
        this.monthlyDistribution = monthlyDistribution;
    }

    public Map<String, Integer> getCityCounts() {
        return cityCounts;
    }

    public void setCityCounts(Map<String, Integer> cityCounts) {
        this.cityCounts = cityCounts;
    }

    public Map<String, Integer> getRegionCounts() {
        return regionCounts;
    }

    public void setRegionCounts(Map<String, Integer> regionCounts) {
        this.regionCounts = regionCounts;
    }

    public Double getResolutionRate() {
        return resolutionRate;
    }

    public void setResolutionRate(Double resolutionRate) {
        this.resolutionRate = resolutionRate;
    }

    public Double getEscalationRate() {
        return escalationRate;
    }

    public void setEscalationRate(Double escalationRate) {
        this.escalationRate = escalationRate;
    }

    public Double getCancellationRate() {
        return cancellationRate;
    }

    public void setCancellationRate(Double cancellationRate) {
        this.cancellationRate = cancellationRate;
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

    public String getAggregationPeriod() {
        return aggregationPeriod;
    }

    public void setAggregationPeriod(String aggregationPeriod) {
        this.aggregationPeriod = aggregationPeriod;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "AlertStatistics{" +
                "id='" + id + '\'' +
                ", alertType='" + alertType + '\'' +
                ", alertStatus='" + alertStatus + '\'' +
                ", date=" + date +
                ", totalAlerts=" + totalAlerts +
                ", resolvedAlerts=" + resolvedAlerts +
                ", averageResponseTimeMinutes=" + averageResponseTimeMinutes +
                ", resolutionRate=" + resolutionRate +
                '}';
    }
}