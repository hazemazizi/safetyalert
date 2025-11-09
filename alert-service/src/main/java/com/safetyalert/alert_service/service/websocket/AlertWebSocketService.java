package com.safetyalert.alert_service.service.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetyalert.alert_service.model.Alert;
import com.safetyalert.alert_service.model.Emergency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * WebSocket service for real-time alert notifications.
 * 
 * Handles:
 * - Broadcasting new alert notifications
 * - Sending status updates to relevant users
 * - Pushing emergency alerts to emergency responders
 * - Real-time dashboard updates
 * 
 * @author MiniMax Agent
 */
@Service
public class AlertWebSocketService {

    private static final Logger logger = LoggerFactory.getLogger(AlertWebSocketService.class);

    private final SimpMessageSendingOperations messagingTemplate;
    private final ObjectMapper objectMapper;

    // WebSocket destination constants
    private static final String ALERT_TOPIC = "/topic/alerts";
    private static final String ALERT_QUEUE = "/queue/alerts";
    private static final String EMERGENCY_TOPIC = "/topic/emergencies";
    private static final String EMERGENCY_QUEUE = "/queue/emergencies";
    private static final String DASHBOARD_TOPIC = "/topic/dashboard";
    private static final String RESPONDER_TOPIC = "/topic/responders";

    // User-specific destinations
    private static final String USER_ALERT_PREFIX = "/queue/user/";
    private static final String USER_EMERGENCY_PREFIX = "/queue/user/emergency/";

    @Autowired
    public AlertWebSocketService(SimpMessageSendingOperations messagingTemplate, ObjectMapper objectMapper) {
        this.messagingTemplate = messagingTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Send alert notification to all subscribers.
     */
    public void sendAlertNotification(Alert alert) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("ALERT_CREATED");
            message.setData(alert);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(alert.getUserId());

            // Send to general alert topic
            messagingTemplate.convertAndSend(ALERT_TOPIC, message);

            // Send to user-specific queue
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + alert.getUserId(), message);

            // Send to responders if critical
            if (isCriticalAlert(alert)) {
                messagingTemplate.convertAndSend(RESPONDER_TOPIC, message);
            }

            // Update dashboard
            sendDashboardUpdate("alert_created", alert);

