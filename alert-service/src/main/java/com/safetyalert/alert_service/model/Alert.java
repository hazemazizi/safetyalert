package com.safetyalert.alert_service.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Alert entity for safety incident management.
 * 
 * Represents different types of safety incidents including:
 * - Fire emergencies
 * - Medical emergencies
 * - Security threats
 * - Natural disasters
 * - Accidents
 * - General threats
 * 
 * @author MiniMax Agent
 */
@Document(collection = "alerts")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Alert {

    @Id
    @JsonProperty("id")
    private String id;

    @NotBlank(message = "Alert type is required")
    @Size(max = 50, message = "Alert type must not exceed 50 characters")
    @JsonProperty("type")
    private String type; // FIRE, MEDICAL, SECURITY, NATURAL_DISASTER, ACCIDENT, THREAT

    @NotBlank(message = "Alert status is required")
    @Size(max = 20, message = "Alert status must not exceed 20 characters")
    @JsonProperty("status")
    private String status; // PENDING, ACKNOWLEDGED, IN_PROGRESS, RESOLVED, CANCELLED

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @JsonProperty("description")
    private String description;

    @NotNull(message = "User ID is required")
    @JsonProperty("userId")
    private String userId;

    @JsonProperty("location")
    private Location location;

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @JsonProperty("latitude")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @JsonProperty("longitude")
    private Double longitude;

    @JsonProperty("address")
    private String address;

    @JsonProperty("priority")
    private String priority; // LOW, MEDIUM, HIGH, CRITICAL

    @DecimalMin(value = "0.0", message = "Confidence score must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "Confidence score must be between 0 and 1")
    @JsonProperty("confidenceScore")
    private Double confidenceScore;

    @JsonProperty("mediaUrls")
    private List<String> mediaUrls;

    @JsonProperty("tags")
    private List<String> tags;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    @JsonProperty("assignedTo")
    private String assignedTo; // Emergency responder ID

    @JsonProperty("responders")
    private List<String> responders;

    @JsonProperty("acknowledgedBy")
    private String acknowledgedBy;

    @JsonProperty("acknowledgedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime acknowledgedAt;

    @JsonProperty("resolvedBy")
    private String resolvedBy;

    @JsonProperty("resolvedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime resolvedAt;

    @JsonProperty("resolutionNotes")
    @Size(max = 2000, message = "Resolution notes must not exceed 2000 characters")
    private String resolutionNotes;

    @JsonProperty("isActive")
    private Boolean isActive = true;

    @JsonProperty("isSystemGenerated")
    private Boolean isSystemGenerated = false;

    @JsonProperty("source")
    private String source; // MOBILE_APP, WEB, API, SENSOR, EMERGENCY_BUTTON

    @JsonProperty("affectedRadius")
    private Double affectedRadius; // meters

    @JsonProperty("estimatedDuration")
    private Integer estimatedDuration; // minutes

    @JsonProperty("customFields")
    private Map<String, Object> customFields;

    // Audit fields
    @CreatedDate
    @JsonProperty("createdAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @JsonProperty("updatedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime updatedAt;

    // Default constructor
    public Alert() {
        this.id = UUID.randomUUID().toString();
        this.isActive = true;
        this.isSystemGenerated = false;
    }

    // Parameterized constructor
    public Alert(String type, String status, String description, String userId, Double latitude, Double longitude) {
        this();
        this.type = type;
        this.status = status;
        this.description = description;
        this.userId = userId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public List<String> getMediaUrls() {
        return mediaUrls;
    }

    public void setMediaUrls(List<String> mediaUrls) {
        this.mediaUrls = mediaUrls;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public List<String> getResponders() {
        return responders;
    }

    public void setResponders(List<String> responders) {
        this.responders = responders;
    }

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public void setAcknowledgedBy(String acknowledgedBy) {
        this.acknowledgedBy = acknowledgedBy;
    }

    public LocalDateTime getAcknowledgedAt() {
        return acknowledgedAt;
    }

    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) {
        this.acknowledgedAt = acknowledgedAt;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(String resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsSystemGenerated() {
        return isSystemGenerated;
    }

    public void setIsSystemGenerated(Boolean isSystemGenerated) {
        this.isSystemGenerated = isSystemGenerated;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Double getAffectedRadius() {
        return affectedRadius;
    }

    public void setAffectedRadius(Double affectedRadius) {
        this.affectedRadius = affectedRadius;
    }

    public Integer getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(Integer estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public Map<String, Object> getCustomFields() {
        return customFields;
    }

    public void setCustomFields(Map<String, Object> customFields) {
        this.customFields = customFields;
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

    // Utility methods
    @JsonIgnore
    public boolean isResolved() {
        return "RESOLVED".equals(this.status);
    }

    @JsonIgnore
    public boolean isActive() {
        return this.isActive != null && this.isActive;
    }

    @JsonIgnore
    public boolean isAcknowledged() {
        return this.acknowledgedAt != null;
    }

    @JsonIgnore
    public boolean isCritical() {
        return "CRITICAL".equals(this.priority);
    }

    /**
     * Calculate age of the alert in minutes.
     */
    @JsonIgnore
    public long getAgeInMinutes() {
        if (this.createdAt == null) {
            return 0L;
        }
        return java.time.Duration.between(this.createdAt, LocalDateTime.now()).toMinutes();
    }

    @Override
    public String toString() {
        return "Alert{" +
                "id='" + id + '\'' +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                ", userId='" + userId + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", priority='" + priority + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}