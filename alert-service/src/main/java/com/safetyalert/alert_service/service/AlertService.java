package com.safetyalert.alert_service.service;


import com.safetyalert.alert_service.model.Alert;
import com.safetyalert.alert_service.model.Location;
import com.safetyalert.alert_service.repository.AlertRepository;
import com.safetyalert.alert_service.service.websocket.AlertWebSocketService;
import com.safetyalert.common_feign_interface.dto.AlertDTO;
import com.safetyalert.common_feign_interface.exeption.ResourceNotFoundException;
import com.safetyalert.common_feign_interface.exeption.SafetyAlertException;
import com.safetyalert.common_feign_interface.response.ApiResponse;
import com.safetyalert.common_feign_interface.response.PaginatedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service class for managing safety alerts.
 * 
 * Provides business logic for:
 * - Creating, updating, and managing safety alerts
 * - Geographic searches for location-based alerts
 * - Real-time notifications via WebSocket
 * - Integration with other microservices via Feign clients
 * - Alert escalation and assignment logic
 * 
 * @author MiniMax Agent
 */
@Service
@Transactional
public class AlertService {

    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);

    private final AlertRepository alertRepository;
    private final AlertWebSocketService webSocketService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;

    // Alert status constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACKNOWLEDGED = "ACKNOWLEDGED";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // Alert type constants
    public static final String TYPE_FIRE = "FIRE";
    public static final String TYPE_MEDICAL = "MEDICAL";
    public static final String TYPE_SECURITY = "SECURITY";
    public static final String TYPE_NATURAL_DISASTER = "NATURAL_DISASTER";
    public static final String TYPE_ACCIDENT = "ACCIDENT";
    public static final String TYPE_THREAT = "THREAT";

    // Priority constants
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_CRITICAL = "CRITICAL";

    @Autowired
    public AlertService(AlertRepository alertRepository, 
                       AlertWebSocketService webSocketService,
                       AnalyticsService analyticsService,
                       NotificationService notificationService) {
        this.alertRepository = alertRepository;
        this.webSocketService = webSocketService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    /**
     * Create a new alert.
     */
    public ApiResponse<Alert> createAlert(AlertDTO alertDTO, String userId) {
        try {
            logger.info("Creating alert for user: {}", userId);

            // Validate required fields
            if (!StringUtils.hasText(alertDTO.getType()) || 
                !StringUtils.hasText(alertDTO.getDescription()) ||
                alertDTO.getLatitude() == null || 
                alertDTO.getLongitude() == null) {
                throw new SafetyAlertException("Required fields missing: type, description, latitude, longitude");
            }

            // Create alert entity
            Alert alert = new Alert();
            alert.setType(alertDTO.getType());
            alert.setStatus(STATUS_PENDING);
            alert.setDescription(alertDTO.getDescription());
            alert.setUserId(userId);
            alert.setLatitude(alertDTO.getLatitude());
            alert.setLongitude(alertDTO.getLongitude());
            alert.setAddress(alertDTO.getAddress());
            alert.setPriority(alertDTO.getPriority() != null ? alertDTO.getPriority() : PRIORITY_MEDIUM);
            alert.setConfidenceScore(alertDTO.getConfidenceScore());
            alert.setMediaUrls(alertDTO.getMediaUrls());
            alert.setTags(alertDTO.getTags());
            alert.setSource(alertDTO.getSource() != null ? alertDTO.getSource() : "MOBILE_APP");
            alert.setAffectedRadius(alertDTO.getAffectedRadius());
            alert.setEstimatedDuration(alertDTO.getEstimatedDuration());
            alert.setCustomFields(alertDTO.getCustomFields());

            // Set location if provided
            if (alertDTO.getLatitude() != null && alertDTO.getLongitude() != null) {
                Location location = new Location();
                location.setLatitude(alertDTO.getLatitude());
                location.setLongitude(alertDTO.getLongitude());
                location.setAddress(alertDTO.getAddress());
                alert.setLocation(location);
            }

            // Determine priority based on type and other factors
            determineAlertPriority(alert);

            // Save alert
            Alert savedAlert = alertRepository.save(alert);

            // Trigger async operations
            CompletableFuture.runAsync(() -> {
                try {
                    // Send real-time notification
                    webSocketService.sendAlertNotification(savedAlert);
                    
                    // Record analytics
                    analyticsService.recordAlertCreated(savedAlert);
                    
                    // Check for nearby alerts (potential duplicates)
                    List<Alert> nearbyAlerts = findNearbyAlerts(savedAlert, 1.0); // 1km radius
                    if (nearbyAlerts.size() > 1) {
                        logger.info("Found {} nearby alerts, potential duplicates", nearbyAlerts.size());
                        webSocketService.sendDuplicateAlertNotification(savedAlert, nearbyAlerts);
                    }

                    // Assign to available responder if critical
                    if (isCriticalAlert(savedAlert)) {
                        assignToResponder(savedAlert);
                    }
                } catch (Exception e) {
                    logger.error("Error in async alert processing: {}", e.getMessage());
                }
            });

            logger.info("Alert created successfully: {}", savedAlert.getId());
            return ApiResponse.success("Alert created successfully", savedAlert);

        } catch (Exception e) {
            logger.error("Error creating alert: {}", e.getMessage());
            return ApiResponse.error("Failed to create alert: " + e.getMessage());
        }
    }

    /**
     * Get alert by ID.
     */
    public ApiResponse<Alert> getAlertById(String alertId) {
        try {
            Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

            return ApiResponse.success(alert);
        } catch (ResourceNotFoundException e) {
            logger.warn("Alert not found: {}", alertId);
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error getting alert: {}", e.getMessage());
            return ApiResponse.error("Failed to get alert: " + e.getMessage());
        }
    }

    /**
     * Update alert.
     */
    public ApiResponse<Alert> updateAlert(String alertId, AlertDTO alertDTO, String userId) {
        try {
            Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

            // Check if user is authorized to update this alert
            if (!alert.getUserId().equals(userId) && !isEmergencyResponder(userId)) {
                throw new SafetyAlertException("Not authorized to update this alert");
            }

            // Update fields
            if (StringUtils.hasText(alertDTO.getStatus())) {
                alert.setStatus(alertDTO.getStatus());
            }
            if (StringUtils.hasText(alertDTO.getDescription())) {
                alert.setDescription(alertDTO.getDescription());
            }
            if (StringUtils.hasText(alertDTO.getPriority())) {
                alert.setPriority(alertDTO.getPriority());
            }
            if (alertDTO.getLatitude() != null) {
                alert.setLatitude(alertDTO.getLatitude());
            }
            if (alertDTO.getLongitude() != null) {
                alert.setLongitude(alertDTO.getLongitude());
            }
            if (StringUtils.hasText(alertDTO.getAddress())) {
                alert.setAddress(alertDTO.getAddress());
            }
            if (alertDTO.getAssignedTo() != null) {
                alert.setAssignedTo(alertDTO.getAssignedTo());
            }
            if (alertDTO.getMediaUrls() != null) {
                alert.setMediaUrls(alertDTO.getMediaUrls());
            }
            if (alertDTO.getTags() != null) {
                alert.setTags(alertDTO.getTags());
            }

            // Handle status-specific updates
            handleStatusUpdate(alert, alertDTO.getStatus(), userId);

            Alert updatedAlert = alertRepository.save(alert);

            // Send real-time update
            webSocketService.sendAlertUpdateNotification(updatedAlert);

            // Record analytics
            CompletableFuture.runAsync(() -> analyticsService.recordAlertUpdated(updatedAlert));

            logger.info("Alert updated successfully: {}", alertId);
            return ApiResponse.success("Alert updated successfully", updatedAlert);

        } catch (ResourceNotFoundException e) {
            logger.warn("Alert not found for update: {}", alertId);
            return ApiResponse.error(e.getMessage());
        } catch (SafetyAlertException e) {
            logger.warn("Authorization error updating alert: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error updating alert: {}", e.getMessage());
            return ApiResponse.error("Failed to update alert: " + e.getMessage());
        }
    }

    /**
     * Delete alert (soft delete).
     */
    public ApiResponse<Void> deleteAlert(String alertId, String userId) {
        try {
            Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

            // Check authorization
            if (!alert.getUserId().equals(userId) && !isEmergencyResponder(userId)) {
                throw new SafetyAlertException("Not authorized to delete this alert");
            }

            // Soft delete
            alert.setIsActive(false);
            alertRepository.save(alert);

            // Send real-time notification
            webSocketService.sendAlertDeletedNotification(alert);

            // Record analytics
            CompletableFuture.runAsync(() -> analyticsService.recordAlertDeleted(alert));

            logger.info("Alert deleted successfully: {}", alertId);
            return ApiResponse.success("Alert deleted successfully", null);

        } catch (ResourceNotFoundException e) {
            logger.warn("Alert not found for deletion: {}", alertId);
            return ApiResponse.error(e.getMessage());
        } catch (SafetyAlertException e) {
            logger.warn("Authorization error deleting alert: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error deleting alert: {}", e.getMessage());
            return ApiResponse.error("Failed to delete alert: " + e.getMessage());
        }
    }

    /**
     * Get alerts by user ID with pagination.
     */
    public PaginatedResponse<Alert> getAlertsByUser(String userId, Pageable pageable) {
        try {
            Page<Alert> alertPage = alertRepository.findByUserId(userId, pageable);
            return PaginatedResponse.success(
                alertPage.getContent(),
                alertPage.getPageable(),
                alertPage.getTotalElements(),
                "User alerts retrieved successfully"
            );
        } catch (Exception e) {
            logger.error("Error getting user alerts: {}", e.getMessage());
            return PaginatedResponse.error("Failed to get user alerts: " + e.getMessage());
        }
    }

    /**
     * Get alerts by status with pagination.
     */
    public PaginatedResponse<Alert> getAlertsByStatus(String status, Pageable pageable) {
        try {
            Page<Alert> alertPage = alertRepository.findByStatus(status, pageable);
            return PaginatedResponse.success(
                alertPage.getContent(),
                alertPage.getPageable(),
                alertPage.getTotalElements(),
                "Status-based alerts retrieved successfully"
            );
        } catch (Exception e) {
            logger.error("Error getting status-based alerts: {}", e.getMessage());
            return PaginatedResponse.error("Failed to get status-based alerts: " + e.getMessage());
        }
    }

    /**
     * Get alerts near a location.
     */
    public ApiResponse<List<Alert>> getAlertsNearLocation(Double latitude, Double longitude, Double radiusKm) {
        try {
            List<Alert> alerts = alertRepository.findAlertsNearLocation(latitude, longitude, radiusKm);
            return ApiResponse.success("Nearby alerts retrieved successfully", alerts);
        } catch (Exception e) {
            logger.error("Error getting nearby alerts: {}", e.getMessage());
            return ApiResponse.error("Failed to get nearby alerts: " + e.getMessage());
        }
    }

    /**
     * Get alerts for a user near their location.
     */
    public ApiResponse<List<Alert>> getNearbyAlertsForUser(String userId, Double latitude, Double longitude, Double radiusKm) {
        try {
            List<Alert> alerts = alertRepository.findNearbyAlerts(userId, latitude, longitude, radiusKm);
            return ApiResponse.success("User's nearby alerts retrieved successfully", alerts);
        } catch (Exception e) {
            logger.error("Error getting user's nearby alerts: {}", e.getMessage());
            return ApiResponse.error("Failed to get user's nearby alerts: " + e.getMessage());
        }
    }

    /**
     * Search alerts by criteria.
     */
    public PaginatedResponse<Alert> searchAlerts(String type, String status, String priority, 
                                               String userId, Pageable pageable) {
        try {
            Page<Alert> alertPage = alertRepository.findAlertsByCriteria(type, status, priority, userId, pageable);
            return PaginatedResponse.success(
                alertPage.getContent(),
                alertPage.getPageable(),
                alertPage.getTotalElements(),
                "Alert search completed successfully"
            );
        } catch (Exception e) {
            logger.error("Error searching alerts: {}", e.getMessage());
            return PaginatedResponse.error("Failed to search alerts: " + e.getMessage());
        }
    }

    /**
     * Acknowledge an alert.
     */
    public ApiResponse<Alert> acknowledgeAlert(String alertId, String acknowledgedBy) {
        try {
            Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

            if (!STATUS_PENDING.equals(alert.getStatus())) {
                throw new SafetyAlertException("Only pending alerts can be acknowledged");
            }

            alert.setStatus(STATUS_ACKNOWLEDGED);
            alert.setAcknowledgedBy(acknowledgedBy);
            alert.setAcknowledgedAt(LocalDateTime.now());

            Alert updatedAlert = alertRepository.save(alert);

            // Send notification
            webSocketService.sendAlertAcknowledgedNotification(updatedAlert);

            // Record analytics
            CompletableFuture.runAsync(() -> analyticsService.recordAlertAcknowledged(updatedAlert));

            logger.info("Alert acknowledged: {} by {}", alertId, acknowledgedBy);
            return ApiResponse.success("Alert acknowledged successfully", updatedAlert);

        } catch (ResourceNotFoundException e) {
            return ApiResponse.error(e.getMessage());
        } catch (SafetyAlertException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error acknowledging alert: {}", e.getMessage());
            return ApiResponse.error("Failed to acknowledge alert: " + e.getMessage());
        }
    }

    /**
     * Resolve an alert.
     */
    public ApiResponse<Alert> resolveAlert(String alertId, String resolvedBy, String resolutionNotes) {
        try {
            Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

            alert.setStatus(STATUS_RESOLVED);
            alert.setResolvedBy(resolvedBy);
            alert.setResolvedAt(LocalDateTime.now());
            alert.setResolutionNotes(resolutionNotes);

            Alert updatedAlert = alertRepository.save(alert);

            // Send notification
            webSocketService.sendAlertResolvedNotification(updatedAlert);

            // Record analytics
            CompletableFuture.runAsync(() -> analyticsService.recordAlertResolved(updatedAlert));

            logger.info("Alert resolved: {} by {}", alertId, resolvedBy);
            return ApiResponse.success("Alert resolved successfully", updatedAlert);

        } catch (ResourceNotFoundException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error resolving alert: {}", e.getMessage());
            return ApiResponse.error("Failed to resolve alert: " + e.getMessage());
        }
    }

    /**
     * Get alert statistics.
     */
    public ApiResponse<Map<String, Object>> getAlertStatistics(LocalDateTime since) {
        try {
            List<Alert> alerts = alertRepository.findAlertsForStatistics(since);
            
            Map<String, Object> stats = new HashMap<>();
            
            // Basic counts
            long total = alerts.size();
            long pending = alerts.stream().filter(a -> STATUS_PENDING.equals(a.getStatus())).count();
            long acknowledged = alerts.stream().filter(a -> STATUS_ACKNOWLEDGED.equals(a.getStatus())).count();
            long inProgress = alerts.stream().filter(a -> STATUS_IN_PROGRESS.equals(a.getStatus())).count();
            long resolved = alerts.stream().filter(a -> STATUS_RESOLVED.equals(a.getStatus())).count();
            
            stats.put("total", total);
            stats.put("pending", pending);
            stats.put("acknowledged", acknowledged);
            stats.put("inProgress", inProgress);
            stats.put("resolved", resolved);
            
            // By type
            Map<String, Long> byType = alerts.stream()
                .collect(Collectors.groupingBy(Alert::getType, Collectors.counting()));
            stats.put("byType", byType);
            
            // By priority
            Map<String, Long> byPriority = alerts.stream()
                .collect(Collectors.groupingBy(a -> a.getPriority() != null ? a.getPriority() : "UNKNOWN", 
                                             Collectors.counting()));
            stats.put("byPriority", byPriority);
            
            // Critical alerts count
            long critical = alerts.stream().filter(this::isCriticalAlert).count();
            stats.put("critical", critical);
            
            return ApiResponse.success("Alert statistics retrieved successfully", stats);
            
        } catch (Exception e) {
            logger.error("Error getting alert statistics: {}", e.getMessage());
            return ApiResponse.error("Failed to get alert statistics: " + e.getMessage());
        }
    }

    // Helper methods

    private void determineAlertPriority(Alert alert) {
        // Set default priority based on alert type
        String type = alert.getType();
        String priority = PRIORITY_MEDIUM;
        
        switch (type) {
            case TYPE_FIRE:
            case TYPE_MEDICAL:
                priority = PRIORITY_HIGH;
                break;
            case TYPE_SECURITY:
            case TYPE_THREAT:
                priority = PRIORITY_MEDIUM;
                break;
            case TYPE_NATURAL_DISASTER:
                priority = PRIORITY_CRITICAL;
                break;
            case TYPE_ACCIDENT:
                priority = alert.getConfidenceScore() != null && alert.getConfidenceScore() > 0.8 ? 
                          PRIORITY_HIGH : PRIORITY_MEDIUM;
                break;
        }
        
        alert.setPriority(priority);
    }

    private boolean isCriticalAlert(Alert alert) {
        return PRIORITY_CRITICAL.equals(alert.getPriority()) || 
               PRIORITY_HIGH.equals(alert.getPriority());
    }

    private void handleStatusUpdate(Alert alert, String newStatus, String userId) {
        LocalDateTime now = LocalDateTime.now();
        
        switch (newStatus) {
            case STATUS_ACKNOWLEDGED:
                if (alert.getAcknowledgedAt() == null) {
                    alert.setAcknowledgedAt(now);
                    alert.setAcknowledgedBy(userId);
                }
                break;
            case STATUS_IN_PROGRESS:
                alert.setStatus(newStatus);
                if (alert.getAssignedTo() == null) {
                    // Auto-assign to the acknowledging user
                    alert.setAssignedTo(userId);
                }
                break;
            case STATUS_RESOLVED:
                alert.setResolvedAt(now);
                alert.setResolvedBy(userId);
                break;
        }
    }

    private List<Alert> findNearbyAlerts(Alert alert, double radiusKm) {
        if (alert.getLatitude() == null || alert.getLongitude() == null) {
            return Collections.emptyList();
        }
        
        return alertRepository.findAlertsNearLocation(
            alert.getLatitude(), 
            alert.getLongitude(), 
            radiusKm
        );
    }

    private void assignToResponder(Alert alert) {
        // This would integrate with user service to find available responders
        // For now, just log the assignment
        logger.info("Critical alert {} requires responder assignment", alert.getId());
    }

    private boolean isEmergencyResponder(String userId) {
        // This would check with user service or local cache
        // For now, return false (can be extended with proper authorization logic)
        return false;
    }

    /**
     * Get all alerts with pagination.
     */
    public PaginatedResponse<Alert> getAllAlerts(Pageable pageable) {
        try {
            Page<Alert> alertPage = alertRepository.findAll(pageable);
            return PaginatedResponse.success(
                alertPage.getContent(),
                alertPage.getPageable(),
                alertPage.getTotalElements(),
                "All alerts retrieved successfully"
            );
        } catch (Exception e) {
            logger.error("Error getting all alerts: {}", e.getMessage());
            return PaginatedResponse.error("Failed to get all alerts: " + e.getMessage());
        }
    }

    /**
     * Search alerts by text.
     */
    public PaginatedResponse<Alert> searchAlertsByText(String searchTerm, Pageable pageable) {
        try {
            Page<Alert> alertPage = alertRepository.findByTextSearch(searchTerm, pageable);
            return PaginatedResponse.success(
                alertPage.getContent(),
                alertPage.getPageable(),
                alertPage.getTotalElements(),
                "Text search completed successfully"
            );
        } catch (Exception e) {
            logger.error("Error searching alerts by text: {}", e.getMessage());
            return PaginatedResponse.error("Failed to search alerts by text: " + e.getMessage());
        }
    }

    /**
     * Get alerts by type.
     */
    public PaginatedResponse<Alert> getAlertsByType(String type, Pageable pageable) {
        try {
            Page<Alert> alertPage = alertRepository.findByType(type, pageable);
            return PaginatedResponse.success(
                alertPage.getContent(),
                alertPage.getPageable(),
                alertPage.getTotalElements(),
                "Type-based alerts retrieved successfully"
            );
        } catch (Exception e) {
            logger.error("Error getting type-based alerts: {}", e.getMessage());
            return PaginatedResponse.error("Failed to get type-based alerts: " + e.getMessage());
        }
    }
}