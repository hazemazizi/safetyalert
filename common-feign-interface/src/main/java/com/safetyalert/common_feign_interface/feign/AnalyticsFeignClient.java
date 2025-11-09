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

@FeignClient(name = "analytics-service", path = "/analytics")
public interface AnalyticsFeignClient {

    /**
     * Record alert event for analytics
     */
    @PostMapping("/events/alert")
    ResponseEntity<Void> recordAlertEvent(@RequestBody AlertDTO alertDTO);

    /**
     * Record emergency event for analytics
     */
    @PostMapping("/events/emergency")
    ResponseEntity<Void> recordEmergencyEvent(@RequestBody EmergencyDTO emergencyDTO);

    /**
     * Get alert statistics
     */
    @GetMapping("/stats/alerts")
    ResponseEntity<AlertStatistics> getAlertStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(defaultValue = "DAILY") TimeGranularity granularity);

    /**
     * Get emergency statistics
     */
    @GetMapping("/stats/emergencies")
    ResponseEntity<EmergencyStatistics> getEmergencyStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(defaultValue = "DAILY") TimeGranularity granularity);

    /**
     * Get risk trends over time
     */
    @GetMapping("/trends/risks")
    ResponseEntity<List<RiskTrend>> getRiskTrends(
            @RequestParam(defaultValue = "7") Integer days,
            @RequestParam(defaultValue = "DAILY") TimeGranularity granularity);

    /**
     * Get response time statistics
     */
    @GetMapping("/stats/response-time")
    ResponseEntity<ResponseTimeStatistics> getResponseTimeStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate);

    /**
     * Get location-based statistics
     */
    @GetMapping("/stats/location")
    ResponseEntity<LocationStatistics> getLocationStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate);

    /**
     * Get dashboard summary for admin panel
     */
    @GetMapping("/dashboard/summary")
    ResponseEntity<DashboardSummary> getDashboardSummary();

    /**
     * Record user activity for analytics
     */
    @PostMapping("/events/user-activity")
    ResponseEntity<Void> recordUserActivity(
            @RequestParam String userId,
            @RequestParam String activityType,
            @RequestBody Map<String, Object> activityData);

    /**
     * Get user engagement metrics
     */
    @GetMapping("/metrics/user-engagement/{userId}")
    ResponseEntity<UserEngagementMetrics> getUserEngagementMetrics(@PathVariable String userId);

    /**
     * Get most active areas
     */
    @GetMapping("/stats/active-areas")
    ResponseEntity<List<AreaStatistics>> getMostActiveAreas(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate);

    /**
     * Get alert type distribution
     */
    @GetMapping("/stats/alert-types")
    ResponseEntity<Map<AlertDTO.AlertType, Long>> getAlertTypeDistribution(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate);

    /**
     * Get emergency type distribution
     */
    @GetMapping("/stats/emergency-types")
    ResponseEntity<Map<EmergencyDTO.EmergencyType, Long>> getEmergencyTypeDistribution(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate);

    /**
     * Bulk record multiple events
     */
    @PostMapping("/events/bulk")
    ResponseEntity<Void> recordBulkEvents(@RequestBody List<AnalyticsEvent> events);

    /**
     * Get real-time statistics
     */
    @GetMapping("/realtime")
    ResponseEntity<RealTimeStatistics> getRealTimeStatistics();

    /**
     * Enums and DTOs for analytics
     */
    enum TimeGranularity {
        HOURLY, DAILY, WEEKLY, MONTHLY
    }

    class AlertStatistics {
        public Long totalAlerts;
        public Long activeAlerts;
        public Long resolvedAlerts;
        public Long cancelledAlerts;
        public Map<AlertDTO.AlertType, Long> byType;
        public Map<String, Long> byStatus;
        public Double averageResponseTime; // in minutes
    }

    class EmergencyStatistics {
        public Long totalEmergencies;
        public Long activeEmergencies;
        public Long resolvedEmergencies;
        public Map<EmergencyDTO.EmergencyType, Long> byType;
        public Map<String, Long> byStatus;
        public Double averageResponseTime;
        public Integer criticalEmergencies; // severity 8-10
    }

    class RiskTrend {
        public Instant date;
        public Double riskScore;
        public String location;
        public Long alertCount;
        public Long emergencyCount;
    }

    class ResponseTimeStatistics {
        public Double averageResponseTime;
        public Long fastestResponse; // in minutes
        public Long slowestResponse; // in minutes
        public Map<String, Double> byAlertType;
    }

    class LocationStatistics {
        public List<LocationSummary> locations;
        public String mostActiveLocation;
        public Double averageAlertsPerLocation;
    }

    class LocationSummary {
        public String location;
        public Double latitude;
        public Double longitude;
        public Long alertCount;
        public Long emergencyCount;
        public Double riskScore;
    }

    class DashboardSummary {
        public Long totalAlerts;
        public Long totalEmergencies;
        public Long activeUsers;
        public Double averageResponseTime;
        public List<AlertDTO> recentAlerts;
        public List<String> alertsByType;
    }

    class UserEngagementMetrics {
        public Integer alertsCreated;
        public Integer alertsResolved;
        public Double engagementScore;
        public Instant lastActivity;
    }

    class AreaStatistics {
        public String areaName;
        public Double latitude;
        public Double longitude;
        public Long alertCount;
        public Long emergencyCount;
        public Double activityScore;
    }

    class RealTimeStatistics {
        public Long activeAlerts;
        public Long activeEmergencies;
        public Long onlineUsers;
        public Double systemLoad;
    }

    class AnalyticsEvent {
        public String userId;
        public String eventType;
        public Instant timestamp;
        public Map<String, Object> data;
    }
}