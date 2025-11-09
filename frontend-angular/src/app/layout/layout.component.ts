import { Component, OnInit } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { Store } from '@ngrx/store';
import { AppState } from '../core/store';
import { selectIsAuthenticated } from '../core/store';

@Component({
  selector: 'app-layout',
  template: `
    <div class="layout-container">
      <!-- Header -->
      <app-header 
        [isAuthenticated]="isAuthenticated$ | async"
        [currentRoute]="currentRoute">
      </app-header>

      <div class="main-container">
        <!-- Sidebar -->
        <app-sidebar 
          *ngIf="isAuthenticated$ | async"
          [currentRoute]="currentRoute"
          [isCollapsed]="isSidebarCollapsed"
          (toggleSidebar)="toggleSidebar()">
        </app-sidebar>

        <!-- Main content area -->
        <main class="content-area" [class.with-sidebar]="(isAuthenticated$ | async) && !isSidebarCollapsed">
          <div class="content-wrapper">
            <router-outlet></router-outlet>
          </div>
        </main>
      </div>
    </div>
  `,
  styles: [`
    .layout-container {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }

    .main-container {
      display: flex;
      flex: 1;
      overflow: hidden;
    }

    .content-area {
      flex: 1;
      overflow: auto;
      background-color: #f8fafc;
      transition: margin-left 0.3s ease;
    }

    .content-area.with-sidebar {
      margin-left: 0;
    }

    @media (min-width: 768px) {
      .content-area.with-sidebar {
        margin-left: 256px; /* Sidebar width */
      }
    }

    .content-wrapper {
      padding: 1.5rem;
      min-height: 100%;
    }

    @media (max-width: 767px) {
      .content-wrapper {
        padding: 1rem;
      }
    }
  `]
})
export class LayoutComponent implements OnInit {
  isAuthenticated$ = this.store.select(selectIsAuthenticated);
  currentRoute = '';
  isSidebarCollapsed = false;

  constructor(
    private router: Router,
    private store: Store<AppState>
  ) {}

  ngOnInit(): void {
    // Track current route
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        this.currentRoute = event.url;
      });

    // Initialize route
    this.currentRoute = this.router.url;

    // Handle window resize
    window.addEventListener('resize', () => {
      this.handleWindowResize();
    });

    // Initial resize handling
    this.handleWindowResize();
  }

  toggleSidebar(): void {
    this.isSidebarCollapsed = !this.isSidebarCollapsed;
  }

  private handleWindowResize(): void {
    // Auto-collapse sidebar on mobile
    if (window.innerWidth < 768) {
      this.isSidebarCollapsed = true;
    } else if (window.innerWidth >= 768 && this.isSidebarCollapsed) {
      this.isSidebarCollapsed = false;
    }
  }
}