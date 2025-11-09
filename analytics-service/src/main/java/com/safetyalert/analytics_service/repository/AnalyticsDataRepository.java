package com.safetyalert.analytics_service.repository;


import com.safetyalert.analytics_service.model.AnalyticsData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Analytics Data operations.
 * 
 * Provides data access methods for analytics data including
 * geospatial queries, date range queries, and aggregations.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Repository
public interface AnalyticsDataRepository extends MongoRepository<AnalyticsData, String> {

    /**
     * Find analytics data by data type
     */
    List<AnalyticsData> findByDataType(String dataType);

    /**
     * Find analytics data by date range
     */
    List<AnalyticsData> findByDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find analytics data by data type and date range
     */
    List<AnalyticsData> findByDataTypeAndDateBetween(String dataType, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find analytics data by source
     */
    List<AnalyticsData> findBySource(String source);

    /**
     * Find analytics data by status
     */
    List<AnalyticsData> findByStatus(String status);

    /**
     * Find analytics data with geospatial search
     */
    @Query("{ 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } } }")
    List<AnalyticsData> findNearbyAnalyticsData(double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find analytics data by data type and location
     */
    @Query("{ 'dataType': ?0, 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?1, ?2] }, $maxDistance: ?3 } } }")
    List<AnalyticsData> findByDataTypeAndNearbyLocation(String dataType, double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find analytics data with date range and location
     */
    @Query("{ 'date': { $gte: ?0, $lte: ?1 }, 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?2, ?3] }, $maxDistance: ?4 } } }")
    List<AnalyticsData> findByDateRangeAndLocation(LocalDateTime startDate, LocalDateTime endDate, 
                                                  double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find analytics data with tags
     */
    @Query("{ 'tags': { $in: ?0 } }")
    List<AnalyticsData> findByTagsContaining(List<String> tags);

    /**
     * Find recent analytics data
     */
    List<AnalyticsData> findTop100ByOrderByCreatedAtDesc();

    /**
     * Find analytics data by data type and status
     */
    List<AnalyticsData> findByDataTypeAndStatus(String dataType, String status);

    /**
     * Find analytics data by source and date range
     */
    List<AnalyticsData> findBySourceAndDateBetween(String source, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find analytics data with paging
     */
    Page<AnalyticsData> findByDataType(String dataType, Pageable pageable);

    /**
     * Find analytics data by date and pagination
     */
    Page<AnalyticsData> findByDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Find analytics data by data type, date range, and pagination
     */
    Page<AnalyticsData> findByDataTypeAndDateBetween(String dataType, LocalDateTime startDate, 
                                                   LocalDateTime endDate, Pageable pageable);

    /**
     * Find distinct data types
     */
    @Query(value = "{ }", fields = "{ dataType: 1 }")
    List<AnalyticsData> findDistinctDataTypes();

    /**
     * Find analytics data with metadata containing specific key-value pairs
     */
    @Query("{ 'metadata.?0': ?1 }")
    List<AnalyticsData> findByMetadataKeyAndValue(String key, Object value);

    /**
     * Delete analytics data by source and date range
     */
    @Query("{ 'source': ?0, 'date': { $gte: ?1, $lte: ?2 } }")
    void deleteBySourceAndDateRange(String source, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count analytics data by data type
     */
    long countByDataType(String dataType);

    /**
     * Count analytics data by source
     */
    long countBySource(String source);

    /**
     * Count analytics data by date range
     */
    long countByDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find analytics data with custom aggregation
     */
    @Query(value = "{ 'dataType': ?0 }", count = true)
    long countByDataTypeType(String dataType);

    /**
     * Find analytics data created by specific user
     */
    List<AnalyticsData> findByCreatedBy(String createdBy);

    /**
     * Find analytics data with specific version
     */
    List<AnalyticsData> findByVersion(String version);

    /**
     * Delete old analytics data (for cleanup)
     */
    @Query("{ 'date': { $lt: ?0 } }")
    void deleteByDateBefore(LocalDateTime cutoffDate);
}