import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Store } from '@ngrx/store';
import { Observable } from 'rxjs';
import { AppState } from '../../core/store';
import { selectUser, selectUserRole, selectActiveAlertsCount } from '../../core/store';
import { User, UserRole } from '../../core/models/types';
import { AuthActions } from '../../core/store/auth/auth.actions';
import { AlertActions } from '../../core/store/alert/alert.actions';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-header',
  template: `
    <header class="header">
      <div class="header-content">
        <!-- Left section -->
        <div class="header-left">
          <!-- Mobile menu button -->
          <button
            *ngIf="isAuthenticated"
            class="mobile-menu-btn md:hidden"
            (click)="onToggleMobileMenu()"
            aria-label="Toggle mobile menu">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"></path>
            </svg>
          </button>

          <!-- Logo -->
          <div class="logo" (click)="navigateToHome()">
            <div class="logo-icon">
              <svg class="w-8 h-8" fill="currentColor" viewBox="0 0 24 24">
                <path d="M12 2L2 7L12 12L22 7L12 2Z"/>
                <path d="M2 17L12 22L22 17"/>
                <path d="M2 12L12 17L22 12"/>
              </svg>
            </div>
            <div class="logo-text">
              <h1 class="logo-title">Safety Alert</h1>
              <span class="logo-subtitle">System</span>
            </div>
          </div>
        </div>

        <!-- Center section (search) -->
        <div class="header-center" *ngIf="isAuthenticated">
          <div class="search-container">
            <div class="search-input-wrapper">
              <svg class="search-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
              </svg>
              <input
                type="text"
                class="search-input"
                placeholder="Search alerts, users, locations..."
                [(ngModel)]="searchQuery"
                (keyup.enter)="onSearch()">
            </div>
          </div>
        </div>

        <!-- Right section -->
        <div class="header-right">
          <!-- Notifications -->
          <div class="notification-container" *ngIf="isAuthenticated">
            <button
              class="notification-btn"
              (click)="onToggleNotifications()"
              [class.has-notifications]="(activeAlertsCount$ | async) > 0">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-5 5v-5z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 3l16 8-4 4-16-8z"></path>
              </svg>
              <span
                *ngIf="activeAlertsCount$ | async as count"
                class="notification-badge"
                [class.has-count]="count > 0">
                {{ count > 99 ? '99+' : count }}
              </span>
            </button>
          </div>

          <!-- User menu -->
          <div class="user-menu-container" *ngIf="isAuthenticated">
            <button
              class="user-menu-btn"
              (click)="onToggleUserMenu()">
              <div class="user-avatar">
                <div class="avatar-placeholder">
                  {{ getInitials() }}
                </div>
              </div>
              <div class="user-info" *ngIf="!(isMobileMenuOpen)">
                <span class="user-name">{{ getUserName() }}</span>
                <span class="user-role">{{ getRoleName() }}</span>
              </div>
              <svg class="chevron-icon" [class.rotate-180]="isUserMenuOpen" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
              </svg>
            </button>

            <!-- User dropdown menu -->
            <div
              class="user-dropdown"
              [class.show]="isUserMenuOpen"
              (clickOutside)="onCloseUserMenu()">
              <div class="dropdown-header">
                <div class="user-avatar-large">
                  <div class="avatar-placeholder">
                    {{ getInitials() }}
                  </div>
                </div>
                <div class="user-details">
                  <div class="user-name-large">{{ getUserName() }}</div>
                  <div class="user-email">{{ getUserEmail() }}</div>
                </div>
              </div>

              <div class="dropdown-menu">
                <a class="menu-item" (click)="navigateToProfile()">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
                  </svg>
                  <span>My Profile</span>
                </a>

                <a class="menu-item" (click)="navigateToSettings()">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
                  </svg>
                  <span>Settings</span>
                </a>

                <div class="menu-divider"></div>

                <button class="menu-item danger" (click)="onLogout()">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path>
                  </svg>
                  <span>Sign Out</span>
                </button>
              </div>
            </div>
          </div>

          <!-- Mobile menu button for non-authenticated -->
          <button
            *ngIf="!isAuthenticated"
            class="mobile-menu-btn"
            (click)="navigateToLogin()"
            aria-label="Sign in">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 16l-4-4m0 0l4-4m-4 4h14m-5 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path>
            </svg>
          </button>
        </div>
      </div>
    </header>
  `,
  styles: [`
    .header {
      background: white;
      border-bottom: 1px solid #e5e7eb;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
      position: sticky;
      top: 0;
      z-index: 50;
    }

    .header-content {
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 64px;
      padding: 0 1rem;
      max-width: 100%;
    }

    .header-left {
      display: flex;
      align-items: center;
      flex: 1;
    }

    .logo {
      display: flex;
      align-items: center;
      cursor: pointer;
      margin-left: 0.5rem;
    }

    .logo-icon {
      color: #3b82f6;
      margin-right: 0.75rem;
    }

    .logo-text {
      display: flex;
      flex-direction: column;
    }

    .logo-title {
      font-size: 1.25rem;
      font-weight: 700;
      color: #1f2937;
      line-height: 1;
      margin: 0;
    }

    .logo-subtitle {
      font-size: 0.75rem;
      color: #6b7280;
      font-weight: 500;
    }

    .header-center {
      flex: 1;
      max-width: 32rem;
      margin: 0 2rem;
    }

    .search-container {
      position: relative;
      width: 100%;
    }

    .search-input-wrapper {
      position: relative;
    }

    .search-icon {
      position: absolute;
      left: 0.75rem;
      top: 50%;
      transform: translateY(-50%);
      width: 1rem;
      height: 1rem;
      color: #6b7280;
      pointer-events: none;
    }

    .search-input {
      width: 100%;
      padding: 0.5rem 1rem 0.5rem 2.5rem;
      border: 1px solid #d1d5db;
      border-radius: 0.5rem;
      font-size: 0.875rem;
      background: #f9fafb;
      transition: all 0.2s;
    }

    .search-input:focus {
      outline: none;
      border-color: #3b82f6;
      box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
      background: white;
    }

    .header-right {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .notification-container {
      position: relative;
    }

    .notification-btn {
      position: relative;
      padding: 0.5rem;
      border: none;
      background: transparent;
      color: #6b7280;
      border-radius: 0.5rem;
      cursor: pointer;
      transition: all 0.2s;
    }

    .notification-btn:hover {
      color: #374151;
      background: #f3f4f6;
    }

    .notification-btn.has-notifications {
      color: #f59e0b;
    }

    .notification-badge {
      position: absolute;
      top: 0;
      right: 0;
      transform: translate(25%, -25%);
      background: #ef4444;
      color: white;
      font-size: 0.75rem;
      font-weight: 600;
      padding: 0.125rem 0.375rem;
      border-radius: 0.75rem;
      min-width: 1.25rem;
      text-align: center;
      display: none;
    }

    .notification-badge.has-count {
      display: block;
    }

    .user-menu-container {
      position: relative;
    }

    .user-menu-btn {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      padding: 0.5rem;
      border: none;
      background: transparent;
      border-radius: 0.5rem;
      cursor: pointer;
      transition: all 0.2s;
    }

    .user-menu-btn:hover {
      background: #f3f4f6;
    }

    .user-avatar {
      width: 2rem;
      height: 2rem;
    }

    .avatar-placeholder {
      width: 100%;
      height: 100%;
      background: #3b82f6;
      color: white;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 0.875rem;
      font-weight: 600;
    }

    .user-info {
      display: flex;
      flex-direction: column;
      align-items: flex-start;
    }

    .user-name {
      font-size: 0.875rem;
      font-weight: 500;
      color: #1f2937;
    }

    .user-role {
      font-size: 0.75rem;
      color: #6b7280;
    }

    .chevron-icon {
      width: 1rem;
      height: 1rem;
      color: #6b7280;
      transition: transform 0.2s;
    }

    .user-dropdown {
      position: absolute;
      top: 100%;
      right: 0;
      width: 16rem;
      background: white;
      border: 1px solid #e5e7eb;
      border-radius: 0.5rem;
      box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
      z-index: 100;
      opacity: 0;
      visibility: hidden;
      transform: translateY(-10px);
      transition: all 0.2s;
    }

    .user-dropdown.show {
      opacity: 1;
      visibility: visible;
      transform: translateY(0);
    }

    .dropdown-header {
      padding: 1rem;
      border-bottom: 1px solid #e5e7eb;
    }

    .user-avatar-large {
      width: 3rem;
      height: 3rem;
    }

    .user-details {
      margin-top: 0.75rem;
    }

    .user-name-large {
      font-size: 1rem;
      font-weight: 600;
      color: #1f2937;
    }

    .user-email {
      font-size: 0.875rem;
      color: #6b7280;
    }

    .dropdown-menu {
      padding: 0.5rem;
    }

    .menu-item {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      width: 100%;
      padding: 0.5rem;
      border: none;
      background: transparent;
      color: #374151;
      border-radius: 0.375rem;
      cursor: pointer;
      font-size: 0.875rem;
      text-decoration: none;
      transition: all 0.2s;
    }

    .menu-item:hover {
      background: #f3f4f6;
    }

    .menu-item.danger {
      color: #ef4444;
    }

    .menu-item.danger:hover {
      background: #fef2f2;
    }

    .menu-divider {
      height: 1px;
      background: #e5e7eb;
      margin: 0.5rem 0;
    }

    .mobile-menu-btn {
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 0.5rem;
      border: none;
      background: transparent;
      color: #6b7280;
      border-radius: 0.5rem;
      cursor: pointer;
      transition: all 0.2s;
    }

    .mobile-menu-btn:hover {
      color: #374151;
      background: #f3f4f6;
    }

    @media (max-width: 767px) {
      .user-info {
        display: none;
      }

      .header-center {
        display: none;
      }

      .mobile-menu-btn {
        display: flex;
      }
    }

    @media (min-width: 768px) {
      .mobile-menu-btn {
        display: none;
      }
    }
  `]
})
export class HeaderComponent implements OnInit {
  @Input() isAuthenticated = false;
  @Input() currentRoute = '';

