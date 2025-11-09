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
 * Trend Analysis entity for storing trend analysis and insights.
 * 
 * This entity stores trend analysis data including pattern recognition,
 * anomaly detection, and predictive analytics.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Document(collection = "trend_analysis")
@CompoundIndexes({
    @CompoundIndex(name = "analysis_type_date_idx", def = "{'analysisType': 1, 'dateRange.start': 1}"),
    @CompoundIndex(name = "location_date_idx", def = "{'location.coordinates': '2dsphere', 'dateRange.start': 1}")
})
public class TrendAnalysis {

    @Id
    private String id;
    
    @Indexed
    private String analysisType; // PATTERN_RECOGNITION, ANOMALY_DETECTION, PREDICTIVE_ANALYSIS, SEASONAL_ANALYSIS
    
    @Indexed
    private String subject; // ALERT_TYPE, LOCATION, TIME_PERIOD, SEVERITY
    
    private DateRange dateRange;
    private LocationData location;
    
    // Trend data
    private List<TrendPoint> trendPoints;
    private List<String> identifiedPatterns;
    private List<String> anomalies;
    private List<String> predictions;
    
    // Statistical analysis
    private Map<String, Double> statistics; // mean, median, stdDev, correlation, etc.
    private Map<String, Object> insights;
    private Map<String, String> recommendations;
    
    // Confidence levels
    private Double patternConfidence;
    private Double anomalyConfidence;
    private Double predictionConfidence;
    
    // Impact analysis
    private String impactLevel; // LOW, MEDIUM, HIGH, CRITICAL
    private Map<String, Object> impactMetrics;
    private List<String> affectedAreas;
    
    // Analysis metadata
    @Indexed
    private LocalDateTime createdAt;
    @Indexed
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String analysisMethod; // MACHINE_LEARNING, STATISTICAL, RULE_BASED
    private String version;
    private String status; // PROCESSING, COMPLETED, FAILED
    private String dataSource; // alert-service, user-service, external
    
    private Map<String, Object> metadata;
    private List<String> tags;

    // Constructors
    public TrendAnalysis() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.version = "1.0";
        this.status = "PROCESSING";
        this.analysisMethod = "STATISTICAL";
    }

    public TrendAnalysis(String analysisType, String subject, DateRange dateRange) {
        this();
        this.analysisType = analysisType;
        this.subject = subject;
        this.dateRange = dateRange;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAnalysisType() {
        return analysisType;
    }

    public void setAnalysisType(String analysisType) {
        this.analysisType = analysisType;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public void setDateRange(DateRange dateRange) {
        this.dateRange = dateRange;
    }

    public LocationData getLocation() {
        return location;
    }

    public void setLocation(LocationData location) {
        this.location = location;
    }

    public List<TrendPoint> getTrendPoints() {
        return trendPoints;
    }

    public void setTrendPoints(List<TrendPoint> trendPoints) {
        this.trendPoints = trendPoints;
    }

    public List<String> getIdentifiedPatterns() {
        return identifiedPatterns;
    }

    public void setIdentifiedPatterns(List<String> identifiedPatterns) {
        this.identifiedPatterns = identifiedPatterns;
    }

    public List<String> getAnomalies() {
        return anomalies;
    }

    public void setAnomalies(List<String> anomalies) {
        this.anomalies = anomalies;
    }

    public List<String> getPredictions() {
        return predictions;
    }

    public void setPredictions(List<String> predictions) {
        this.predictions = predictions;
    }

    public Map<String, Double> getStatistics() {
        return statistics;
    }

    public void setStatistics(Map<String, Double> statistics) {
        this.statistics = statistics;
    }

    public Map<String, Object> getInsights() {
        return insights;
    }

    public void setInsights(Map<String, Object> insights) {
        this.insights = insights;
    }

    public Map<String, String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(Map<String, String> recommendations) {
        this.recommendations = recommendations;
    }

    public Double getPatternConfidence() {
        return patternConfidence;
    }

    public void setPatternConfidence(Double patternConfidence) {
        this.patternConfidence = patternConfidence;
    }

    public Double getAnomalyConfidence() {
        return anomalyConfidence;
    }

    public void setAnomalyConfidence(Double anomalyConfidence) {
        this.anomalyConfidence = anomalyConfidence;
    }

    public Double getPredictionConfidence() {
        return predictionConfidence;
    }

    public void setPredictionConfidence(Double predictionConfidence) {
        this.predictionConfidence = predictionConfidence;
    }

    public String getImpactLevel() {
        return impactLevel;
    }

    public void setImpactLevel(String impactLevel) {
        this.impactLevel = impactLevel;
    }

    public Map<String, Object> getImpactMetrics() {
        return impactMetrics;
    }

    public void setImpactMetrics(Map<String, Object> impactMetrics) {
        this.impactMetrics = impactMetrics;
    }

    public List<String> getAffectedAreas() {
        return affectedAreas;
    }

    public void setAffectedAreas(List<String> affectedAreas) {
        this.affectedAreas = affectedAreas;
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

    public String getAnalysisMethod() {
        return analysisMethod;
    }

    public void setAnalysisMethod(String analysisMethod) {
        this.analysisMethod = analysisMethod;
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

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    @Override
    public String toString() {
        return "TrendAnalysis{" +
                "id='" + id + '\'' +
                ", analysisType='" + analysisType + '\'' +
                ", subject='" + subject + '\'' +
                ", dateRange=" + dateRange +
                ", impactLevel='" + impactLevel + '\'' +
                ", patternConfidence=" + patternConfidence +
                ", status='" + status + '\'' +
                '}';
    }

    /**
     * Date range for analysis periods
     */
    public static class DateRange {
        private LocalDateTime start;
        private LocalDateTime end;
        private String periodType; // HOUR, DAY, WEEK, MONTH, YEAR

        public DateRange() {}

        public DateRange(LocalDateTime start, LocalDateTime end, String periodType) {
            this.start = start;
            this.end = end;
            this.periodType = periodType;
        }

        public LocalDateTime getStart() { return start; }
        public void setStart(LocalDateTime start) { this.start = start; }
        public LocalDateTime getEnd() { return end; }
        public void setEnd(LocalDateTime end) { this.end = end; }
        public String getPeriodType() { return periodType; }
        public void setPeriodType(String periodType) { this.periodType = periodType; }
    }

    /**
     * Individual trend data point
     */
    public static class TrendPoint {
        private LocalDateTime timestamp;
        private Double value;
        private String category;
        private Map<String, Object> attributes;

        public TrendPoint() {}

        public TrendPoint(LocalDateTime timestamp, Double value, String category) {
            this.timestamp = timestamp;
            this.value = value;
            this.category = category;
        }

        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        public Double getValue() { return value; }
        public void setValue(Double value) { this.value = value; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public Map<String, Object> getAttributes() { return attributes; }
        public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }
    }
}