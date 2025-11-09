package com.safetyalert.common_feign_interface.feign;


import com.safetyalert.common_feign_interface.dto.AlertDTO;
import com.safetyalert.common_feign_interface.dto.EmergencyDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@FeignClient(name = "alert-service", path = "/alerts")
public interface AlertFeignClient {

    /**
     * Get alert by ID
     */
    @GetMapping("/{id}")
    ResponseEntity<AlertDTO> getAlertById(@PathVariable String id);

    /**
     * Get all alerts with pagination
     */
    @GetMapping
    ResponseEntity<List<AlertDTO>> getAllAlerts(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder);

    /**
     * Create new alert
     */
    @PostMapping
    ResponseEntity<AlertDTO> createAlert(@RequestBody AlertDTO alertDTO);

    /**
     * Update alert status
     */
    @PatchMapping("/{id}/status")
    ResponseEntity<AlertDTO> updateAlertStatus(
            @PathVariable String id,
            @RequestParam AlertDTO.AlertStatus status);

    /**
     * Get alerts by user
     */
    @GetMapping("/user/{userId}")
    ResponseEntity<List<AlertDTO>> getAlertsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer Integer);

    /**
     * Get alerts by location
     */
    @GetMapping("/location")
    ResponseEntity<List<AlertDTO>> getAlertsByLocation(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5.0") Double radius,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Get alerts by type
     */
    @GetMapping("/type/{type}")
    ResponseEntity<List<AlertDTO>> getAlertsByType(
            @PathVariable AlertDTO.AlertType type,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Get alerts by status
     */
    @GetMapping("/status/{status}")
    ResponseEntity<List<AlertDTO>> getAlertsByStatus(
            @PathVariable AlertDTO.AlertStatus status,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Search alerts
     */
    @GetMapping("/search")
    ResponseEntity<List<AlertDTO>> searchAlerts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Get active alerts
     */
    @GetMapping("/active")
    ResponseEntity<List<AlertDTO>> getActiveAlerts(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Get alerts within date range
     */
    @GetMapping("/date-range")
    ResponseEntity<List<AlertDTO>> getAlertsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Get alert statistics for a user
     */
    @GetMapping("/user/{userId}/stats")
    ResponseEntity<UserAlertStats> getUserAlertStats(@PathVariable String userId);

    /**
     * Escalate alert
     */
    @PostMapping("/{id}/escalate")
    ResponseEntity<AlertDTO> escalateAlert(
            @PathVariable String id,
            @RequestParam String reason);

    /**
     * Cancel alert
     */
    @PostMapping("/{id}/cancel")
    ResponseEntity<AlertDTO> cancelAlert(
            @PathVariable String id,
            @RequestParam String reason);

    /**
     * Add responder to alert
     */
    @PostMapping("/{id}/responders")
    ResponseEntity<AlertDTO> addResponder(
            @PathVariable String id,
            @RequestParam String responderId,
            @RequestParam String responderName);

    /**
     * Remove responder from alert
     */
    @DeleteMapping("/{id}/responders/{responderId}")
    ResponseEntity<AlertDTO> removeResponder(
            @PathVariable String id,
            @PathVariable String responderId);

    /**
     * Get alerts by proximity (for nearby alerts)
     */
    @GetMapping("/nearby")
    ResponseEntity<List<AlertDTO>> getNearbyAlerts(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10.0") Double radius,
            @RequestParam(defaultValue = "active") String status);

    /**
     * Bulk update alert status
     */
    @PostMapping("/bulk/status")
    ResponseEntity<List<AlertDTO>> bulkUpdateStatus(
            @RequestBody List<String> alertIds,
            @RequestParam AlertDTO.AlertStatus status);

    /**
     * Get alert count by type
     */
    @GetMapping("/count/by-type")
    ResponseEntity<Map<AlertDTO.AlertType, Long>> getAlertCountByType(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate);

    /**
     * Get alert count by status
     */
    @GetMapping("/count/by-status")
    ResponseEntity<Map<AlertDTO.AlertStatus, Long>> getAlertCountByStatus();

    /**
     * Emergency/SOS Endpoints
     */
    
    /**
     * Trigger SOS emergency
     */
    @PostMapping("/sos")
    ResponseEntity<EmergencyDTO> triggerSOS(@RequestBody EmergencyDTO emergencyDTO);

    /**
     * Get emergency by ID
     */
    @GetMapping("/sos/{id}")
    ResponseEntity<EmergencyDTO> getEmergencyById(@PathVariable String id);

    /**
     * Get all emergencies
     */
    @GetMapping("/sos")
    ResponseEntity<List<EmergencyDTO>> getAllEmergencies(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Update emergency status
     */
    @PatchMapping("/sos/{id}/status")
    ResponseEntity<EmergencyDTO> updateEmergencyStatus(
            @PathVariable String id,
            @RequestParam EmergencyDTO.EmergencyStatus status);

    /**
     * Get active emergencies
     */
    @GetMapping("/sos/active")
    ResponseEntity<List<EmergencyDTO>> getActiveEmergencies();

    /**
     * Get emergencies by type
     */
    @GetMapping("/sos/type/{type}")
    ResponseEntity<List<EmergencyDTO>> getEmergenciesByType(
            @PathVariable EmergencyDTO.EmergencyType type);

    /**
     * Get emergency statistics
     */
    @GetMapping("/sos/stats")
    ResponseEntity<EmergencyStats> getEmergencyStats();

    /**
     * Classes for statistics and responses
     */
    class UserAlertStats {
        public Integer totalAlerts;
        public Integer activeAlerts;
        public Integer resolvedAlerts;
        public Integer cancelledAlerts;
        public Map<AlertDTO.AlertType, Long> byType;
        public Double averageResponseTime;
        public Instant lastAlertAt;
    }

    class EmergencyStats {
        public Long totalEmergencies;
        public Long activeEmergencies;
        public Map<EmergencyDTO.EmergencyType, Long> byType;
        public Map<EmergencyDTO.EmergencyStatus, Long> byStatus;
        public Double averageResponseTime;
        public Long criticalEmergencies;
    }
}