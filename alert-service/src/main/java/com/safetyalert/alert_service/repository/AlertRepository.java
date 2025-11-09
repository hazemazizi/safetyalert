package com.safetyalert.alert_service.repository;


import com.safetyalert.alert_service.model.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for Alert entities.
 * 
 * Provides data access operations for alert management including:
 * - CRUD operations for alerts
 * - Geographic queries for location-based alerts
 * - Status and type-based filtering
 * - User-specific alert queries
 * 
 * @author MiniMax Agent
 */
@Repository
public interface AlertRepository extends MongoRepository<Alert, String> {

    /**
     * Find alerts by user ID with pagination.
     */
    @Query("{'userId': ?0, 'isActive': true}")
    Page<Alert> findByUserId(String userId, Pageable pageable);

    /**
     * Find alerts by status with pagination.
     */
    @Query("{'status': ?0, 'isActive': true}")
    Page<Alert> findByStatus(String status, Pageable pageable);

    /**
     * Find alerts by type with pagination.
     */
    @Query("{'type': ?0, 'isActive': true}")
    Page<Alert> findByType(String type, Pageable pageable);

    /**
     * Find alerts by user ID and status.
     */
    @Query("{'userId': ?0, 'status': ?1, 'isActive': true}")
    List<Alert> findByUserIdAndStatus(String userId, String status);

    /**
     * Find alerts by user ID and type.
     */
    @Query("{'userId': ?0, 'type': ?1, 'isActive': true}")
    List<Alert> findByUserIdAndType(String userId, String type);

    /**
     * Find active alerts by priority.
     */
    @Query("{'priority': ?0, 'isActive': true}")
    List<Alert> findByPriority(String priority);

    /**
     * Find alerts created within a time range.
     */
    @Query("{'createdAt': {'$gte': ?0, '$lte': ?1}, 'isActive': true}")
    List<Alert> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Find alerts by location within a radius.
     * Uses geospatial query for location-based searches.
     */
    @Query("{ 'isActive': true, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?1, ?0], ?2 / 6371] } }")
    List<Alert> findAlertsNearLocation(@Param("latitude") Double latitude, 
                                     @Param("longitude") Double longitude, 
                                     @Param("radiusKm") Double radiusKm);

    /**
     * Find alerts near a specific user location.
     */
    @Query("{ 'isActive': true, 'userId': {'$ne': ?0}, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?2, ?1], ?3 / 6371] } }")
    List<Alert> findNearbyAlerts(@Param("userId") String userId, 
                                @Param("latitude") Double latitude, 
                                @Param("longitude") Double longitude, 
                                @Param("radiusKm") Double radiusKm);

    /**
     * Find unassigned alerts within a radius.
     */
    @Query("{ 'isActive': true, 'assignedTo': null, 'status': {'$in': ['PENDING', 'ACKNOWLEDGED']}, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?1, ?0], ?2 / 6371] } }")
    List<Alert> findUnassignedAlertsNearLocation(@Param("latitude") Double latitude, 
                                               @Param("longitude") Double longitude, 
                                               @Param("radiusKm") Double radiusKm);

    /**
     * Find active alerts that need attention (high priority, recent, unassigned).
     */
    @Query("{'isActive': true, 'priority': {'$in': ['HIGH', 'CRITICAL']}, 'status': {'$in': ['PENDING', 'ACKNOWLEDGED']}, 'createdAt': {'$gte': ?0}}")
    List<Alert> findUrgentAlerts(@Param("since") LocalDateTime since);

    /**
     * Find alerts by responder assignment.
     */
    @Query("{'assignedTo': ?0, 'isActive': true}")
    List<Alert> findByAssignedTo(String responderId);

    /**
     * Find alerts that have not been updated recently.
     */
    @Query("{'isActive': true, 'status': {'$in': ['ACKNOWLEDGED', 'IN_PROGRESS']}, 'updatedAt': {'$lt': ?0}}")
    List<Alert> findStaleAlerts(@Param("threshold") LocalDateTime threshold);

