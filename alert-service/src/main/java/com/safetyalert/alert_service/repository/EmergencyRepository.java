package com.safetyalert.alert_service.repository;


import com.safetyalert.alert_service.model.Emergency;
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
 * MongoDB repository for Emergency entities.
 * 
 * Provides data access operations for emergency management including:
 * - CRUD operations for emergencies
 * - Geographic queries for location-based emergencies
 * - SOS signal processing
 * - Escalation tracking
 * - Emergency responder assignments
 * 
 * @author MiniMax Agent
 */
@Repository
public interface EmergencyRepository extends MongoRepository<Emergency, String> {

    /**
     * Find emergencies by user ID with pagination.
     */
    @Query("{'userId': ?0, 'isActive': true}")
    Page<Emergency> findByUserId(String userId, Pageable pageable);

    /**
     * Find emergencies by status with pagination.
     */
    @Query("{'status': ?0, 'isActive': true}")
    Page<Emergency> findByStatus(String status, Pageable pageable);

    /**
     * Find emergencies by type with pagination.
     */
    @Query("{'type': ?0, 'isActive': true}")
    Page<Emergency> findByType(String type, Pageable pageable);

    /**
     * Find active SOS emergencies.
     */
    @Query("{'type': 'SOS', 'status': {'$in': ['ACTIVE', 'DISPATCHED']}, 'isActive': true}")
    List<Emergency> findActiveSOS();

    /**
     * Find emergencies by user ID and status.
     */
    @Query("{'userId': ?0, 'status': ?1, 'isActive': true}")
    List<Emergency> findByUserIdAndStatus(String userId, String status);

    /**
     * Find emergencies by user ID and type.
     */
    @Query("{'userId': ?0, 'type': ?1, 'isActive': true}")
    List<Emergency> findByUserIdAndType(String userId, String type);

    /**
     * Find emergencies by priority.
     */
    @Query("{'priority': ?0, 'isActive': true}")
    List<Emergency> findByPriority(String priority);

    /**
     * Find emergencies by severity.
     */
    @Query("{'severity': ?0, 'isActive': true}")
    List<Emergency> findBySeverity(String severity);

    /**
     * Find emergencies created within a time range.
     */
    @Query("{'createdAt': {'$gte': ?0, '$lte': ?1}, 'isActive': true}")
    List<Emergency> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Find emergencies by location within a radius.
     * Uses geospatial query for location-based searches.
     */
    @Query("{ 'isActive': true, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?1, ?0], ?2 / 6371] } }")
    List<Emergency> findEmergenciesNearLocation(@Param("latitude") Double latitude, 
                                              @Param("longitude") Double longitude, 
                                              @Param("radiusKm") Double radiusKm);

    /**
     * Find emergencies near a specific user location.
     */
    @Query("{ 'isActive': true, 'userId': {'$ne': ?0}, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?2, ?1], ?3 / 6371] } }")
    List<Emergency> findNearbyEmergencies(@Param("userId") String userId, 
                                        @Param("latitude") Double latitude, 
                                        @Param("longitude") Double longitude, 
                                        @Param("radiusKm") Double radiusKm);

    /**
     * Find unassigned emergencies within a radius.
     */
    @Query("{ 'isActive': true, 'assignedResponder': null, 'status': {'$in': ['ACTIVE', 'DISPATCHED']}, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?1, ?0], ?2 / 6371] } }")
    List<Emergency> findUnassignedEmergenciesNearLocation(@Param("latitude") Double latitude, 
                                                         @Param("longitude") Double longitude, 
                                                         @Param("radiusKm") Double radiusKm);

    /**
     * Find urgent emergencies that need immediate attention.
     */
    @Query("{'isActive': true, 'priority': {'$in': ['URGENT', 'CRITICAL']}, 'status': {'$in': ['ACTIVE', 'DISPATCHED']}, 'createdAt': {'$gte': ?0}}")
    List<Emergency> findUrgentEmergencies(@Param("since") LocalDateTime since);

    /**
     * Find emergencies by responder assignment.
     */
    @Query("{'assignedResponder': ?0, 'isActive': true}")
    List<Emergency> findByAssignedResponder(String responderId);

    /**
     * Find emergencies by escalation level.
     */
    @Query("{'escalationLevel': ?0, 'isActive': true}")
    List<Emergency> findByEscalationLevel(Integer escalationLevel);

    /**
     * Find emergencies that need escalation.
     */
    @Query("{'isActive': true, 'status': 'ACTIVE', 'escalationLevel': {'$lt': 2}, 'createdAt': {'$lt': ?0}}")
    List<Emergency> findEmergenciesNeedingEscalation(@Param("threshold") LocalDateTime threshold);

    /**
     * Find emergencies by source.
     */
    @Query("{'isActive': true, 'source': ?0}")
    List<Emergency> findBySource(String source);

    /**
     * Find emergencies by SOS type.
     */
    @Query("{'isActive': true, 'sosType': ?0}")
    List<Emergency> findBySosType(String sosType);

    /**
     * Find system-generated emergencies.
     */
    @Query("{'isSystemGenerated': true, 'isActive': true}")
    List<Emergency> findSystemGeneratedEmergencies();

    /**
     * Find mock emergencies.
     */
    @Query("{'isMockEmergency': true, 'isActive': true}")
    List<Emergency> findMockEmergencies();

    /**
     * Find emergencies by address area.
     */
    @Query("{'isActive': true, 'address': {'$regex': ?0, '$options': 'i'}}")
    List<Emergency> findEmergenciesByArea(@Param("areaName") String areaName);

    /**
     * Find emergencies that have not been acknowledged recently.
     */
    @Query("{'isActive': true, 'status': 'ACTIVE', 'acknowledgedAt': null, 'createdAt': {'$lt': ?0}}")
    List<Emergency> findUnacknowledgedEmergencies(@Param("threshold") LocalDateTime threshold);

