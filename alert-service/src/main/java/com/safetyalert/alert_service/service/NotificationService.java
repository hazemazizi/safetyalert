package com.safetyalert.alert_service.service;


import com.safetyalert.alert_service.model.Alert;
import com.safetyalert.alert_service.model.Emergency;
import com.safetyalert.common_feign_interface.feign.UserFeignClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;


@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final WebClient.Builder webClientBuilder;
    private final UserFeignClient userFeignClient;

    @Autowired
    public NotificationService(@LoadBalanced WebClient.Builder webClientBuilder,
                              UserFeignClient userFeignClient) {
        this.webClientBuilder = webClientBuilder;
        this.userFeignClient = userFeignClient;
    }

    /**
     * Send notification for new alert.
     */
    public void sendAlertNotification(Alert alert) {
        CompletableFuture.runAsync(() -> {
            try {
                // Get user's preferred notification methods
                String userId = alert.getUserId();
                Map<String, Object> userProfile = getUserProfile(userId);
                
                if (userProfile != null) {
                    Map<String, Object> notificationSettings = 
                        (Map<String, Object>) userProfile.get("notificationSettings");
                    
                    String alertMessage = buildAlertMessage(alert);
                    
                    // Send email notification
                    if (shouldSendEmail(notificationSettings)) {
                        sendEmailNotification(userId, "New Safety Alert", alertMessage);
                    }
                    
                    // Send SMS notification for critical alerts
                    if (shouldSendSMS(notificationSettings) && isCriticalAlert(alert)) {
                        sendSMSNotification(userId, alertMessage);
                    }
                    
                    // Send push notification
                    if (shouldSendPush(notificationSettings)) {
                        sendPushNotification(userId, "Safety Alert Created", alertMessage);
                    }
                }
                
                // Notify nearby users if critical alert
                if (isCriticalAlert(alert)) {
                    notifyNearbyUsers(alert);
                }
                
            } catch (Exception e) {
                logger.error("Error sending alert notification: {}", e.getMessage());
            }
        });
    }

    /**
     * Send notification for emergency/SOS.
     */
    public void sendEmergencyNotification(Emergency emergency) {
        CompletableFuture.runAsync(() -> {
            try {
                String userId = emergency.getUserId();
                String emergencyMessage = buildEmergencyMessage(emergency);
                
                // Get user profile for notification preferences
                Map<String, Object> userProfile = getUserProfile(userId);
                
                if (userProfile != null) {
                    Map<String, Object> notificationSettings = 
                        (Map<String, Object>) userProfile.get("notificationSettings");
                    
                    // Send immediate notifications for emergencies
                    if (shouldSendEmail(notificationSettings)) {
                        sendEmailNotification(userId, "EMERGENCY ALERT", emergencyMessage);
                    }
                    
                    if (shouldSendSMS(notificationSettings)) {
                        sendSMSNotification(userId, "EMERGENCY: " + emergencyMessage);
                    }
                    
                    if (shouldSendPush(notificationSettings)) {
                        sendPushNotification(userId, "EMERGENCY ALERT", emergencyMessage);
                    }
                }
                
                // Notify emergency contacts immediately
                notifyEmergencyContacts(emergency);
                
                // Notify emergency responders
                notifyEmergencyResponders(emergency);
                
                // Notify authorities if escalated
                if (emergency.getEscalationLevel() >= 2) {
                    notifyAuthorities(emergency);
                }
                
            } catch (Exception e) {
                logger.error("Error sending emergency notification: {}", e.getMessage());
            }
        });
    }

    /**
     * Send alert status update notification.
     */
    public void sendStatusUpdateNotification(Alert alert, String oldStatus, String newStatus) {
        CompletableFuture.runAsync(() -> {
            try {
                String userId = alert.getUserId();
                String message = String.format("Alert status updated: %s -> %s for %s alert", 
                                             oldStatus, newStatus, alert.getType());
                
                Map<String, Object> userProfile = getUserProfile(userId);
                if (userProfile != null) {
                    Map<String, Object> notificationSettings = 
                        (Map<String, Object>) userProfile.get("notificationSettings");
                    
                    if (shouldSendEmail(notificationSettings)) {
                        sendEmailNotification(userId, "Alert Status Update", message);
                    }
                    
                    if (shouldSendPush(notificationSettings)) {
                        sendPushNotification(userId, "Alert Status Update", message);
                    }
                }
                
            } catch (Exception e) {
                logger.error("Error sending status update notification: {}", e.getMessage());
            }
        });
    }

    /**
     * Send resolution notification.
     */
    public void sendResolutionNotification(Alert alert) {
        CompletableFuture.runAsync(() -> {
            try {
                String userId = alert.getUserId();
                String message = String.format("Your %s alert has been resolved. Resolution time: %d minutes", 
                                             alert.getType(), alert.getAgeInMinutes());
                
                Map<String, Object> userProfile = getUserProfile(userId);
                if (userProfile != null) {
                    Map<String, Object> notificationSettings = 
                        (Map<String, Object>) userProfile.get("notificationSettings");
                    
                    if (shouldSendEmail(notificationSettings)) {
                        sendEmailNotification(userId, "Alert Resolved", message);
                    }
                    
                    if (shouldSendPush(notificationSettings)) {
                        sendPushNotification(userId, "Alert Resolved", message);
                    }
                }
                
                // Notify emergency contacts if this was an emergency
                // (logic would depend on how emergencies relate to alerts)
                
            } catch (Exception e) {
                logger.error("Error sending resolution notification: {}", e.getMessage());
            }
        });
    }

    // Private helper methods

    private String buildAlertMessage(Alert alert) {
        StringBuilder message = new StringBuilder();
        message.append("Safety Alert: ").append(alert.getType()).append("\n");
        message.append("Description: ").append(alert.getDescription()).append("\n");
        message.append("Priority: ").append(alert.getPriority()).append("\n");
        message.append("Status: ").append(alert.getStatus()).append("\n");
        
        if (alert.getAddress() != null) {
            message.append("Location: ").append(alert.getAddress()).append("\n");
        } else if (alert.getLatitude() != null && alert.getLongitude() != null) {
            message.append("Location: ").append(alert.getLatitude())
                   .append(", ").append(alert.getLongitude()).append("\n");
        }
        
        return message.toString();
    }

    private String buildEmergencyMessage(Emergency emergency) {
        StringBuilder message = new StringBuilder();
        message.append("EMERGENCY: ").append(emergency.getType()).append("\n");
        
        if (emergency.getDescription() != null) {
            message.append("Description: ").append(emergency.getDescription()).append("\n");
        }
        
        message.append("Priority: ").append(emergency.getPriority()).append("\n");
        message.append("Severity: ").append(emergency.getSeverity()).append("\n");
        
        if (emergency.getAddress() != null) {
            message.append("Location: ").append(emergency.getAddress()).append("\n");
        } else if (emergency.getLatitude() != null && emergency.getLongitude() != null) {
            message.append("Location: ").append(emergency.getLatitude())
                   .append(", ").append(emergency.getLongitude()).append("\n");
        }
        
        // Add medical information if available
        if (emergency.getMedicalInfo() != null) {
            message.append("Medical Info Available: YES\n");
        }
        
        return message.toString();
    }

    private boolean isCriticalAlert(Alert alert) {
        return "CRITICAL".equals(alert.getPriority()) || "HIGH".equals(alert.getPriority());
    }

    private void sendEmailNotification(String userId, String subject, String message) {
        try {
            Map<String, Object> emailData = new HashMap<>();
            emailData.put("userId", userId);
            emailData.put("subject", subject);
            emailData.put("message", message);
            emailData.put("timestamp", new Date().toString());

            webClientBuilder.build()
                .post()
                .uri("http://notification-service/api/notifications/email")
                .bodyValue(emailData)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                    response -> logger.debug("Email notification sent to user: {}", userId),
                    error -> logger.warn("Failed to send email notification: {}", error.getMessage())
                );
        } catch (Exception e) {
            logger.error("Error sending email notification: {}", e.getMessage());
        }
    }

    private void sendSMSNotification(String userId, String message) {
        try {
            Map<String, Object> smsData = new HashMap<>();
            smsData.put("userId", userId);
            smsData.put("message", message);
            smsData.put("timestamp", new Date().toString());

            webClientBuilder.build()
                .post()
                .uri("http://notification-service/api/notifications/sms")
                .bodyValue(smsData)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                    response -> logger.debug("SMS notification sent to user: {}", userId),
                    error -> logger.warn("Failed to send SMS notification: {}", error.getMessage())
                );
        } catch (Exception e) {
            logger.error("Error sending SMS notification: {}", e.getMessage());
        }
    }

    private void sendPushNotification(String userId, String title, String message) {
        try {
            Map<String, Object> pushData = new HashMap<>();
            pushData.put("userId", userId);
            pushData.put("title", title);
            pushData.put("message", message);
            pushData.put("timestamp", new Date().toString());

            webClientBuilder.build()
                .post()
                .uri("http://notification-service/api/notifications/push")
                .bodyValue(pushData)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                    response -> logger.debug("Push notification sent to user: {}", userId),
                    error -> logger.warn("Failed to send push notification: {}", error.getMessage())
                );
        } catch (Exception e) {
            logger.error("Error sending push notification: {}", e.getMessage());
        }
    }

    private void notifyNearbyUsers(Alert alert) {
        // This would query for users near the alert location and send notifications
        // Implementation would depend on the user service capabilities
        logger.info("Would notify nearby users for critical alert: {}", alert.getId());
    }

    private void notifyEmergencyContacts(Emergency emergency) {
        try {
            // Get emergency contacts from user service
            Map<String, Object> userProfile = getUserProfile(emergency.getUserId());
            if (userProfile != null) {
                Map<String, Object> emergencyContacts = 
                    (Map<String, Object>) userProfile.get("emergencyContacts");
                
                if (emergencyContacts != null) {
                    // Notify each emergency contact
                    List<String> contactIds = (List<String>) emergencyContacts.get("contactIds");
                    if (contactIds != null) {
                        for (String contactId : contactIds) {
                            String message = buildEmergencyMessage(emergency);
                            sendEmailNotification(contactId, "Emergency Alert - Contact Notification", message);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error notifying emergency contacts: {}", e.getMessage());
        }
    }

    private void notifyEmergencyResponders(Emergency emergency) {
        // This would send notifications to available emergency responders
        logger.info("Would notify emergency responders for emergency: {}", emergency.getId());
    }

    private void notifyAuthorities(Emergency emergency) {
        // This would send notifications to appropriate authorities
        logger.info("Would notify authorities for escalated emergency: {}", emergency.getId());
    }

    private Map<String, Object> getUserProfile(String userId) {
        try {
            // Use Feign client to get user profile
            return userFeignClient.getUserProfile(userId).getData();
        } catch (Exception e) {
            logger.warn("Failed to get user profile for user: {}", userId);
            return null;
        }
    }

    private boolean shouldSendEmail(Map<String, Object> settings) {
        return settings != null && Boolean.TRUE.equals(settings.get("emailEnabled"));
    }

    private boolean shouldSendSMS(Map<String, Object> settings) {
        return settings != null && Boolean.TRUE.equals(settings.get("smsEnabled"));
    }

    private boolean shouldSendPush(Map<String, Object> settings) {
        return settings != null && Boolean.TRUE.equals(settings.get("pushEnabled"));
    }
}