  isUserMenuOpen = false;
  isMobileMenuOpen = false;
  searchQuery = '';

  user$: Observable<User | null>;
  userRole$: Observable<string | null>;
  activeAlertsCount$: Observable<number>;

  constructor(
    private router: Router,
    private store: Store<AppState>,
    private notificationService: NotificationService
  ) {
    this.user$ = this.store.select(selectUser);
    this.userRole$ = this.store.select(selectUserRole);
    this.activeAlertsCount$ = this.store.select(selectActiveAlertsCount);
  }

  ngOnInit(): void {
    // Close dropdowns when clicking outside
    document.addEventListener('click', (event) => {
      const target = event.target as HTMLElement;
      if (!target.closest('.user-menu-container')) {
        this.isUserMenuOpen = false;
      }
    });
  }

  getUserName(): string {
    let userName = '';
    this.user$.subscribe(user => {
      if (user) {
        userName = `${user.firstName} ${user.lastName}`;
      }
    });
    return userName;
  }

  getUserEmail(): string {
    let email = '';
    this.user$.subscribe(user => {
      if (user) {
        email = user.email;
      }
    });
    return email;
  }

  getInitials(): string {
    let initials = '';
    this.user$.subscribe(user => {
      if (user) {
        initials = `${user.firstName.charAt(0)}${user.lastName.charAt(0)}`.toUpperCase();
      }
    });
    return initials;
  }

