package com.safetyalert.common_feign_interface.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyDTO {

    private String id;

    @NotNull
    private EmergencyType type;

    @NotNull
    @Size(min = 1, max = 200)
    private String description;

    @NotNull
    private String location;

    private Double latitude;
    private Double longitude;

    @NotNull
    private String reportedBy;

    private List<String> emergencyContacts;

    private Instant reportedAt;
    private Instant acknowledgedAt;
    private Instant resolvedAt;

    private EmergencyStatus status;

    private Integer severity; // 1-10, 10 being most critical
    private Boolean requiresAmbulance;
    private Boolean requiresFireDepartment;
    private Boolean requiresPolice;

    private Map<String, Object> medicalInfo;
    private Map<String, Object> incidentDetails;

    private String responderId;
    private String supervisorId;

    private Integer estimatedResponseTime; // in minutes
    private String notes;

    public enum EmergencyType {
        SOS, FIRE, MEDICAL_EMERGENCY, CRIME, ACCIDENT, NATURAL_DISASTER, OTHER
    }

    public enum EmergencyStatus {
        ACTIVE, ACKNOWLEDGED, RESPONDING, RESOLVED, CANCELLED
    }
}