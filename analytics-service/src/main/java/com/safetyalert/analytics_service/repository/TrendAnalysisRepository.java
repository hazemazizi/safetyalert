package com.safetyalert.analytics_service.repository;


import com.safetyalert.analytics_service.model.TrendAnalysis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Trend Analysis operations.
 * 
 * Provides data access methods for trend analysis including
 * pattern analysis, anomaly detection, and predictive analytics.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Repository
public interface TrendAnalysisRepository extends MongoRepository<TrendAnalysis, String> {

    /**
     * Find trend analysis by analysis type
     */
    List<TrendAnalysis> findByAnalysisType(String analysisType);

    /**
     * Find trend analysis by subject
     */
    List<TrendAnalysis> findBySubject(String subject);

    /**
     * Find trend analysis by date range
     */
    List<TrendAnalysis> findByDateRangeStartBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find trend analysis by analysis type and subject
     */
    List<TrendAnalysis> findByAnalysisTypeAndSubject(String analysisType, String subject);

    /**
     * Find trend analysis with geospatial search
     */
    @Query("{ 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } } }")
    List<TrendAnalysis> findNearbyTrendAnalysis(double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find trend analysis by impact level
     */
    List<TrendAnalysis> findByImpactLevel(String impactLevel);

    /**
     * Find trend analysis by analysis method
     */
    List<TrendAnalysis> findByAnalysisMethod(String analysisMethod);

    /**
     * Find trend analysis by status
     */
    List<TrendAnalysis> findByStatus(String status);

    /**
     * Find completed trend analysis
     */
    List<TrendAnalysis> findByStatusOrderByCreatedAtDesc(String status);

    /**
     * Find trend analysis with high pattern confidence
     */
    @Query("{ 'patternConfidence': { $gte: ?0 } }")
    List<TrendAnalysis> findByPatternConfidenceGreaterThanEqual(Double minConfidence);

    /**
     * Find trend analysis with high anomaly confidence
     */
    @Query("{ 'anomalyConfidence': { $gte: ?0 } }")
    List<TrendAnalysis> findByAnomalyConfidenceGreaterThanEqual(Double minConfidence);

    /**
     * Find trend analysis with high prediction confidence
     */
    @Query("{ 'predictionConfidence': { $gte: ?0 } }")
    List<TrendAnalysis> findByPredictionConfidenceGreaterThanEqual(Double minConfidence);

    /**
     * Find critical trend analysis
     */
    @Query("{ 'impactLevel': { $in: ['HIGH', 'CRITICAL'] } }")
    List<TrendAnalysis> findCriticalTrendAnalysis();

    /**
     * Find trend analysis with specific patterns
     */
    @Query("{ 'identifiedPatterns': { $in: ?0 } }")
    List<TrendAnalysis> findByIdentifiedPatternsContaining(List<String> patterns);

    /**
     * Find trend analysis with specific anomalies
     */
    @Query("{ 'anomalies': { $in: ?0 } }")
    List<TrendAnalysis> findByAnomaliesContaining(List<String> anomalies);

    /**
     * Find trend analysis with specific predictions
     */
    @Query("{ 'predictions': { $in: ?0 } }")
    List<TrendAnalysis> findByPredictionsContaining(List<String> predictions);

    /**
     * Find recent trend analysis
     */
    List<TrendAnalysis> findTop20ByOrderByCreatedAtDesc();

    /**
     * Find trend analysis with paging
     */
    Page<TrendAnalysis> findByAnalysisType(String analysisType, Pageable pageable);

    /**
     * Find trend analysis by impact level with paging
     */
    Page<TrendAnalysis> findByImpactLevel(String impactLevel, Pageable pageable);

    /**
     * Find trend analysis by date range with paging
     */
    Page<TrendAnalysis> findByDateRangeStartBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Find trend analysis with specific date range and analysis type
     */
    @Query("{ 'dateRange.start': { $gte: ?0, $lte: ?1 }, 'analysisType': ?2 }")
    List<TrendAnalysis> findByDateRangeAndAnalysisType(LocalDateTime startDate, LocalDateTime endDate, String analysisType);

    /**
     * Find trend analysis by analysis type, subject, and impact level
     */
    List<TrendAnalysis> findByAnalysisTypeAndSubjectAndImpactLevel(String analysisType, String subject, String impactLevel);

    /**
     * Find trend analysis by location and date range
     */
    @Query("{ 'location.coordinates': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } }, 'dateRange.start': { $gte: ?3, $lte: ?4 } }")
    List<TrendAnalysis> findByLocationAndDateRange(double longitude, double latitude, double maxDistanceMeters, 
                                                 LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count trend analysis by analysis type
     */
    long countByAnalysisType(String analysisType);

    /**
     * Count trend analysis by impact level
     */
    long countByImpactLevel(String impactLevel);

    /**
     * Count trend analysis by date range
     */
    @Query("{ 'dateRange.start': { $gte: ?0, $lte: ?1 } }")
    long countByDateRangeStartBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Count completed trend analysis by analysis type
     */
    @Query("{ 'analysisType': ?0, 'status': ?1 }")
    long countByAnalysisTypeAndStatus(String analysisType, String status);

    /**
     * Find trend analysis created by specific user
     */
    List<TrendAnalysis> findByCreatedBy(String createdBy);

    /**
     * Find trend analysis by data source
     */
    List<TrendAnalysis> findByDataSource(String dataSource);

    /**
     * Find trend analysis by version
     */
    List<TrendAnalysis> findByVersion(String version);

    /**
     * Find machine learning trend analysis
     */
    List<TrendAnalysis> findByAnalysisMethodOrderByCreatedAtDesc(String analysisMethod);

    /**
     * Find pattern recognition analysis
     */
    List<TrendAnalysis> findByAnalysisTypeAndStatusOrderByCreatedAtDesc(String analysisType, String status);

    /**
     * Find anomaly detection analysis
     */
    List<TrendAnalysis> findByAnalysisTypeOrderByAnomalyConfidenceDesc(String analysisType);

    /**
     * Find predictive analysis with high confidence
     */
    List<TrendAnalysis> findByAnalysisTypeAndPredictionConfidenceGreaterThanEqualOrderByPredictionConfidenceDesc(
        String analysisType, Double minConfidence);

    /**
     * Find trend analysis with specific tags
     */
    @Query("{ 'tags': { $in: ?0 } }")
    List<TrendAnalysis> findByTagsContaining(List<String> tags);

    /**
     * Find trend analysis with affected areas
     */
    @Query("{ 'affectedAreas': { $in: ?0 } }")
    List<TrendAnalysis> findByAffectedAreasContaining(List<String> affectedAreas);

    /**
     * Delete old trend analysis
     */
    @Query("{ 'dateRange.start': { $lt: ?0 } }")
    void deleteByDateRangeStartBefore(LocalDateTime cutoffDate);

    /**
     * Find processing trend analysis
     */
    List<TrendAnalysis> findByStatusOrderByCreatedAtAsc(String status);

    /**
     * Find high-impact trend analysis with recommendations
     */
    @Query("{ 'impactLevel': { $in: ['HIGH', 'CRITICAL'] }, 'recommendations.0': { $exists: true } }")
    List<TrendAnalysis> findHighImpactWithRecommendations();
}