package com.safetyalert.alert_service.controller;


import com.safetyalert.alert_service.model.Alert;
import com.safetyalert.alert_service.service.AlertService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST controller for alert management endpoints.
 *
 * Provides HTTP endpoints for:
 * - Creating and managing safety alerts
 * - Searching and filtering alerts
 * - Real-time alert status updates
 * - Geographic location-based queries
 *
 * @author MiniMax Agent
 */
@RestController
@RequestMapping("/api/alerts")
@Tag(name = "Alert Management", description = "APIs for managing safety alerts")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AlertController {

    private static final Logger logger = LoggerFactory.getLogger(AlertController.class);
    private final AlertService alertService;

    @Autowired
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Create a new alert.
     */
    @PostMapping
    @Operation(
        summary = "Create Alert",
        description = "Create a new safety alert with location and description"
    )
    public ResponseEntity<ApiResponse<Alert>> createAlert(
            @Valid @RequestBody AlertDTO alertDTO,
            @Parameter(description = "User ID creating the alert", required = true)
            @RequestHeader("X-User-Id") String userId) {
        
        logger.info("Creating alert request from user: {}", userId);
        ApiResponse<Alert> response = alertService.createAlert(alertDTO, userId);
        
        if (response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Get alert by ID.
     */
    @GetMapping("/{alertId}")
    @Operation(
        summary = "Get Alert",
        description = "Retrieve a specific alert by its ID"
    )
    public ResponseEntity<ApiResponse<Alert>> getAlertById(
            @Parameter(description = "Alert ID", required = true)
            @PathVariable String alertId) {
        
        logger.debug("Getting alert: {}", alertId);
        ApiResponse<Alert> response = alertService.getAlertById(alertId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * Update an existing alert.
     */
    @PutMapping("/{alertId}")
    @Operation(
        summary = "Update Alert",
        description = "Update an existing alert's information"
    )
    public ResponseEntity<ApiResponse<Alert>> updateAlert(
            @Parameter(description = "Alert ID", required = true)
            @PathVariable String alertId,
            @Valid @RequestBody AlertDTO alertDTO,
            @Parameter(description = "User ID updating the alert", required = true)
            @RequestHeader("X-User-Id") String userId) {
        
        logger.info("Updating alert: {} by user: {}", alertId, userId);
        ApiResponse<Alert> response = alertService.updateAlert(alertId, alertDTO, userId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Delete an alert (soft delete).
     */
    @DeleteMapping("/{alertId}")
    @Operation(
        summary = "Delete Alert",
        description = "Delete an alert (soft delete)"
    )
    public ResponseEntity<ApiResponse<Void>> deleteAlert(
            @Parameter(description = "Alert ID", required = true)
            @PathVariable String alertId,
            @Parameter(description = "User ID deleting the alert", required = true)
            @RequestHeader("X-User-Id") String userId) {
        
        logger.info("Deleting alert: {} by user: {}", alertId, userId);
        ApiResponse<Void> response = alertService.deleteAlert(alertId, userId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Get all alerts with pagination.
     */
    @GetMapping
    @Operation(
        summary = "Get All Alerts",
        description = "Retrieve all alerts with pagination"
    )
    public ResponseEntity<PaginatedResponse<Alert>> getAllAlerts(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction")
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        logger.debug("Getting all alerts: page={}, size={}", page, size);
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        PaginatedResponse<Alert> response = alertService.getAllAlerts(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts by user ID.
     */
    @GetMapping("/user/{userId}")
    @Operation(
        summary = "Get User Alerts",
        description = "Retrieve alerts created by a specific user"
    )
    public ResponseEntity<PaginatedResponse<Alert>> getAlertsByUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable String userId,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction")
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        logger.debug("Getting alerts for user: {}", userId);
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        PaginatedResponse<Alert> response = alertService.getAlertsByUser(userId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts by status.
     */
    @GetMapping("/status/{status}")
    @Operation(
        summary = "Get Alerts by Status",
        description = "Retrieve alerts filtered by status"
    )
    public ResponseEntity<PaginatedResponse<Alert>> getAlertsByStatus(
            @Parameter(description = "Alert status", required = true)
            @PathVariable String status,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size) {
        
        logger.debug("Getting alerts by status: {}", status);
        
        Pageable pageable = PageRequest.of(page, size);
        PaginatedResponse<Alert> response = alertService.getAlertsByStatus(status, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts by type.
     */
    @GetMapping("/type/{type}")
    @Operation(
        summary = "Get Alerts by Type",
        description = "Retrieve alerts filtered by type"
    )
    public ResponseEntity<PaginatedResponse<Alert>> getAlertsByType(
            @Parameter(description = "Alert type", required = true)
            @PathVariable String type,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size) {
        
        logger.debug("Getting alerts by type: {}", type);
        
        Pageable pageable = PageRequest.of(page, size);
        PaginatedResponse<Alert> response = alertService.getAlertsByType(type, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Search alerts by multiple criteria.
     */
    @GetMapping("/search")
    @Operation(
        summary = "Search Alerts",
        description = "Search alerts by type, status, priority, and user ID"
    )
    public ResponseEntity<PaginatedResponse<Alert>> searchAlerts(
            @Parameter(description = "Filter by alert type")
            @RequestParam(required = false) String type,
            @Parameter(description = "Filter by alert status")
            @RequestParam(required = false) String status,
            @Parameter(description = "Filter by priority")
            @RequestParam(required = false) String priority,
            @Parameter(description = "Filter by user ID")
            @RequestParam(required = false) String userId,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size) {
        
        logger.debug("Searching alerts with criteria: type={}, status={}, priority={}, userId={}", 
                    type, status, priority, userId);
        
        Pageable pageable = PageRequest.of(page, size);
        PaginatedResponse<Alert> response = alertService.searchAlerts(type, status, priority, userId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Search alerts by text (description or tags).
     */
    @GetMapping("/search/text")
    @Operation(
        summary = "Search Alerts by Text",
        description = "Search alerts by text in description or tags"
    )
    public ResponseEntity<PaginatedResponse<Alert>> searchAlertsByText(
            @Parameter(description = "Search term", required = true)
            @RequestParam String searchTerm,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size) {
        
        logger.debug("Searching alerts by text: {}", searchTerm);
        
        Pageable pageable = PageRequest.of(page, size);
        PaginatedResponse<Alert> response = alertService.searchAlertsByText(searchTerm, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts near a specific location.
     */
    @GetMapping("/near")
    @Operation(
        summary = "Get Alerts Near Location",
        description = "Retrieve alerts within a specified radius of a location"
    )
    public ResponseEntity<ApiResponse<List<Alert>>> getAlertsNearLocation(
            @Parameter(description = "Latitude", required = true)
            @RequestParam Double latitude,
            @Parameter(description = "Longitude", required = true)
            @RequestParam Double longitude,
            @Parameter(description = "Search radius in kilometers")
            @RequestParam(defaultValue = "1.0") Double radiusKm) {
        
        logger.debug("Getting alerts near location: {}, {} (radius: {}km)", latitude, longitude, radiusKm);
        
        ApiResponse<List<Alert>> response = alertService.getAlertsNearLocation(latitude, longitude, radiusKm);
        return ResponseEntity.ok(response);
    }

    /**
     * Get alerts near user's location.
     */
    @GetMapping("/nearby")
    @Operation(
        summary = "Get Nearby Alerts",
        description = "Retrieve alerts near the user's current location"
    )
    public ResponseEntity<ApiResponse<List<Alert>>> getNearbyAlerts(
            @Parameter(description = "User ID", required = true)
            @RequestHeader("X-User-Id") String userId,
            @Parameter(description = "User's latitude", required = true)
            @RequestParam Double latitude,
            @Parameter(description = "User's longitude", required = true)
            @RequestParam Double longitude,
            @Parameter(description = "Search radius in kilometers")
            @RequestParam(defaultValue = "1.0") Double radiusKm) {
        
        logger.debug("Getting nearby alerts for user: {} at {}, {} (radius: {}km)", 
                    userId, latitude, longitude, radiusKm);
        
        ApiResponse<List<Alert>> response = alertService.getNearbyAlertsForUser(userId, latitude, longitude, radiusKm);
        return ResponseEntity.ok(response);
    }

    /**
     * Acknowledge an alert.
     */
    @PostMapping("/{alertId}/acknowledge")
    @Operation(
        summary = "Acknowledge Alert",
        description = "Acknowledge an alert indicating it has been received"
    )
    public ResponseEntity<ApiResponse<Alert>> acknowledgeAlert(
            @Parameter(description = "Alert ID", required = true)
            @PathVariable String alertId,
            @Parameter(description = "User ID acknowledging the alert", required = true)
            @RequestHeader("X-User-Id") String userId) {
        
        logger.info("Acknowledging alert: {} by user: {}", alertId, userId);
        ApiResponse<Alert> response = alertService.acknowledgeAlert(alertId, userId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Resolve an alert.
     */
    @PostMapping("/{alertId}/resolve")
    @Operation(
        summary = "Resolve Alert",
        description = "Mark an alert as resolved with optional resolution notes"
    )
    public ResponseEntity<ApiResponse<Alert>> resolveAlert(
            @Parameter(description = "Alert ID", required = true)
            @PathVariable String alertId,
            @Parameter(description = "Resolution details", required = true)
            @RequestBody Map<String, String> resolutionData,
            @Parameter(description = "User ID resolving the alert", required = true)
            @RequestHeader("X-User-Id") String userId) {
        
        logger.info("Resolving alert: {} by user: {}", alertId, userId);
        
        String resolvedBy = userId;
        String resolutionNotes = resolutionData.get("resolutionNotes");
        
        ApiResponse<Alert> response = alertService.resolveAlert(alertId, resolvedBy, resolutionNotes);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Get alert statistics.
     */
    @GetMapping("/statistics")
    @Operation(
        summary = "Get Alert Statistics",
        description = "Retrieve alert statistics and metrics"
    )
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAlertStatistics(
            @Parameter(description = "Start date for statistics")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        
        LocalDateTime startDate = since != null ? since : LocalDateTime.now().minusDays(30);
        logger.debug("Getting alert statistics since: {}", startDate);
        
        ApiResponse<Map<String, Object>> response = alertService.getAlertStatistics(startDate);
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    @Operation(
        summary = "Health Check",
        description = "Check the health status of the alert service"
    )
    public ResponseEntity<ApiResponse<Map<String, String>>> healthCheck() {
        
        Map<String, String> health = Map.of(
            "status", "UP",
            "service", "alert-service",
            "timestamp", LocalDateTime.now().toString()
        );
        
        return ResponseEntity.ok(ApiResponse.success("Alert service is healthy", health));
    }
}