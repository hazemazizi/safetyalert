import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';
import { NoAuthGuard } from './core/guards/no-auth.guard';
import { RoleGuard } from './core/guards/role.guard';

const routes: Routes = [
  {
    path: '',
    redirectTo: '/dashboard',
    pathMatch: 'full'
  },
  
  // Auth routes
  {
    path: 'auth',
    canActivate: [NoAuthGuard],
    loadChildren: () => import('./features/auth/auth.module').then(m => m.AuthModule)
  },
  
  // Dashboard
  {
    path: 'dashboard',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/dashboard/dashboard.module').then(m => m.DashboardModule)
  },
  
  // Alerts
  {
    path: 'alerts',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/alerts/alerts.module').then(m => m.AlertsModule)
  },
  
  // Analytics
  {
    path: 'analytics',
    canActivate: [AuthGuard, RoleGuard],
    data: { requiredRoles: ['ADMIN', 'MEDICAL_STAFF', 'DISPATCHER'] },
    loadChildren: () => import('./features/analytics/analytics.module').then(m => m.AnalyticsModule)
  },
  
  // User management
  {
    path: 'users',
    canActivate: [AuthGuard, RoleGuard],
    data: { requiredRoles: ['ADMIN'] },
    loadChildren: () => import('./features/users/users.module').then(m => m.UsersModule)
  },
  
  // Profile
  {
    path: 'profile',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/profile/profile.module').then(m => m.ProfileModule)
  },
  
  // Settings
  {
    path: 'settings',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/settings/settings.module').then(m => m.SettingsModule)
  },
  
  // Emergency contacts
  {
    path: 'emergency-contacts',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/emergency-contacts/emergency-contacts.module').then(m => m.EmergencyContactsModule)
  },
  
  // Medical info
  {
    path: 'medical-info',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/medical-info/medical-info.module').then(m => m.MedicalInfoModule)
  },
  
  // Devices
  {
    path: 'devices',
    canActivate: [AuthGuard],
    loadChildren: () => import('./features/devices/devices.module').then(m => m.DevicesModule)
  },
  
  // Admin routes
  {
    path: 'admin',
    canActivate: [AuthGuard, RoleGuard],
    data: { requiredRoles: ['ADMIN'] },
    loadChildren: () => import('./features/admin/admin.module').then(m => m.AdminModule)
  },
  
  // Error pages
  {
    path: '404',
    loadChildren: () => import('./features/error/error.module').then(m => m.ErrorModule)
  },
  
  // Wildcard route - must be last
  {
    path: '**',
    redirectTo: '/404'
  }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {
    enableTracing: false, // Set to true for debugging
    onSameUrlNavigation: 'reload'
  })],
  exports: [RouterModule]
})
export class AppRoutingModule { }