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
public class AlertDTO {

    private String id;

    @NotNull
    @Size(min = 1, max = 100)
    private String title;

    @NotNull
    @Size(min = 1, max = 500)
    private String description;

    @NotNull
    private AlertType type;

    private AlertStatus status;

    @NotNull
    private String location;

    private Double latitude;
    private Double longitude;

    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;

    private Integer priority; // 1-5, 5 being highest
    private List<String> tags;

    private Map<String, Object> metadata;

    private Integer responseTime; // in minutes
    private String resolution;

    // Response tracking
    private Integer responderCount;
    private Integer witnessCount;
    private Boolean isEscalated;

    public enum AlertType {
        FIRE, MEDICAL, SECURITY, ENVIRONMENTAL, INFRASTRUCTURE, OTHER
    }

    public enum AlertStatus {
        REPORTED, ACKNOWLEDGED, IN_PROGRESS, RESOLVED, CANCELLED, ESCALATED
    }
}