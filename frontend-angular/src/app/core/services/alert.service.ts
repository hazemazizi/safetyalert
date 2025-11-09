import { Injectable } from '@angular/core';
import { Observable, BehaviorSubject } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiService } from './api.service';
import { WebSocketService } from './websocket.service';
import { 
  Alert, 
  CreateAlertRequest, 
  AlertFilters, 
  PaginatedResponse,
  ApiResponse 
} from '../models/types';

@Injectable({
  providedIn: 'root'
})
export class AlertService {
  private alertsSubject = new BehaviorSubject<Alert[]>([]);
  private activeAlertsSubject = new BehaviorSubject<Alert[]>([]);
  private selectedAlertSubject = new BehaviorSubject<Alert | null>(null);

  public alerts$ = this.alertsSubject.asObservable();
  public activeAlerts$ = this.activeAlertsSubject.asObservable();
  public selectedAlert$ = this.selectedAlertSubject.asObservable();

  constructor(
    private apiService: ApiService,
    private webSocketService: WebSocketService
  ) {
    this.setupWebSocketListeners();
  }

  private setupWebSocketListeners(): void {
    // Listen for new alerts
    this.webSocketService.onAlertNew().subscribe((alert: Alert) => {
      const currentAlerts = this.alertsSubject.value;
      this.alertsSubject.next([alert, ...currentAlerts]);
      
      if (alert.status === 'ACTIVE') {
        const currentActive = this.activeAlertsSubject.value;
        this.activeAlertsSubject.next([alert, ...currentActive]);
      }
    });

    // Listen for alert updates
    this.webSocketService.onAlertUpdate().subscribe((updatedAlert: Alert) => {
      this.updateAlertInLists(updatedAlert);
    });

    // Listen for alert deletions
    this.webSocketService.onAlertDelete().subscribe((alertId: string) => {
      this.removeAlertFromLists(alertId);
    });
  }

  private updateAlertInLists(updatedAlert: Alert): void {
    // Update in main alerts list
    const alerts = this.alertsSubject.value.map(alert => 
      alert.id === updatedAlert.id ? updatedAlert : alert
    );
    this.alertsSubject.next(alerts);

    // Update in active alerts list
    const activeAlerts = this.activeAlertsSubject.value.map(alert => 
      alert.id === updatedAlert.id ? updatedAlert : alert
    );
    
    // If alert is no longer active, remove from active list
    if (updatedAlert.status !== 'ACTIVE') {
      this.activeAlertsSubject.next(activeAlerts.filter(alert => alert.id !== updatedAlert.id));
    } else {
      this.activeAlertsSubject.next(activeAlerts);
    }

    // Update selected alert if it matches
    if (this.selectedAlertSubject.value?.id === updatedAlert.id) {
      this.selectedAlertSubject.next(updatedAlert);
    }
  }

  private removeAlertFromLists(alertId: string): void {
    // Remove from main alerts list
    const alerts = this.alertsSubject.value.filter(alert => alert.id !== alertId);
    this.alertsSubject.next(alerts);

    // Remove from active alerts list
    const activeAlerts = this.activeAlertsSubject.value.filter(alert => alert.id !== alertId);
    this.activeAlertsSubject.next(activeAlerts);

    // Clear selected alert if it matches
    if (this.selectedAlertSubject.value?.id === alertId) {
      this.selectedAlertSubject.next(null);
    }
  }

  // CRUD Operations
  getAlerts(filters?: AlertFilters, page = 1, limit = 20): Observable<ApiResponse<PaginatedResponse<Alert>>> {
    const params: any = { page, limit };
    
    if (filters) {
      if (filters.status?.length) {
        params.status = filters.status.join(',');
      }
      if (filters.severity?.length) {
        params.severity = filters.severity.join(',');
      }
      if (filters.type?.length) {
        params.type = filters.type.join(',');
      }
      if (filters.search) {
        params.search = filters.search;
      }
      if (filters.dateRange) {
        params.startDate = filters.dateRange.start.toISOString();
        params.endDate = filters.dateRange.end.toISOString();
      }
    }

    return this.apiService.get<PaginatedResponse<Alert>>('/alerts', params);
  }

  getAlertById(id: string): Observable<ApiResponse<Alert>> {
    return this.apiService.get<Alert>(`/alerts/${id}`);
  }

  createAlert(alertData: CreateAlertRequest): Observable<ApiResponse<Alert>> {
    return this.apiService.post<Alert>('/alerts', alertData);
  }

  updateAlert(id: string, updates: Partial<Alert>): Observable<ApiResponse<Alert>> {
    return this.apiService.put<Alert>(`/alerts/${id}`, updates);
  }

  deleteAlert(id: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>(`/alerts/${id}`);
  }

  // Alert Status Management
  resolveAlert(id: string, resolution?: string): Observable<ApiResponse<Alert>> {
    return this.apiService.post<Alert>(`/alerts/${id}/resolve`, { resolution });
  }

