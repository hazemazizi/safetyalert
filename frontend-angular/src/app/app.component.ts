import { Component, OnInit, OnDestroy } from '@angular/core';
import { Store } from '@ngrx/store';
import { Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { AppState } from './core/store';
import { AuthActions } from './core/store/auth/auth.actions';
import { selectAuthStatus } from './core/store';
import { NotificationService } from './core/services/notification.service';
import { WebSocketService } from './core/services/websocket.service';

@Component({
  selector: 'app-root',
  template: `
    <div class="app-container" [class.loading]="isLoading$ | async">
      <!-- Loading overlay -->
      <div *ngIf="isLoading$ | async" class="loading-overlay">
        <div class="loading-spinner">
          <div class="spinner"></div>
          <p class="text-gray-600 mt-4">Loading Safety Alert System...</p>
        </div>
      </div>

      <!-- Main application content -->
      <ng-container *ngIf="!(isLoading$ | async)">
        <router-outlet></router-outlet>
      </ng-container>

      <!-- Global notifications -->
      <app-notification-center></app-notification-center>
    </div>
  `,
  styles: [`
    .app-container {
      min-height: 100vh;
      background-color: #f8fafc;
    }

    .app-container.loading {
      pointer-events: none;
    }

    .loading-overlay {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background-color: rgba(255, 255, 255, 0.9);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 9999;
    }

    .loading-spinner {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }

    .spinner {
      width: 48px;
      height: 48px;
      border: 4px solid #e5e7eb;
      border-top: 4px solid #3b82f6;
      border-radius: 50%;
      animation: spin 1s linear infinite;
    }

    @keyframes spin {
      0% { transform: rotate(0deg); }
      100% { transform: rotate(360deg); }
    }
  `]
})
export class AppComponent implements OnInit, OnDestroy {
  title = 'Safety Alert System';
  isLoading$: Observable<boolean>;
  private destroy$ = new Subject<void>();

  constructor(
    private store: Store<AppState>,
    private notificationService: NotificationService,
    private webSocketService: WebSocketService
  ) {
    this.isLoading$ = this.store.select(state => 
      state.auth.isLoading || state.alert.isLoading || 
      state.user.isLoading || state.analytics.isLoading
    );
  }

  ngOnInit(): void {
    this.initializeApp();
    this.setupWebSocketListeners();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    this.webSocketService.disconnect();
    this.webSocketService.cleanup();
  }

  private initializeApp(): void {
    // Check for existing session
    this.store.dispatch(AuthActions.checkSession());
    
    // Set up global error handling
    window.addEventListener('error', (event) => {
      console.error('Global error:', event.error);
      this.notificationService.error('Application Error', 'An unexpected error occurred');
    });

    window.addEventListener('unhandledrejection', (event) => {
      console.error('Unhandled promise rejection:', event.reason);
      this.notificationService.error('Application Error', 'An unexpected error occurred');
    });
  }

  private setupWebSocketListeners(): void {
    // Listen for system notifications via WebSocket
    this.webSocketService.onSystemNotification()
      .pipe(takeUntil(this.destroy$))
      .subscribe((notification) => {
        this.notificationService.showFromWebSocket(notification);
      });

    // Listen for connection status changes
    this.webSocketService.connectionStatus$
      .pipe(takeUntil(this.destroy$))
      .subscribe((status) => {
        switch (status) {
          case 'connected':
            this.notificationService.success('Connected', 'Real-time updates are now active');
            break;
          case 'disconnected':
            this.notificationService.warning('Disconnected', 'Attempting to reconnect...');
            break;
          case 'error':
            this.notificationService.error('Connection Error', 'Unable to connect to real-time updates');
            break;
        }
      });

    // Listen for WebSocket events and show notifications
    this.webSocketService.onAlertNew()
      .pipe(takeUntil(this.destroy$))
      .subscribe((alert) => {
        this.notificationService.info('New Alert', `Alert: ${alert.title}`);
      });

    this.webSocketService.onAlertUpdate()
      .pipe(takeUntil(this.destroy$))
      .subscribe((alert) => {
        this.notificationService.info('Alert Updated', `Alert: ${alert.title}`);
      });

    this.webSocketService.onUserUpdate()
      .pipe(takeUntil(this.destroy$))
      .subscribe((user) => {
        // Refresh user data if current user was updated
        const currentUser = this.store.selectSnapshot(state => state.auth.user);
        if (currentUser && currentUser.id === user.id) {
          this.store.dispatch(AuthActions.loadUserProfile());
        }
      });
  }
}