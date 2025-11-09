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
 * Analytics Data entity for storing aggregated analytics information.
 * 
 * This entity represents aggregated data from various sources including
 * alerts, incidents, and user activities.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Document(collection = "analytics_data")
@CompoundIndexes({
    @CompoundIndex(name = "date_range_idx", def = "{'date': 1, 'dataType': 1}"),
    @CompoundIndex(name = "location_date_idx", def = "{'location.coordinates': '2dsphere', 'date': 1}")
})
public class AnalyticsData {

    @Id
    private String id;
    
    @Indexed
    private String dataType; // ALERT_COUNT, INCIDENT_ANALYSIS, LOCATION_ANALYSIS, etc.
    
    @Indexed
    private LocalDateTime date;
    
    private LocationData location;
    private Map<String, Object> metrics;
    private Map<String, Integer> counts;
    private List<String> tags;
    private String description;
    private String source; // alert-service, user-service, etc.
    private String dataSource; // direct/aggregated/computed
    
    @Indexed
    private LocalDateTime createdAt;
    
    @Indexed
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String version;
    private String status; // ACTIVE, ARCHIVED, PROCESSING
    private Map<String, Object> metadata;

    // Constructors
    public AnalyticsData() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = "ACTIVE";
        this.version = "1.0";
    }

    public AnalyticsData(String dataType, LocalDateTime date, LocationData location, 
                        Map<String, Object> metrics, String source) {
        this();
        this.dataType = dataType;
        this.date = date;
        this.location = location;
        this.metrics = metrics;
        this.source = source;
        this.dataSource = "aggregated";
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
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

    public Map<String, Object> getMetrics() {
        return metrics;
    }

    public void setMetrics(Map<String, Object> metrics) {
        this.metrics = metrics;
    }

    public Map<String, Integer> getCounts() {
        return counts;
    }

    public void setCounts(Map<String, Integer> counts) {
        this.counts = counts;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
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

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    @Override
    public String toString() {
        return "AnalyticsData{" +
                "id='" + id + '\'' +
                ", dataType='" + dataType + '\'' +
                ", date=" + date +
                ", location=" + location +
                ", metrics=" + metrics +
                ", source='" + source + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    /**
     * Enum for different data types
     */
    public enum DataType {
        ALERT_COUNT("ALERT_COUNT"),
        INCIDENT_ANALYSIS("INCIDENT_ANALYSIS"),
        LOCATION_ANALYSIS("LOCATION_ANALYSIS"),
        TREND_ANALYSIS("TREND_ANALYSIS"),
        DASHBOARD_METRICS("DASHBOARD_METRICS"),
        HOURLY_STATS("HOURLY_STATS"),
        DAILY_STATS("DAILY_STATS"),
        WEEKLY_STATS("WEEKLY_STATS"),
        MONTHLY_STATS("MONTHLY_STATS"),
        YEARLY_STATS("YEARLY_STATS");

        private final String value;

        DataType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}