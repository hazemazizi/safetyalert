package com.safetyalert.alert_service.service;


import com.safetyalert.alert_service.model.Alert;
import com.safetyalert.alert_service.model.Emergency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@Service
public class AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);

    private final WebClient.Builder webClientBuilder;

    @Autowired
    public AnalyticsService(@LoadBalanced WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    /**
     * Record alert creation event.
     */
    public void recordAlertCreated(Alert alert) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "ALERT_CREATED");
            eventData.put("alertId", alert.getId());
            eventData.put("userId", alert.getUserId());
            eventData.put("type", alert.getType());
            eventData.put("priority", alert.getPriority());
            eventData.put("location", Map.of(
                "latitude", alert.getLatitude(),
                "longitude", alert.getLongitude(),
                "address", alert.getAddress()
            ));
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded alert creation event: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error recording alert creation: {}", e.getMessage());
        }
    }

    /**
     * Record alert update event.
     */
    public void recordAlertUpdated(Alert alert) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "ALERT_UPDATED");
            eventData.put("alertId", alert.getId());
            eventData.put("userId", alert.getUserId());
            eventData.put("type", alert.getType());
            eventData.put("status", alert.getStatus());
            eventData.put("priority", alert.getPriority());
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded alert update event: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error recording alert update: {}", e.getMessage());
        }
    }

    /**
     * Record alert deletion event.
     */
    public void recordAlertDeleted(Alert alert) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "ALERT_DELETED");
            eventData.put("alertId", alert.getId());
            eventData.put("userId", alert.getUserId());
            eventData.put("type", alert.getType());
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded alert deletion event: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error recording alert deletion: {}", e.getMessage());
        }
    }

    /**
     * Record alert acknowledgment event.
     */
    public void recordAlertAcknowledged(Alert alert) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "ALERT_ACKNOWLEDGED");
            eventData.put("alertId", alert.getId());
            eventData.put("userId", alert.getUserId());
            eventData.put("acknowledgedBy", alert.getAcknowledgedBy());
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded alert acknowledgment event: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error recording alert acknowledgment: {}", e.getMessage());
        }
    }

    /**
     * Record alert resolution event.
     */
    public void recordAlertResolved(Alert alert) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "ALERT_RESOLVED");
            eventData.put("alertId", alert.getId());
            eventData.put("userId", alert.getUserId());
            eventData.put("resolvedBy", alert.getResolvedBy());
            eventData.put("resolutionTime", alert.getAgeInMinutes());
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded alert resolution event: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error recording alert resolution: {}", e.getMessage());
        }
    }

    /**
     * Record emergency creation event.
     */
    public void recordEmergencyCreated(Emergency emergency) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "EMERGENCY_CREATED");
            eventData.put("emergencyId", emergency.getId());
            eventData.put("userId", emergency.getUserId());
            eventData.put("type", emergency.getType());
            eventData.put("sosType", emergency.getSosType());
            eventData.put("priority", emergency.getPriority());
            eventData.put("severity", emergency.getSeverity());
            eventData.put("location", Map.of(
                "latitude", emergency.getLatitude(),
                "longitude", emergency.getLongitude(),
                "address", emergency.getAddress()
            ));
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded emergency creation event: {}", emergency.getId());
        } catch (Exception e) {
            logger.error("Error recording emergency creation: {}", e.getMessage());
        }
    }

    /**
     * Record emergency escalation event.
     */
    public void recordEmergencyEscalation(Emergency emergency) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "EMERGENCY_ESCALATED");
            eventData.put("emergencyId", emergency.getId());
            eventData.put("userId", emergency.getUserId());
            eventData.put("escalationLevel", emergency.getEscalationLevel());
            eventData.put("escalatedTo", emergency.getEscalatedTo());
            eventData.put("ageInMinutes", emergency.getAgeInMinutes());
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded emergency escalation event: {}", emergency.getId());
        } catch (Exception e) {
            logger.error("Error recording emergency escalation: {}", e.getMessage());
        }
    }

    /**
     * Record location-based event.
     */
    public void recordLocationEvent(String eventType, Double latitude, Double longitude, String area, String userId) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", eventType);
            eventData.put("userId", userId);
            eventData.put("location", Map.of(
                "latitude", latitude,
                "longitude", longitude,
                "area", area
            ));
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded location event: {}", eventType);
        } catch (Exception e) {
            logger.error("Error recording location event: {}", e.getMessage());
        }
    }

    /**
     * Record user engagement event.
     */
    public void recordUserEngagement(String userId, String action, Map<String, Object> context) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "USER_ENGAGEMENT");
            eventData.put("userId", userId);
            eventData.put("action", action);
            eventData.put("context", context);
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded user engagement event: {} for user {}", action, userId);
        } catch (Exception e) {
            logger.error("Error recording user engagement: {}", e.getMessage());
        }
    }

    /**
     * Record system performance metrics.
     */
    public void recordSystemMetrics(Map<String, Object> metrics) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "SYSTEM_METRICS");
            eventData.put("metrics", metrics);
            eventData.put("timestamp", LocalDateTime.now().toString());

            sendAnalyticsEvent(eventData);
            logger.debug("Recorded system metrics");
        } catch (Exception e) {
            logger.error("Error recording system metrics: {}", e.getMessage());
        }
    }

    private void sendAnalyticsEvent(Map<String, Object> eventData) {
        try {
            // Use WebClient to send analytics data to analytics-service
            webClientBuilder.build()
                .post()
                .uri("http://analytics-service/api/analytics/events")
                .bodyValue(eventData)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                    response -> logger.debug("Analytics event sent successfully"),
                    error -> logger.warn("Failed to send analytics event: {}", error.getMessage())
                );
        } catch (Exception e) {
            logger.warn("Error sending analytics event: {}", e.getMessage());
            // Don't throw exception to avoid breaking the main flow
        }
    }
}