  cancelAlert(id: string, reason?: string): Observable<ApiResponse<Alert>> {
    return this.apiService.post<Alert>(`/alerts/${id}/cancel`, { reason });
  }

  acknowledgeAlert(id: string): Observable<ApiResponse<Alert>> {
    return this.apiService.post<Alert>(`/alerts/${id}/acknowledge`);
  }

  assignAlert(id: string, userIds: string[]): Observable<ApiResponse<Alert>> {
    return this.apiService.post<Alert>(`/alerts/${id}/assign`, { userIds });
  }

  // Specialized Queries
  getActiveAlerts(): Observable<ApiResponse<Alert[]>> {
    return this.apiService.get<Alert[]>('/alerts/active');
  }

  getNearbyAlerts(latitude: number, longitude: number, radius = 5): Observable<ApiResponse<Alert[]>> {
    return this.apiService.get<Alert[]>('/alerts/nearby', {
      latitude,
      longitude,
      radius
    });
  }

  getAlertStatistics(period?: 'day' | 'week' | 'month' | 'year'): Observable<ApiResponse<any>> {
    const params = period ? { period } : {};
    return this.apiService.get('/alerts/statistics', params);
  }

  getAlertsByUser(userId: string, page = 1, limit = 20): Observable<ApiResponse<PaginatedResponse<Alert>>> {
    return this.apiService.get<PaginatedResponse<Alert>>(`/alerts/user/${userId}`, { page, limit });
  }

  getAlertsBySeverity(severity: string, page = 1, limit = 20): Observable<ApiResponse<PaginatedResponse<Alert>>> {
    return this.apiService.get<PaginatedResponse<Alert>>(`/alerts/severity/${severity}`, { page, limit });
  }

  // Local State Management
  selectAlert(alert: Alert | null): void {
    this.selectedAlertSubject.next(alert);
  }

  clearSelectedAlert(): void {
    this.selectedAlertSubject.next(null);
  }

  updateFilters(filters: AlertFilters): void {
    // This would typically trigger a reload with new filters
    // Implementation depends on how filters are managed in the component
  }

  refreshAlerts(filters?: AlertFilters): Observable<ApiResponse<PaginatedResponse<Alert>>> {
    return this.getAlerts(filters);
  }

  // Utility Methods
  getAlertsByStatus(status: string): Observable<Alert[]> {
    return this.alerts$.pipe(
      map(alerts => alerts.filter(alert => alert.status === status))
    );
  }

  getAlertsBySeverity(severity: string): Observable<Alert[]> {
    return this.alerts$.pipe(
      map(alerts => alerts.filter(alert => alert.severity === severity))
    );
  }

  getAlertsByType(type: string): Observable<Alert[]> {
    return this.alerts$.pipe(
      map(alerts => alerts.filter(alert => alert.type === type))
    );
  }

  getActiveAlertsCount(): Observable<number> {
    return this.activeAlerts$.pipe(
      map(alerts => alerts.length)
    );
  }

  getCriticalAlertsCount(): Observable<number> {
    return this.alerts$.pipe(
      map(alerts => alerts.filter(alert => alert.severity === 'CRITICAL' && alert.status === 'ACTIVE').length)
    );
  }

  searchAlerts(query: string): Observable<Alert[]> {
    return this.alerts$.pipe(
      map(alerts => alerts.filter(alert => 
        alert.title.toLowerCase().includes(query.toLowerCase()) ||
        alert.description.toLowerCase().includes(query.toLowerCase()) ||
        alert.tags.some(tag => tag.toLowerCase().includes(query.toLowerCase()))
      ))
    );
  }

  // WebSocket subscription management
  subscribeToAlerts(): void {
    this.webSocketService.subscribeToAlerts();
  }

  unsubscribeFromAlerts(): void {
    this.webSocketService.unsubscribeFromAlerts();
  }

  // Export and Import
  exportAlerts(filters?: AlertFilters, format: 'csv' | 'json' | 'pdf' = 'csv'): Observable<Blob> {
    const params: any = { format };
    
    if (filters) {
      if (filters.status?.length) {
        params.status = filters.status.join(',');
      }
      if (filters.severity?.length) {
        params.severity = filters.severity.join(',');
      }
      if (filters.search) {
        params.search = filters.search;
      }
    }

    return this.apiService.download(`/alerts/export?${new URLSearchParams(params).toString()}`);
  }

  // Batch Operations
  batchUpdateAlerts(alertIds: string[], updates: Partial<Alert>): Observable<ApiResponse<Alert[]>> {
    return this.apiService.patch<Alert[]>('/alerts/batch', {
      alertIds,
      updates
    });
  }

  batchDeleteAlerts(alertIds: string[]): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/alerts/batch', { body: { alertIds } });
  }
}