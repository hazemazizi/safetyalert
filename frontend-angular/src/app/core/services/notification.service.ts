import { Injectable } from '@angular/core';
import { Subject, BehaviorSubject } from 'rxjs';
import { Notification } from '../models/types';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private notificationsSubject = new BehaviorSubject<Notification[]>([]);
  private notificationSubject = new Subject<Notification>();

  public notifications$ = this.notificationsSubject.asObservable();
  public notification$ = this.notificationSubject.asObservable();

  private maxNotifications = 100;
  private defaultDuration = 5000;

  constructor() {}

  show(
    type: 'success' | 'error' | 'warning' | 'info',
    title: string,
    message: string,
    options: {
      duration?: number;
      dismissible?: boolean;
      action?: { label: string; handler: () => void };
    } = {}
  ): string {
    const notification: Notification = {
      id: this.generateId(),
      type,
      title,
      message,
      duration: options.duration ?? this.defaultDuration,
      dismissible: options.dismissible ?? true,
      action: options.action
    };

    // Add to notifications array
    const currentNotifications = this.notificationsSubject.value;
    const updatedNotifications = [notification, ...currentNotifications];

    // Keep only max notifications
    if (updatedNotifications.length > this.maxNotifications) {
      updatedNotifications.splice(this.maxNotifications);
    }

    this.notificationsSubject.next(updatedNotifications);
    this.notificationSubject.next(notification);

    // Auto-dismiss if duration is set
    if (notification.duration && notification.duration > 0) {
      setTimeout(() => {
        this.dismiss(notification.id);
      }, notification.duration);
    }

    return notification.id;
  }

  success(title: string, message: string, options?: any): string {
    return this.show('success', title, message, options);
  }

  error(title: string, message: string, options?: any): string {
    // Errors don't auto-dismiss by default
    const defaultOptions = { duration: 0, dismissible: true };
    return this.show('error', title, message, { ...defaultOptions, ...options });
  }

  warning(title: string, message: string, options?: any): string {
    return this.show('warning', title, message, options);
  }

  info(title: string, message: string, options?: any): string {
    return this.show('info', title, message, options);
  }

  dismiss(id: string): void {
    const currentNotifications = this.notificationsSubject.value;
    const updatedNotifications = currentNotifications.filter(n => n.id !== id);
    this.notificationsSubject.next(updatedNotifications);
  }

  clear(): void {
    this.notificationsSubject.next([]);
  }

  clearByType(type: 'success' | 'error' | 'warning' | 'info'): void {
    const currentNotifications = this.notificationsSubject.value;
    const updatedNotifications = currentNotifications.filter(n => n.type !== type);
    this.notificationsSubject.next(updatedNotifications);
  }

  // WebSocket notification integration
  showFromWebSocket(data: any): void {
    let type: 'success' | 'error' | 'warning' | 'info' = 'info';
    let title = 'System Notification';
    let message = '';

    if (data.type === 'alert:new') {
      type = 'info';
      title = 'New Alert';
      message = `Alert created: ${data.data.title}`;
    } else if (data.type === 'alert:update') {
      type = 'info';
      title = 'Alert Updated';
      message = `Alert updated: ${data.data.title}`;
    } else if (data.type === 'system:maintenance') {
      type = 'warning';
      title = 'System Maintenance';
      message = 'System maintenance is scheduled. Please save your work.';
    } else if (data.type === 'system:error') {
      type = 'error';
      title = 'System Error';
      message = 'An error occurred. Please try again or contact support.';
    } else {
      message = JSON.stringify(data);
    }

    this.show(type, title, message, {
      duration: 10000,
      dismissible: true
    });
  }

  // API Error handling
  showApiError(error: any, context?: string): void {
    let message = 'An error occurred';
    let title = 'Error';

    if (error?.error?.message) {
      message = error.error.message;
    } else if (error?.message) {
      message = error.message;
    } else if (typeof error === 'string') {
      message = error;
    }

    if (context) {
      title = `${context} Error`;
    }

    this.error(title, message);
  }

  // Success confirmations
  showSaveSuccess(entity: string): void {
    this.success('Success', `${entity} saved successfully`);
  }

  showDeleteSuccess(entity: string): void {
    this.success('Success', `${entity} deleted successfully`);
  }

  showUpdateSuccess(entity: string): void {
    this.success('Success', `${entity} updated successfully`);
  }

  showCreateSuccess(entity: string): void {
    this.success('Success', `${entity} created successfully`);
  }

  // Validation errors
  showValidationError(field: string, message: string): void {
    this.error('Validation Error', `${field}: ${message}`);
  }

  showFormErrors(errors: Record<string, string>): void {
    const errorMessages = Object.entries(errors)
      .map(([field, message]) => `${field}: ${message}`)
      .join('\n');
    
    this.error('Form Validation', errorMessages);
  }

  // Network errors
  showNetworkError(): void {
    this.error('Network Error', 'Please check your internet connection and try again');
  }

  showServerError(): void {
    this.error('Server Error', 'The server is temporarily unavailable. Please try again later');
  }

  showUnauthorizedError(): void {
    this.error('Unauthorized', 'You are not authorized to perform this action');
  }

  showForbiddenError(): void {
    this.error('Forbidden', 'Access denied. Please contact your administrator');
  }

  showNotFoundError(): void {
    this.error('Not Found', 'The requested resource was not found');
  }

  // Progress notifications
  showProgress(message: string): string {
    return this.info('Processing', message, {
      duration: 0,
      dismissible: false
    });
  }

  updateProgress(id: string, message: string): void {
    const notifications = this.notificationsSubject.value;
    const notification = notifications.find(n => n.id === id);
    
    if (notification) {
      notification.message = message;
      this.notificationsSubject.next([...notifications]);
    }
  }

  completeProgress(id: string, successMessage: string): void {
    this.updateProgress(id, successMessage);
    setTimeout(() => this.dismiss(id), 2000);
  }

  failProgress(id: string, errorMessage: string): void {
    this.updateProgress(id, errorMessage);
    setTimeout(() => this.dismiss(id), 5000);
  }

  // Configuration methods
  setDefaultDuration(duration: number): void {
    this.defaultDuration = duration;
  }

  setMaxNotifications(max: number): void {
    this.maxNotifications = max;
  }

  // Utility methods
  private generateId(): string {
    return Date.now().toString(36) + Math.random().toString(36).substr(2);
  }

  getNotifications(): Notification[] {
    return this.notificationsSubject.value;
  }

  getNotificationsByType(type: 'success' | 'error' | 'warning' | 'info'): Notification[] {
    return this.notificationsSubject.value.filter(n => n.type === type);
  }

  hasNotifications(): boolean {
    return this.notificationsSubject.value.length > 0;
  }

  getNotificationCount(): number {
    return this.notificationsSubject.value.length;
  }

  getNotificationCountByType(type: 'success' | 'error' | 'warning' | 'info'): number {
    return this.getNotificationsByType(type).length;
  }

  // Batch operations
  addNotifications(notifications: Omit<Notification, 'id'>[]): string[] {
    return notifications.map(notification => 
      this.show(notification.type, notification.title, notification.message, {
        duration: notification.duration,
        dismissible: notification.dismissible,
        action: notification.action
      })
    );
  }

  // Persistent notifications (for important alerts)
  showPersistent(
    type: 'success' | 'error' | 'warning' | 'info',
    title: string,
    message: string,
    options?: any
  ): string {
    return this.show(type, title, message, {
      duration: 0,
      dismissible: options?.dismissible ?? true,
      ...options
    });
  }
}