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
 * Emergency entity for SOS and emergency signal management.
 * 
 * Represents emergency situations including:
 * - SOS button activations
 * - Fire emergencies
 * - Medical emergencies
 * - Security threats
 * - Accidents
 * 
 * @author MiniMax Agent
 */
@Document(collection = "emergencies")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Emergency {

    @Id
    @JsonProperty("id")
    private String id;

    @NotBlank(message = "Emergency type is required")
    @Size(max = 50, message = "Emergency type must not exceed 50 characters")
    @JsonProperty("type")
    private String type; // SOS, FIRE, MEDICAL, SECURITY, ACCIDENT

    @NotBlank(message = "Emergency status is required")
    @Size(max = 20, message = "Emergency status must not exceed 20 characters")
    @JsonProperty("status")
    private String status; // ACTIVE, DISPATCHED, RESPONDED, RESOLVED, CANCELLED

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
    private String priority; // LOW, MEDIUM, HIGH, CRITICAL, URGENT

    @JsonProperty("severity")
    private String severity; // MINOR, MODERATE, SEVERE, CRITICAL

    @JsonProperty("description")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @JsonProperty("isSystemGenerated")
    private Boolean isSystemGenerated = false;

    @JsonProperty("source")
    private String source; // MOBILE_APP, EMERGENCY_BUTTON, API, AUTOMATED

    @JsonProperty("sosType")
    private String sosType; // BUTTON_PRESS, VOICE_COMMAND, AUTOMATIC, FALL_DETECTION

    @JsonProperty("escalatedTo")
    private String escalatedTo; // Authority or service that received escalation

    @JsonProperty("escalationLevel")
    private Integer escalationLevel; // 0 = initial, 1 = first escalation, 2 = authorities

    @JsonProperty("assignedResponder")
    private String assignedResponder;

    @JsonProperty("responders")
    private List<String> responders;

    @JsonProperty("acknowledgedBy")
    private String acknowledgedBy;

    @JsonProperty("acknowledgedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime acknowledgedAt;

    @JsonProperty("dispatchedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dispatchedAt;

    @JsonProperty("respondedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime respondedAt;

    @JsonProperty("resolvedBy")
    private String resolvedBy;

    @JsonProperty("resolvedAt")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime resolvedAt;

    @JsonProperty("resolutionNotes")
    @Size(max = 2000, message = "Resolution notes must not exceed 2000 characters")
    private String resolutionNotes;

    @JsonProperty("medicalInfo")
    private MedicalInfo medicalInfo;

    @JsonProperty("contactInfo")
    private EmergencyContactInfo contactInfo;

    @JsonProperty("incidentDetails")
    private IncidentDetails incidentDetails;

    @JsonProperty("mediaUrls")
    private List<String> mediaUrls;

    @JsonProperty("tags")
    private List<String> tags;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    @JsonProperty("isActive")
    private Boolean isActive = true;

    @JsonProperty("estimatedResponseTime")
    private Integer estimatedResponseTime; // minutes

    @JsonProperty("actualResponseTime")
    private Integer actualResponseTime; // minutes

    @JsonProperty("customFields")
    private Map<String, Object> customFields;

    @JsonProperty("isMockEmergency")
    private Boolean isMockEmergency = false;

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
    public Emergency() {
        this.id = UUID.randomUUID().toString();
        this.isActive = true;
        this.isSystemGenerated = false;
        this.isMockEmergency = false;
        this.escalationLevel = 0;
    }

    // Parameterized constructor
    public Emergency(String type, String userId, Double latitude, Double longitude) {
        this();
        this.type = type;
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

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getSosType() {
        return sosType;
    }

    public void setSosType(String sosType) {
        this.sosType = sosType;
    }

    public String getEscalatedTo() {
        return escalatedTo;
    }

    public void setEscalatedTo(String escalatedTo) {
        this.escalatedTo = escalatedTo;
    }

    public Integer getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public String getAssignedResponder() {
        return assignedResponder;
    }

    public void setAssignedResponder(String assignedResponder) {
        this.assignedResponder = assignedResponder;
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

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public void setDispatchedAt(LocalDateTime dispatchedAt) {
        this.dispatchedAt = dispatchedAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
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

    public MedicalInfo getMedicalInfo() {
        return medicalInfo;
    }

    public void setMedicalInfo(MedicalInfo medicalInfo) {
        this.medicalInfo = medicalInfo;
    }

    public EmergencyContactInfo getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(EmergencyContactInfo contactInfo) {
        this.contactInfo = contactInfo;
    }

    public IncidentDetails getIncidentDetails() {
        return incidentDetails;
    }

    public void setIncidentDetails(IncidentDetails incidentDetails) {
        this.incidentDetails = incidentDetails;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getEstimatedResponseTime() {
        return estimatedResponseTime;
    }

    public void setEstimatedResponseTime(Integer estimatedResponseTime) {
        this.estimatedResponseTime = estimatedResponseTime;
    }

    public Integer getActualResponseTime() {
        return actualResponseTime;
    }

    public void setActualResponseTime(Integer actualResponseTime) {
        this.actualResponseTime = actualResponseTime;
    }

    public Map<String, Object> getCustomFields() {
        return customFields;
    }

    public void setCustomFields(Map<String, Object> customFields) {
        this.customFields = customFields;
    }

    public Boolean getIsMockEmergency() {
        return isMockEmergency;
    }

    public void setIsMockEmergency(Boolean isMockEmergency) {
        this.isMockEmergency = isMockEmergency;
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
    public boolean isDispatched() {
        return this.dispatchedAt != null;
    }

    @JsonIgnore
    public boolean isResponded() {
        return this.respondedAt != null;
    }

    @JsonIgnore
    public boolean isSOS() {
        return "SOS".equals(this.type);
    }

    @JsonIgnore
    public boolean isUrgent() {
        return "URGENT".equals(this.priority) || "CRITICAL".equals(this.priority);
    }

    @JsonIgnore
    public boolean needsEscalation() {
        return this.escalationLevel < 2; // Max escalation to authorities
    }

    /**
     * Calculate age of the emergency in minutes.
     */
    @JsonIgnore
    public long getAgeInMinutes() {
        if (this.createdAt == null) {
            return 0L;
        }
        return java.time.Duration.between(this.createdAt, LocalDateTime.now()).toMinutes();
    }

    /**
     * Calculate response time in minutes.
     */
    @JsonIgnore
    public long getResponseTimeInMinutes() {
        if (this.respondedAt == null || this.createdAt == null) {
            return null;
        }
        return java.time.Duration.between(this.createdAt, this.respondedAt).toMinutes();
    }

    @Override
    public String toString() {
        return "Emergency{" +
                "id='" + id + '\'' +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                ", userId='" + userId + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", priority='" + priority + '\'' +
                ", isActive=" + isActive +
                ", escalationLevel=" + escalationLevel +
                ", createdAt=" + createdAt +
                '}';
    }
}