            logger.debug("Alert notification sent: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error sending alert notification: {}", e.getMessage());
        }
    }

    /**
     * Send emergency notification to all subscribers.
     */
    public void sendEmergencyNotification(Emergency emergency) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("EMERGENCY_CREATED");
            message.setData(emergency);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(emergency.getUserId());

            // Send to emergency topic
            messagingTemplate.convertAndSend(EMERGENCY_TOPIC, message);

            // Send to user-specific emergency queue
            messagingTemplate.convertAndSend(
                USER_EMERGENCY_PREFIX + emergency.getUserId(), message);

            // Always send to responders for emergencies
            messagingTemplate.convertAndSend(RESPONDER_TOPIC, message);

            // Update dashboard
            sendDashboardUpdate("emergency_created", emergency);

            logger.debug("Emergency notification sent: {}", emergency.getId());
        } catch (Exception e) {
            logger.error("Error sending emergency notification: {}", e.getMessage());
        }
    }

    /**
     * Send alert status update notification.
     */
    public void sendAlertStatusUpdate(Alert alert, String oldStatus, String newStatus) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("ALERT_STATUS_UPDATED");
            message.setData(Map.of(
                "alert", alert,
                "oldStatus", oldStatus,
                "newStatus", newStatus
            ));
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(alert.getUserId());

            // Send to user
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + alert.getUserId(), message);

            // Send to alert topic
            messagingTemplate.convertAndSend(ALERT_TOPIC, message);

            // Update dashboard
            sendDashboardUpdate("alert_status_updated", alert);

            logger.debug("Alert status update sent: {} {} -> {}", alert.getId(), oldStatus, newStatus);
        } catch (Exception e) {
            logger.error("Error sending alert status update: {}", e.getMessage());
        }
    }

    /**
     * Send alert acknowledgment notification.
     */
    public void sendAlertAcknowledgedNotification(Alert alert) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("ALERT_ACKNOWLEDGED");
            message.setData(alert);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(alert.getUserId());

            // Send to user
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + alert.getUserId(), message);

            // Send to responders if applicable
            if (alert.getAssignedTo() != null) {
                messagingTemplate.convertAndSend(
                    USER_ALERT_PREFIX + alert.getAssignedTo(), message);
            }

            // Send to alert topic
            messagingTemplate.convertAndSend(ALERT_TOPIC, message);

            logger.debug("Alert acknowledgment notification sent: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error sending alert acknowledgment: {}", e.getMessage());
        }
    }

    /**
     * Send alert resolution notification.
     */
    public void sendAlertResolvedNotification(Alert alert) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("ALERT_RESOLVED");
            message.setData(alert);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(alert.getUserId());

            // Send to user
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + alert.getUserId(), message);

            // Send to alert topic
            messagingTemplate.convertAndSend(ALERT_TOPIC, message);

            // Update dashboard
            sendDashboardUpdate("alert_resolved", alert);

            logger.debug("Alert resolution notification sent: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error sending alert resolution: {}", e.getMessage());
        }
    }

    /**
     * Send alert deletion notification.
     */
    public void sendAlertDeletedNotification(Alert alert) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("ALERT_DELETED");
            message.setData(alert);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(alert.getUserId());

            // Send to user
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + alert.getUserId(), message);

            // Send to alert topic
            messagingTemplate.convertAndSend(ALERT_TOPIC, message);

            // Update dashboard
            sendDashboardUpdate("alert_deleted", alert);

            logger.debug("Alert deletion notification sent: {}", alert.getId());
        } catch (Exception e) {
            logger.error("Error sending alert deletion: {}", e.getMessage());
        }
    }

    /**
     * Send emergency status update notification.
     */
    public void sendEmergencyStatusUpdate(Emergency emergency, String oldStatus, String newStatus) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("EMERGENCY_STATUS_UPDATED");
            message.setData(Map.of(
                "emergency", emergency,
                "oldStatus", oldStatus,
                "newStatus", newStatus
            ));
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(emergency.getUserId());

            // Send to user
            messagingTemplate.convertAndSend(
                USER_EMERGENCY_PREFIX + emergency.getUserId(), message);

            // Send to emergency topic
            messagingTemplate.convertAndSend(EMERGENCY_TOPIC, message);

            // Send to responders
            if (emergency.getAssignedResponder() != null) {
                messagingTemplate.convertAndSend(
                    USER_ALERT_PREFIX + emergency.getAssignedResponder(), message);
            }

            // Update dashboard
            sendDashboardUpdate("emergency_status_updated", emergency);

            logger.debug("Emergency status update sent: {} {} -> {}", emergency.getId(), oldStatus, newStatus);
        } catch (Exception e) {
            logger.error("Error sending emergency status update: {}", e.getMessage());
        }
    }

    /**
     * Send duplicate alert notification.
     */
    public void sendDuplicateAlertNotification(Alert newAlert, java.util.List<Alert> existingAlerts) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("DUPLICATE_ALERT");
            message.setData(Map.of(
                "newAlert", newAlert,
                "existingAlerts", existingAlerts
            ));
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(newAlert.getUserId());

            // Send to user who created the new alert
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + newAlert.getUserId(), message);

            // Send to responders
            messagingTemplate.convertAndSend(RESPONDER_TOPIC, message);

            logger.debug("Duplicate alert notification sent: {} potential duplicates found", existingAlerts.size());
        } catch (Exception e) {
            logger.error("Error sending duplicate alert notification: {}", e.getMessage());
        }
    }

    /**
     * Send emergency escalation notification.
     */
    public void sendEmergencyEscalationNotification(Emergency emergency) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("EMERGENCY_ESCALATED");
            message.setData(emergency);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(emergency.getUserId());

            // Send to user
            messagingTemplate.convertAndSend(
                USER_EMERGENCY_PREFIX + emergency.getUserId(), message);

            // Send to emergency topic
            messagingTemplate.convertAndSend(EMERGENCY_TOPIC, message);

            // Send to higher-level responders
            messagingTemplate.convertAndSend(RESPONDER_TOPIC, message);

            // Update dashboard
            sendDashboardUpdate("emergency_escalated", emergency);

            logger.debug("Emergency escalation notification sent: {}", emergency.getId());
        } catch (Exception e) {
            logger.error("Error sending emergency escalation: {}", e.getMessage());
        }
    }

    /**
     * Send responder assignment notification.
     */
    public void sendResponderAssignmentNotification(Alert alert, String responderId) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("RESPONDER_ASSIGNED");
            message.setData(Map.of(
                "alert", alert,
                "responderId", responderId
            ));
            message.setTimestamp(System.currentTimeMillis());

            // Send to assigned responder
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + responderId, message);

            // Send to alert owner
            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + alert.getUserId(), message);

            // Send to general alert topic
            messagingTemplate.convertAndSend(ALERT_TOPIC, message);

            logger.debug("Responder assignment notification sent: {} to responder {}", alert.getId(), responderId);
        } catch (Exception e) {
            logger.error("Error sending responder assignment: {}", e.getMessage());
        }
    }

    /**
     * Send dashboard update notification.
     */
    public void sendDashboardUpdate(String eventType, Object data) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType("DASHBOARD_UPDATE");
            message.setData(Map.of(
                "eventType", eventType,
                "data", data,
                "timestamp", System.currentTimeMillis()
            ));
            message.setTimestamp(System.currentTimeMillis());

            messagingTemplate.convertAndSend(DASHBOARD_TOPIC, message);

            logger.debug("Dashboard update sent: {}", eventType);
        } catch (Exception e) {
            logger.error("Error sending dashboard update: {}", e.getMessage());
        }
    }

    /**
     * Send system-wide alert notification (for critical system events).
     */
    public void sendSystemAlert(String message, String severity) {
        try {
            WebSocketMessage wsMessage = new WebSocketMessage();
            wsMessage.setType("SYSTEM_ALERT");
            wsMessage.setData(Map.of(
                "message", message,
                "severity", severity,
                "timestamp", System.currentTimeMillis()
            ));
            wsMessage.setTimestamp(System.currentTimeMillis());

            // Send to all topics
            messagingTemplate.convertAndSend(ALERT_TOPIC, wsMessage);
            messagingTemplate.convertAndSend(EMERGENCY_TOPIC, wsMessage);
            messagingTemplate.convertAndSend(RESPONDER_TOPIC, wsMessage);
            messagingTemplate.convertAndSend(DASHBOARD_TOPIC, wsMessage);

            logger.warn("System alert sent: {} (severity: {})", message, severity);
        } catch (Exception e) {
            logger.error("Error sending system alert: {}", e.getMessage());
        }
    }

    /**
     * Send user-specific notification.
     */
    public void sendUserNotification(String userId, String type, Object data) {
        try {
            WebSocketMessage message = new WebSocketMessage();
            message.setType(type);
            message.setData(data);
            message.setTimestamp(System.currentTimeMillis());
            message.setUserId(userId);

            messagingTemplate.convertAndSend(
                USER_ALERT_PREFIX + userId, message);

            logger.debug("User notification sent: {} to user {}", type, userId);
        } catch (Exception e) {
            logger.error("Error sending user notification: {}", e.getMessage());
        }
    }

    // Helper methods

    private boolean isCriticalAlert(Alert alert) {
        return "CRITICAL".equals(alert.getPriority()) || "HIGH".equals(alert.getPriority());
    }

    /**
     * WebSocket message structure for consistent communication.
     */
    public static class WebSocketMessage {
        private String type;
        private Object data;
        private Long timestamp;
        private String userId;

        // Constructors
        public WebSocketMessage() {
            this.timestamp = System.currentTimeMillis();
        }

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        @Override
        public String toString() {
            return "WebSocketMessage{" +
                    "type='" + type + '\'' +
                    ", userId='" + userId + '\'' +
                    ", timestamp=" + timestamp +
                    '}';
        }
    }
}