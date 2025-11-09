package com.safetyalert.analytics_service.repository;


import com.safetyalert.analytics_service.model.AlertStatistics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Alert Statistics operations.
 * 
 * Provides data access methods for alert statistics including
 * filtering by type, status, date range, and location.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Repository
public interface AlertStatisticsRepository extends MongoRepository<AlertStatistics, String> {

    /**
     * Find alert statistics by alert type
     */
    List<AlertStatistics> findByAlertType(String alertType);

    /**
     * Find alert statistics by alert status
     */
    List<AlertStatistics> findByAlertStatus(String alertStatus);

    /**
     * Find alert statistics by date range
     */
    List<AlertStatistics> findByDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find alert statistics by alert type and status
     */
    List<AlertStatistics> findByAlertTypeAndAlertStatus(String alertType, String alertStatus);

    /**
     * Find alert statistics by alert type and date range
     */
    List<AlertStatistics> findByAlertTypeAndDateBetween(String alertType, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find alert statistics with geospatial search
     */
    @Query("{ 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } } }")
    List<AlertStatistics> findNearbyAlertStatistics(double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find alert statistics by aggregation period
     */
    List<AlertStatistics> findByAggregationPeriod(String aggregationPeriod);

    /**
     * Find alert statistics by date range and alert type
     */
    @Query("{ 'date': { $gte: ?0, $lte: ?1 }, 'alertType': ?2 }")
    List<AlertStatistics> findByDateRangeAndAlertType(LocalDateTime startDate, LocalDateTime endDate, String alertType);

    /**
     * Find high-resolution alert statistics
     */
    @Query("{ 'totalAlerts': { $gte: ?0 } }")
    List<AlertStatistics> findByTotalAlertsGreaterThanEqual(Integer minAlerts);

    /**
     * Find alert statistics with high resolution rate
     */
    @Query("{ 'resolutionRate': { $gte: ?0 } }")
    List<AlertStatistics> findByResolutionRateGreaterThanEqual(Double minRate);

    /**
     * Find alert statistics with specific alert type, status, and location
     */
    @Query("{ 'alertType': ?0, 'alertStatus': ?1, 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?2, ?3] }, $maxDistance: ?4 } } }")
    List<AlertStatistics> findByAlertTypeAndAlertStatusAndLocation(String alertType, String alertStatus, 
                                                                double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find recent alert statistics
     */
    List<AlertStatistics> findTop50ByOrderByCreatedAtDesc();

    /**
     * Find alert statistics with paging
     */
    Page<AlertStatistics> findByAlertType(String alertType, Pageable pageable);

    /**
     * Find alert statistics by date range with paging
     */
    Page<AlertStatistics> findByDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Find alert statistics with specific response time
     */
    @Query("{ 'averageResponseTimeMinutes': { $gte: ?0, $lte: ?1 } }")
    List<AlertStatistics> findByAverageResponseTimeBetween(Double minTime, Double maxTime);

    /**
     * Find alert statistics with escalation rate
     */
    @Query("{ 'escalationRate': { $gte: ?0 } }")
    List<AlertStatistics> findByEscalationRateGreaterThanEqual(Double minRate);

    /**
     * Count alert statistics by alert type
     */
    long countByAlertType(String alertType);

    /**
     * Count alert statistics by date range
     */
    long countByDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count alert statistics by alert type and date range
     */
    @Query("{ 'alertType': ?0, 'date': { $gte: ?1, $lte: ?2 } }")
    long countByAlertTypeAndDateRange(String alertType, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find alert statistics created by specific user
     */
    List<AlertStatistics> findByCreatedBy(String createdBy);

    /**
     * Find alert statistics by data source
     */
    List<AlertStatistics> findByDataSource(String dataSource);

    /**
     * Find alert statistics by version
     */
    List<AlertStatistics> findByVersion(String version);

    /**
     * Find alert statistics with city counts
     */
    @Query("{ 'cityCounts.0': { $exists: true } }")
    List<AlertStatistics> findWithCityData();

    /**
     * Find alert statistics with hourly distribution
     */
    @Query("{ 'hourlyDistribution.0': { $exists: true } }")
    List<AlertStatistics> findWithHourlyDistribution();

    /**
     * Find alert statistics with top resolution rates
     */
    List<AlertStatistics> findTop10ByOrderByResolutionRateDesc();

    /**
     * Find alert statistics with top escalation rates
     */
    List<AlertStatistics> findTop10ByOrderByEscalationRateDesc();

    /**
     * Find alert statistics with best response times
     */
    List<AlertStatistics> findTop10ByOrderByAverageResponseTimeMinutesAsc();

    /**
     * Delete old alert statistics
     */
    @Query("{ 'date': { $lt: ?0 } }")
    void deleteByDateBefore(LocalDateTime cutoffDate);

    /**
     * Find alert statistics by impact level (if using severity counts)
     */
    @Query("{ 'severityCounts.CRITICAL': { $gte: ?0 } }")
    List<AlertStatistics> findByHighSeverityCount(Integer minCount);
}