    /**
     * Search alerts by text in description or tags.
     */
    @Query("{'isActive': true, '$or': [ {'description': {'$regex': ?0, '$options': 'i'}}, {'tags': ?0} ] }")
    Page<Alert> findByTextSearch(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find alerts by multiple criteria.
     */
    @Query("{'isActive': true, " +
           "'$and': [" +
           "?0 == null ? {} : {'type': ?0}, " +
           "?1 == null ? {} : {'status': ?1}, " +
           "?2 == null ? {} : {'priority': ?2}, " +
           "?3 == null ? {} : {'userId': ?3} " +
           "] }")
    Page<Alert> findAlertsByCriteria(@Param("type") String type, 
                                   @Param("status") String status, 
                                   @Param("priority") String priority, 
                                   @Param("userId") String userId, 
                                   Pageable pageable);

    /**
     * Find alerts by tags.
     */
    @Query("{'isActive': true, 'tags': {'$in': ?0}}")
    List<Alert> findByTags(List<String> tags);

    /**
     * Count alerts by status.
     */
    @Query("{'isActive': true, 'status': ?0, 'createdAt': {'$gte': ?1}}")
    Long countByStatusSince(@Param("status") String status, @Param("since") LocalDateTime since);

    /**
     * Count alerts by type and status.
     */
    @Query("{'isActive': true, 'type': ?0, 'status': ?1}")
    Long countByTypeAndStatus(@Param("type") String type, @Param("status") String status);

    /**
     * Find the most recent alerts.
     */
    @Query("{'isActive': true}")
    List<Alert> findTopRecentAlerts(Pageable pageable);

    /**
     * Find alerts by source.
     */
    @Query("{'isActive': true, 'source': ?0}")
    List<Alert> findBySource(String source);

    /**
     * Find system-generated alerts.
     */
    @Query("{'isSystemGenerated': true, 'isActive': true}")
    List<Alert> findSystemGeneratedAlerts();

    /**
     * Find alerts that need escalation.
     */
    @Query("{'isActive': true, 'status': {'$in': ['PENDING', 'ACKNOWLEDGED']}, 'createdAt': {'$lt': ?0}}")
    List<Alert> findAlertsNeedingEscalation(@Param("threshold") LocalDateTime threshold);

    /**
     * Find active alerts for a specific location area.
     */
    @Query("{'isActive': true, 'address': {'$regex': ?0, '$options': 'i'}}")
    List<Alert> findAlertsByArea(@Param("areaName") String areaName);

    /**
     * Get alert statistics for dashboard.
     */
    @Query("{'isActive': true, 'createdAt': {'$gte': ?0}}")
    List<Alert> findAlertsForStatistics(@Param("since") LocalDateTime since);

    /**
     * Find duplicate alerts (same type, similar location, recent time).
     */
    @Query("{'isActive': true, 'type': ?0, 'latitude': {'$near': ?1, '$maxDistance': 0.01}, 'longitude': {'$near': ?2, '$maxDistance': 0.01}, 'createdAt': {'$gte': ?3}}")
    List<Alert> findPotentialDuplicates(@Param("type") String type, 
                                       @Param("latitude") Double latitude, 
                                       @Param("longitude") Double longitude, 
                                       @Param("since") LocalDateTime since);

    /**
     * Find alerts by confidence score range.
     */
    @Query("{'isActive': true, 'confidenceScore': {'$gte': ?0, '$lte': ?1}}")
    List<Alert> findByConfidenceScoreRange(@Param("minScore") Double minScore, @Param("maxScore") Double maxScore);

    /**
     * Find high-confidence alerts that need review.
     */
    @Query("{'isActive': true, 'confidenceScore': {'$gte': 0.8}, 'status': 'PENDING'}")
    List<Alert> findHighConfidencePendingAlerts();

    /**
     * Custom query to find alerts with custom fields containing a value.
     */
    @Query("{'isActive': true, 'customFields.?0': ?1}")
    List<Alert> findByCustomFieldValue(@Param("fieldName") String fieldName, @Param("fieldValue") Object fieldValue);
}