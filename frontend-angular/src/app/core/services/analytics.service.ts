import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { 
  Analytics, 
  TrendData, 
  DashboardMetrics,
  PaginatedResponse,
  ApiResponse,
  Location
} from '../models/types';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  constructor(private apiService: ApiService) {}

  // Dashboard Analytics
  getDashboardMetrics(): Observable<ApiResponse<DashboardMetrics>> {
    return this.apiService.get<DashboardMetrics>('/analytics/dashboard');
  }

  getRealTimeMetrics(): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/realtime');
  }

  // Alert Analytics
  getAlertAnalytics(period = '30d', filters?: any): Observable<ApiResponse<any>> {
    const params: any = { period, ...filters };
    return this.apiService.get<any>('/analytics/alerts', params);
  }

  getAlertTrends(
    startDate?: Date, 
    endDate?: Date, 
    interval: 'hour' | 'day' | 'week' | 'month' = 'day'
  ): Observable<ApiResponse<TrendData[]>> {
    const params: any = { interval };
    if (startDate) params.startDate = startDate.toISOString();
    if (endDate) params.endDate = endDate.toISOString();
    
    return this.apiService.get<TrendData[]>('/analytics/alerts/trends', params);
  }

  getAlertHeatmap(location?: Location, radius = 5): Observable<ApiResponse<any[]>> {
    const params: any = {};
    if (location) {
      params.latitude = location.latitude;
      params.longitude = location.longitude;
      params.radius = radius;
    }
    return this.apiService.get<any[]>('/analytics/alerts/heatmap', params);
  }

  getAlertSeverityDistribution(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/alerts/severity', { period });
  }

  getAlertResponseTimeAnalytics(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/alerts/response-time', { period });
  }

  getAlertResolutionAnalytics(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/alerts/resolution', { period });
  }

  // Location Analytics
  getLocationAnalytics(location?: Location, radius = 5): Observable<ApiResponse<any[]>> {
    const params: any = {};
    if (location) {
      params.latitude = location.latitude;
      params.longitude = location.longitude;
      params.radius = radius;
    }
    return this.apiService.get<any[]>('/analytics/locations', params);
  }

  getLocationTrends(
    locationId: string, 
    period = '30d'
  ): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>(`/analytics/locations/${locationId}/trends`, { period });
  }

  getLocationHotspots(minAlerts = 5, period = '30d'): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/locations/hotspots', { 
      minAlerts, 
      period 
    });
  }

  getLocationPerformance(locationId: string, period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>(`/analytics/locations/${locationId}/performance`, { period });
  }

  // User Analytics
  getUserAnalytics(userId?: string, period = '30d'): Observable<ApiResponse<any>> {
    const endpoint = userId ? `/analytics/users/${userId}` : '/analytics/users';
    return this.apiService.get<any>(endpoint, { period });
  }

  getUserEngagement(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/users/engagement', { period });
  }

  getUserActivityPatterns(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/users/patterns', { period });
  }

  getUserRetention(period = '90d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/users/retention', { period });
  }

  // System Performance Analytics
  getSystemPerformance(period = '24h'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/system/performance', { period });
  }

  getApiMetrics(period = '24h'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/system/api', { period });
  }

  getDatabaseMetrics(period = '24h'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/system/database', { period });
  }

  getWebSocketMetrics(period = '24h'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/system/websocket', { period });
  }

  // Comparative Analytics
  comparePeriods(
    metric: string, 
    startDate1: Date, 
    endDate1: Date, 
    startDate2: Date, 
    endDate2: Date
  ): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/compare', {
      metric,
      startDate1: startDate1.toISOString(),
      endDate1: endDate1.toISOString(),
      startDate2: startDate2.toISOString(),
      endDate2: endDate2.toISOString()
    });
  }

  // Predictive Analytics
  getAlertPredictions(period = '7d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/predictions/alerts', { period });
  }

  getUsagePredictions(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/predictions/usage', { period });
  }

  // Custom Analytics Queries
  runCustomQuery(query: any): Observable<ApiResponse<any>> {
    return this.apiService.post<any>('/analytics/query', query);
  }

  getAvailableMetrics(): Observable<ApiResponse<string[]>> {
    return this.apiService.get<string[]>('/analytics/metrics');
  }

  getMetricData(
    metric: string, 
    startDate?: Date, 
    endDate?: Date, 
    filters?: any
  ): Observable<ApiResponse<any[]>> {
    const params: any = { metric, ...filters };
    if (startDate) params.startDate = startDate.toISOString();
    if (endDate) params.endDate = endDate.toISOString();
    
    return this.apiService.get<any[]>(`/analytics/metrics/${metric}`, params);
  }

  // Real-time Analytics
  getRealTimeAlerts(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/realtime/alerts');
  }

  getRealTimeUsers(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/realtime/users');
  }

  getRealTimeSystemStatus(): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/realtime/system');
  }

  // Analytics Filters and Segmentation
  getAnalyticsFilters(): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/filters');
  }

  saveAnalyticsConfig(config: any): Observable<ApiResponse<any>> {
    return this.apiService.post<any>('/analytics/config', config);
  }

  getAnalyticsConfigs(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/configs');
  }

  deleteAnalyticsConfig(configId: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>(`/analytics/configs/${configId}`);
  }

  // Data Export
  exportAnalytics(
    type: 'dashboard' | 'alerts' | 'users' | 'system',
    format: 'csv' | 'json' | 'pdf' | 'excel',
    filters?: any
  ): Observable<Blob> {
    const params: any = { type, format, ...filters };
    return this.apiService.download(`/analytics/export?${new URLSearchParams(params).toString()}`);
  }

  scheduleReport(
    name: string, 
    type: string, 
    schedule: string, 
    format: string,
    recipients: string[]
  ): Observable<ApiResponse<any>> {
    return this.apiService.post<any>('/analytics/reports/schedule', {
      name,
      type,
      schedule,
      format,
      recipients
    });
  }

  getScheduledReports(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/reports/scheduled');
  }

  getReportHistory(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/reports/history');
  }

  // Chart Configuration
  getChartConfig(chartId: string): Observable<ApiResponse<any>> {
    return this.apiService.get<any>(`/analytics/charts/${chartId}`);
  }

  saveChartConfig(chartId: string, config: any): Observable<ApiResponse<any>> {
    return this.apiService.put<any>(`/analytics/charts/${chartId}`, config);
  }

  getAvailableChartTypes(): Observable<ApiResponse<string[]>> {
    return this.apiService.get<string[]>('/analytics/charts/types');
  }

  // Anomaly Detection
  detectAnomalies(metric: string, period = '7d', sensitivity = 'medium'): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/anomalies', {
      metric,
      period,
      sensitivity
    });
  }

  getAnomalyHistory(period = '30d'): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/anomalies/history', { period });
  }

  // Alerts and Notifications
  setAnalyticsAlerts(config: any): Observable<ApiResponse<any>> {
    return this.apiService.post<any>('/analytics/alerts/config', config);
  }

  getAnalyticsAlerts(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/analytics/alerts/saved');
  }

  // Data Quality
  getDataQualityMetrics(period = '24h'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/data-quality', { period });
  }

  // Performance Benchmarks
  getPerformanceBenchmarks(): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/benchmarks');
  }

  compareToBenchmarks(metrics: string[]): Observable<ApiResponse<any>> {
    return this.apiService.post<any>('/analytics/benchmarks/compare', { metrics });
  }

  // Cost Analytics
  getCostAnalytics(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/costs', { period });
  }

  // Usage Analytics
  getUsageStatistics(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/usage', { period });
  }

  getFeatureUsage(period = '30d'): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/analytics/usage/features', { period });
  }
}