    /**
     * Find emergencies that have not been dispatched.
     */
    @Query("{'isActive': true, 'status': 'ACTIVE', 'dispatchedAt': null}")
    List<Emergency> findUndispatchedEmergencies();

    /**
     * Find emergencies that need response time tracking.
     */
    @Query("{'isActive': true, 'status': {'$in': ['ACTIVE', 'DISPATCHED']}, 'estimatedResponseTime': {'$ne': null}}")
    List<Emergency> findEmergenciesWithResponseTime();

    /**
     * Count emergencies by status and time range.
     */
    @Query("{'isActive': true, 'status': ?0, 'createdAt': {'$gte': ?1, '$lte': ?2}}")
    Long countByStatusInTimeRange(@Param("status") String status, 
                                 @Param("startTime") LocalDateTime startTime, 
                                 @Param("endTime") LocalDateTime endTime);

    /**
     * Count SOS emergencies by status.
     */
    @Query("{'type': 'SOS', 'isActive': true, 'status': ?0}")
    Long countSOSByStatus(@Param("status") String status);

    /**
     * Find recent emergencies for dashboard.
     */
    @Query("{'isActive': true, 'createdAt': {'$gte': ?0}}")
    List<Emergency> findRecentEmergencies(@Param("since") LocalDateTime since);

    /**
     * Find emergencies by priority and status.
     */
    @Query("{'isActive': true, 'priority': ?0, 'status': ?1}")
    List<Emergency> findByPriorityAndStatus(@Param("priority") String priority, @Param("status") String status);

    /**
     * Find emergencies that need immediate dispatch.
     */
    @Query("{'isActive': true, 'status': 'ACTIVE', 'priority': {'$in': ['CRITICAL', 'URGENT']}, 'createdAt': {'$lt': ?0}}")
    List<Emergency> findEmergenciesForImmediateDispatch(@Param("threshold") LocalDateTime threshold);

    /**
     * Find emergencies by medical info.
     */
    @Query("{'isActive': true, 'medicalInfo.allergies': {'$exists': true, '$ne': []}}")
    List<Emergency> findEmergenciesWithMedicalInfo();

    /**
     * Find emergencies with contact information.
     */
    @Query("{'isActive': true, 'contactInfo.primaryContact': {'$exists': true}}")
    List<Emergency> findEmergenciesWithContactInfo();

    /**
     * Find high-severity emergencies that need escalation.
     */
    @Query("{'isActive': true, 'severity': {'$in': ['SEVERE', 'CRITICAL']}, 'escalationLevel': {'$lt': 1}}")
    List<Emergency> findHighSeverityEmergencies();

    /**
     * Find emergencies by response time comparison.
     */
    @Query("{'isActive': true, 'actualResponseTime': {'$gt': '$estimatedResponseTime'}}")
    List<Emergency> findEmergenciesWithDelayedResponse();

    /**
     * Find emergencies by incident details.
     */
    @Query("{'isActive': true, 'incidentDetails.incidentType': ?0}")
    List<Emergency> findByIncidentType(@Param("incidentType") String incidentType);

    /**
     * Find emergencies with evidence.
     */
    @Query("{'isActive': true, 'incidentDetails.evidence': {'$exists': true, '$ne': []}}")
    List<Emergency> findEmergenciesWithEvidence();

    /**
     * Find emergencies requiring follow-up actions.
     */
    @Query("{'isActive': true, 'incidentDetails.followUpActions': {'$exists': true, '$ne': []}}")
    List<Emergency> findEmergenciesWithFollowUpActions();

    /**
     * Find active emergencies for a specific user location radius.
     */
    @Query("{ 'isActive': true, 'userId': ?0, 'latitude': {'$exists': true}, 'longitude': {'$exists': true}, '$geoWithin': { '$centerSphere': [[?2, ?1], ?3 / 6371] } }")
    List<Emergency> findUserEmergenciesInRadius(@Param("userId") String userId, 
                                               @Param("latitude") Double latitude, 
                                               @Param("longitude") Double longitude, 
                                               @Param("radiusKm") Double radiusKm);

    /**
     * Find emergencies by tags.
     */
    @Query("{'isActive': true, 'tags': {'$in': ?0}}")
    List<Emergency> findByTags(List<String> tags);

    /**
     * Find duplicate emergencies (same type, similar location, recent time).
     */
    @Query("{'isActive': true, 'type': ?0, 'latitude': {'$near': ?1, '$maxDistance': 0.01}, 'longitude': {'$near': ?2, '$maxDistance': 0.01}, 'createdAt': {'$gte': ?3}}")
    List<Emergency> findPotentialDuplicateEmergencies(@Param("type") String type, 
                                                     @Param("latitude") Double latitude, 
                                                     @Param("longitude") Double longitude, 
                                                     @Param("since") LocalDateTime since);

    /**
     * Find emergencies with custom fields.
     */
    @Query("{'isActive': true, 'customFields.?0': {'$exists': true}}")
    List<Emergency> findEmergenciesWithCustomField(@Param("fieldName") String fieldName);

    /**
     * Find emergencies with estimated response time that is critical.
     */
    @Query("{'isActive': true, 'estimatedResponseTime': {'$lte': 5}, 'status': {'$in': ['ACTIVE', 'DISPATCHED']}}")
    List<Emergency> findCriticalResponseTimeEmergencies();

    /**
     * Find most recent emergencies for a responder.
     */
    @Query("{'assignedResponder': ?0, 'isActive': true, 'status': {'$in': ['DISPATCHED', 'RESPONDED']}}")
    List<Emergency> findRecentEmergenciesForResponder(@Param("responderId") String responderId);
}