package com.safetyalert.analytics_service.repository;


import com.safetyalert.analytics_service.model.DashboardMetrics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Dashboard Metrics operations.
 * 
 * Provides data access methods for dashboard metrics including
 * real-time KPIs, performance metrics, and trend indicators.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Repository
public interface DashboardMetricsRepository extends MongoRepository<DashboardMetrics, String> {

    /**
     * Find dashboard metrics by dashboard type
     */
    List<DashboardMetrics> findByDashboardType(String dashboardType);

    /**
     * Find dashboard metrics by metric category
     */
    List<DashboardMetrics> findByMetricCategory(String metricCategory);

    /**
     * Find dashboard metrics by date range
     */
    List<DashboardMetrics> findByDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find dashboard metrics by dashboard type and metric category
     */
    List<DashboardMetrics> findByDashboardTypeAndMetricCategory(String dashboardType, String metricCategory);

    /**
     * Find dashboard metrics with geospatial search
     */
    @Query("{ 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } } }")
    List<DashboardMetrics> findNearbyDashboardMetrics(double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find real-time dashboard metrics
     */
    List<DashboardMetrics> findByRefreshIntervalOrderByCreatedAtDesc(String refreshInterval);

    /**
     * Find dashboard metrics by system status
     */
    List<DashboardMetrics> findBySystemStatus(String systemStatus);

    /**
     * Find critical dashboard metrics
     */
    @Query("{ 'systemStatus': 'CRITICAL' }")
    List<DashboardMetrics> findCriticalDashboardMetrics();

    /**
     * Find dashboard metrics by aggregation level
     */
    List<DashboardMetrics> findByAggregationLevel(String aggregationLevel);

    /**
     * Find dashboard metrics with high alert counts
     */
    @Query("{ 'totalAlerts': { $gte: ?0 } }")
    List<DashboardMetrics> findByTotalAlertsGreaterThanEqual(Integer minAlerts);

    /**
     * Find dashboard metrics with high resolution rates
     */
    @Query("{ 'alertResolutionRate': { $gte: ?0 } }")
    List<DashboardMetrics> findByAlertResolutionRateGreaterThanEqual(Double minRate);

    /**
     * Find dashboard metrics with low response times
     */
    @Query("{ 'averageResponseTime': { $lte: ?0 } }")
    List<DashboardMetrics> findByAverageResponseTimeLessThanEqual(Double maxTime);

    /**
     * Find dashboard metrics with high system health scores
     */
    @Query("{ 'systemHealthScore': { $gte: ?0 } }")
    List<DashboardMetrics> findBySystemHealthScoreGreaterThanEqual(Integer minScore);

    /**
     * Find dashboard metrics with increasing alert trends
     */
    @Query("{ 'alertTrendChange': { $gte: ?0 } }")
    List<DashboardMetrics> findByAlertTrendChangeGreaterThanEqual(Double minChange);

    /**
     * Find recent dashboard metrics
     */
    List<DashboardMetrics> findTop10ByOrderByCreatedAtDesc();

    /**
     * Find dashboard metrics with paging
     */
    Page<DashboardMetrics> findByDashboardType(String dashboardType, Pageable pageable);

    /**
     * Find dashboard metrics by date range with paging
     */
    Page<DashboardMetrics> findByDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Find dashboard metrics by dashboard type and status
     */
    List<DashboardMetrics> findByDashboardTypeAndSystemStatus(String dashboardType, String systemStatus);

    /**
     * Find operational dashboard metrics
     */
    List<DashboardMetrics> findByDashboardTypeAndMetricCategoryOrderByCreatedAtDesc(String dashboardType, String metricCategory);

    /**
     * Find dashboard metrics by location and date range
     */
    @Query("{ 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } }, 'date': { $gte: ?3, $lte: ?4 } }")
    List<DashboardMetrics> findByLocationAndDateRange(double longitude, double latitude, double maxDistanceMeters,
                                                    LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find dashboard metrics with specific KPI
     */
    @Query("{ 'kpis.?0': { $exists: true } }")
    List<DashboardMetrics> findByKpiExists(String kpiKey);

    /**
     * Find dashboard metrics with performance issues
     */
    @Query("{ '$or': [{ 'systemStatus': 'WARNING' }, { 'systemHealthScore': { $lt: 70 } }, { 'averageResponseTime': { $gt: 30 } }] }")
    List<DashboardMetrics> findPerformanceIssues();

    /**
     * Count dashboard metrics by dashboard type
     */
    long countByDashboardType(String dashboardType);

    /**
     * Count dashboard metrics by system status
     */
    long countBySystemStatus(String systemStatus);

    /**
     * Count dashboard metrics by date range
     */
    long countByDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count critical dashboard metrics
     */
    @Query("{ 'systemStatus': 'CRITICAL' }")
    long countCriticalDashboardMetrics();

    /**
     * Find dashboard metrics by created by user
     */
    List<DashboardMetrics> findByCreatedBy(String createdBy);

    /**
     * Find dashboard metrics by data source
     */
    List<DashboardMetrics> findByDataSource(String dataSource);

    /**
     * Find dashboard metrics by version
     */
    List<DashboardMetrics> findByVersion(String version);

    /**
     * Find dashboard metrics with top alert counts
     */
    List<DashboardMetrics> findTop10ByOrderByTotalAlertsDesc();

    /**
     * Find dashboard metrics with best resolution rates
     */
    List<DashboardMetrics> findTop10ByOrderByAlertResolutionRateDesc();

    /**
     * Find dashboard metrics with fastest response times
     */
    List<DashboardMetrics> findTop10ByOrderByAverageResponseTimeAsc();

    /**
     * Find dashboard metrics with highest health scores
     */
    List<DashboardMetrics> findTop10ByOrderBySystemHealthScoreDesc();

    /**
     * Find dashboard metrics with increasing trends
     */
    List<DashboardMetrics> findByTrendDirectionOrderByAlertTrendChangeDesc(String trendDirection);

    /**
     * Find dashboard metrics with hotspot locations
     */
    @Query("{ 'hotspotLocation': { $exists: true, $ne: null } }")
    List<DashboardMetrics> findWithHotspotLocations();

    /**
     * Find dashboard metrics with period comparisons
     */
    @Query("{ 'periodComparison.0': { $exists: true } }")
    List<DashboardMetrics> findWithPeriodComparisons();

    /**
     * Find dashboard metrics with target comparisons
     */
    @Query("{ 'targetComparison.0': { $exists: true } }")
    List<DashboardMetrics> findWithTargetComparisons();

    /**
     * Find executive dashboard metrics with KPIs
     */
    @Query("{ 'dashboardType': 'EXECUTIVE', 'kpis.0': { $exists: true } }")
    List<DashboardMetrics> findExecutiveWithKpis();

    /**
     * Find real-time dashboard metrics with active users
     */
    @Query("{ 'refreshInterval': 'REAL_TIME', 'activeUsers': { $exists: true } }")
    List<DashboardMetrics> findRealTimeWithActiveUsers();

    /**
     * Delete old dashboard metrics
     */
    @Query("{ 'date': { $lt: ?0 } }")
    void deleteByDateBefore(LocalDateTime cutoffDate);

    /**
     * Find dashboard metrics requiring attention
     */
    @Query("{ '$or': [{ 'systemStatus': 'CRITICAL' }, { 'systemHealthScore': { $lt: 50 } }, { 'activeAlerts': { $gt: 50 } }] }")
    List<DashboardMetrics> findRequiringAttention();

    /**
     * Find dashboard metrics with resource metrics
     */
    @Query("{ 'resourceMetrics.0': { $exists: true } }")
    List<DashboardMetrics> findWithResourceMetrics();

    /**
     * Find dashboard metrics with service performance data
     */
    @Query("{ 'servicePerformance.0': { $exists: true } }")
    List<DashboardMetrics> findWithServicePerformance();
}