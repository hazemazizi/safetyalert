import { Injectable } from '@angular/core';
import { Observable, Subject, BehaviorSubject } from 'rxjs';
import { io, Socket } from 'socket.io-client';
import { environment } from '@environments/environment';
import { WebSocketEvent, AlertEvent, SystemNotification } from '../models/types';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class WebSocketService {
  private socket: Socket | null = null;
  private connectionStatus = new BehaviorSubject<'connecting' | 'connected' | 'disconnected' | 'error'>('disconnected');
  private eventSubjects = new Map<string, Subject<any>>();

  public connectionStatus$ = this.connectionStatus.asObservable();

  constructor(private authService: AuthService) {
    this.authService.isAuthenticated$.subscribe(isAuth => {
      if (isAuth && !this.socket?.connected) {
        this.connect();
      } else if (!isAuth && this.socket?.connected) {
        this.disconnect();
      }
    });
  }

  connect(): void {
    if (this.socket?.connected) {
      return;
    }

    const token = this.authService.getToken();
    if (!token) {
      console.warn('Cannot connect WebSocket: No authentication token');
      return;
    }

    this.connectionStatus.next('connecting');

    this.socket = io(environment.wsUrl, {
      auth: {
        token: token
      },
      transports: ['websocket', 'polling'],
      timeout: 5000,
      reconnection: true,
      reconnectionAttempts: 5,
      reconnectionDelay: 1000
    });

    this.setupEventListeners();
  }

  disconnect(): void {
    if (this.socket) {
      this.socket.disconnect();
      this.socket = null;
    }
    this.connectionStatus.next('disconnected');
  }

  private setupEventListeners(): void {
    if (!this.socket) return;

    this.socket.on('connect', () => {
      console.log('WebSocket connected');
      this.connectionStatus.next('connected');
    });

    this.socket.on('disconnect', (reason) => {
      console.log('WebSocket disconnected:', reason);
      this.connectionStatus.next('disconnected');
    });

    this.socket.on('connect_error', (error) => {
      console.error('WebSocket connection error:', error);
      this.connectionStatus.next('error');
    });

    // Alert events
    this.socket.on('alert:new', (alert) => {
      this.emit('alert:new', alert);
    });

    this.socket.on('alert:update', (alert) => {
      this.emit('alert:update', alert);
    });

    this.socket.on('alert:delete', (alertId) => {
      this.emit('alert:delete', alertId);
    });

    // System notifications
    this.socket.on('system:notification', (notification) => {
      this.emit('system:notification', notification);
    });

    // User updates
    this.socket.on('user:update', (user) => {
      this.emit('user:update', user);
    });

    // Analytics updates
    this.socket.on('analytics:update', (data) => {
      this.emit('analytics:update', data);
    });

    // Health status updates
    this.socket.on('health:update', (status) => {
      this.emit('health:update', status);
    });

    // Custom events
    this.socket.onAny((eventName, data) => {
      this.emit(eventName, data);
    });
  }

  // Generic event emission
  private emit(eventName: string, data: any): void {
    if (!this.eventSubjects.has(eventName)) {
      this.eventSubjects.set(eventName, new Subject<any>());
    }
    this.eventSubjects.get(eventName)?.next(data);
  }

  // Subscribe to specific events
  on<T = any>(eventName: string): Observable<T> {
    if (!this.eventSubjects.has(eventName)) {
      this.eventSubjects.set(eventName, new Subject<T>());
    }
    return this.eventSubjects.get(eventName)!.asObservable();
  }

  // Specific event observables
  onAlertNew(): Observable<any> {
    return this.on<any>('alert:new');
  }

  onAlertUpdate(): Observable<any> {
    return this.on<any>('alert:update');
  }

  onAlertDelete(): Observable<string> {
    return this.on<string>('alert:delete');
  }

  onSystemNotification(): Observable<any> {
    return this.on<any>('system:notification');
  }

  onUserUpdate(): Observable<any> {
    return this.on<any>('user:update');
  }

  onAnalyticsUpdate(): Observable<any> {
    return this.on<any>('analytics:update');
  }

  onHealthUpdate(): Observable<any> {
    return this.on<any>('health:update');
  }

  // Send events to server
  emitEvent(eventName: string, data: any): void {
    if (this.socket?.connected) {
      this.socket.emit(eventName, data);
    } else {
      console.warn('Cannot emit event: WebSocket not connected');
    }
  }

  // Subscribe to specific user alerts
  subscribeToAlerts(): void {
    this.emitEvent('alerts:subscribe', {});
  }

  unsubscribeFromAlerts(): void {
    this.emitEvent('alerts:unsubscribe', {});
  }

  // Subscribe to specific location updates
  subscribeToLocation(latitude: number, longitude: number, radius: number): void {
    this.emitEvent('location:subscribe', { latitude, longitude, radius });
  }

  unsubscribeFromLocation(): void {
    this.emitEvent('location:unsubscribe', {});
  }

  // Subscribe to user-specific updates
  subscribeToUser(): void {
    this.emitEvent('user:subscribe', {});
  }

  unsubscribeFromUser(): void {
    this.emitEvent('user:unsubscribe', {});
  }

  // Utility methods
  isConnected(): boolean {
    return this.socket?.connected || false;
  }

  getConnectionStatus(): string {
    return this.connectionStatus.value;
  }

  // Clean up event subjects when no longer needed
  removeEventSubject(eventName: string): void {
    const subject = this.eventSubjects.get(eventName);
    if (subject) {
      subject.complete();
      this.eventSubjects.delete(eventName);
    }
  }

  // Clean up all event subjects
  cleanup(): void {
    this.eventSubjects.forEach((subject) => {
      subject.complete();
    });
    this.eventSubjects.clear();
  }

  // Get current connection status
  getStatus(): 'connecting' | 'connected' | 'disconnected' | 'error' {
    return this.connectionStatus.value;
  }
}