  getRoleName(): string {
    let roleName = '';
    this.userRole$.subscribe(role => {
      if (role) {
        switch (role) {
          case 'ADMIN':
            roleName = 'Administrator';
            break;
          case 'USER':
            roleName = 'User';
            break;
          case 'EMERGENCY_CONTACT':
            roleName = 'Emergency Contact';
            break;
          case 'MEDICAL_STAFF':
            roleName = 'Medical Staff';
            break;
          case 'DISPATCHER':
            roleName = 'Dispatcher';
            break;
          default:
            roleName = role;
        }
      }
    });
    return roleName;
  }

  onToggleUserMenu(): void {
    this.isUserMenuOpen = !this.isUserMenuOpen;
  }

  onCloseUserMenu(): void {
    this.isUserMenuOpen = false;
  }

  onToggleNotifications(): void {
    this.router.navigate(['/alerts'], { 
      queryParams: { filter: 'active' } 
    });
  }

  onToggleMobileMenu(): void {
    this.isMobileMenuOpen = !this.isMobileMenuOpen;
    // Emit event to parent component if needed
  }

  onSearch(): void {
    if (this.searchQuery.trim()) {
      // Navigate to search results
      this.router.navigate(['/alerts'], { 
        queryParams: { search: this.searchQuery } 
      });
      this.searchQuery = '';
    }
  }

  onLogout(): void {
    this.isUserMenuOpen = false;
    this.store.dispatch(AuthActions.logout());
  }

  navigateToHome(): void {
    if (this.isAuthenticated) {
      this.router.navigate(['/dashboard']);
    } else {
      this.router.navigate(['/']);
    }
  }

  navigateToLogin(): void {
    this.router.navigate(['/auth/login']);
  }

  navigateToProfile(): void {
    this.isUserMenuOpen = false;
    this.router.navigate(['/profile']);
  }

  navigateToSettings(): void {
    this.isUserMenuOpen = false;
    this.router.navigate(['/settings']);
  }
}