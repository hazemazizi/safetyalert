import { Injectable } from '@angular/core';
import { Observable, BehaviorSubject, throwError } from 'rxjs';
import { map, tap, catchError } from 'rxjs/operators';
import { ApiService } from './api.service';
import { User, LoginRequest, RegisterRequest } from '../models/types';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly REFRESH_TOKEN_KEY = 'refresh_token';
  private readonly USER_KEY = 'current_user';

  private currentUserSubject = new BehaviorSubject<User | null>(this.getUserFromStorage());
  public currentUser$ = this.currentUserSubject.asObservable();

  private isAuthenticatedSubject = new BehaviorSubject<boolean>(this.hasValidToken());
  public isAuthenticated$ = this.isAuthenticatedSubject.asObservable();

  constructor(private apiService: ApiService) {
    // Check token validity on service initialization
    this.validateTokenOnInit();
  }

  private getUserFromStorage(): User | null {
    try {
      const userJson = localStorage.getItem(this.USER_KEY);
      return userJson ? JSON.parse(userJson) : null;
    } catch (error) {
      console.error('Error parsing user from storage:', error);
      this.clearAuth();
      return null;
    }
  }

  private hasValidToken(): boolean {
    const token = localStorage.getItem(this.TOKEN_KEY);
    if (!token) return false;

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const now = Date.now() / 1000;
      return payload.exp > now;
    } catch (error) {
      console.error('Error validating token:', error);
      this.clearAuth();
      return false;
    }
  }

  private validateTokenOnInit(): void {
    if (this.hasValidToken()) {
      this.refreshUserData();
    } else {
      this.clearAuth();
    }
  }

  login(credentials: LoginRequest): Observable<User> {
    return this.apiService.post<{ user: User; token: string; refreshToken: string }>('/auth/login', credentials)
      .pipe(
        map(response => {
          if (response.data) {
            this.setAuthData(response.data.user, response.data.token, response.data.refreshToken);
            return response.data.user;
          }
          throw new Error('Invalid response from server');
        }),
        catchError(error => {
          console.error('Login error:', error);
          return throwError(() => error);
        })
      );
  }

  register(userData: RegisterRequest): Observable<User> {
    return this.apiService.post<{ user: User; token: string; refreshToken: string }>('/auth/register', userData)
      .pipe(
        map(response => {
          if (response.data) {
            this.setAuthData(response.data.user, response.data.token, response.data.refreshToken);
            return response.data.user;
          }
          throw new Error('Invalid response from server');
        }),
        catchError(error => {
          console.error('Registration error:', error);
          return throwError(() => error);
        })
      );
  }

  logout(): Observable<void> {
    return this.apiService.post('/auth/logout').pipe(
      tap(() => {
        this.clearAuth();
      }),
      catchError(error => {
        // Even if logout fails on server, clear local auth
        this.clearAuth();
        return throwError(() => error);
      })
    );
  }

  refreshToken(): Observable<{ token: string; refreshToken: string }> {
    const refreshToken = localStorage.getItem(this.REFRESH_TOKEN_KEY);
    
    if (!refreshToken) {
      return throwError(() => new Error('No refresh token available'));
    }

    return this.apiService.post<{ token: string; refreshToken: string }>('/auth/refresh', { refreshToken })
      .pipe(
        map(response => {
          if (response.data) {
            localStorage.setItem(this.TOKEN_KEY, response.data.token);
            localStorage.setItem(this.REFRESH_TOKEN_KEY, response.data.refreshToken);
            return response.data;
          }
          throw new Error('Invalid response from server');
        }),
        catchError(error => {
          console.error('Token refresh error:', error);
          this.clearAuth();
          return throwError(() => error);
        })
      );
  }

  forgotPassword(email: string): Observable<void> {
    return this.apiService.post<void>('/auth/forgot-password', { email });
  }

  resetPassword(token: string, password: string): Observable<void> {
    return this.apiService.post<void>('/auth/reset-password', { token, password });
  }

  verifyEmail(token: string): Observable<void> {
    return this.apiService.post<void>('/auth/verify-email', { token });
  }

  resendVerification(email: string): Observable<void> {
    return this.apiService.post<void>('/auth/resend-verification', { email });
  }

  refreshUserData(): Observable<User> {
    return this.apiService.get<User>('/users/profile')
      .pipe(
        map(response => {
          if (response.data) {
            this.updateUserInStorage(response.data);
            this.currentUserSubject.next(response.data);
            return response.data;
          }
          throw new Error('Invalid user data');
        }),
        catchError(error => {
          console.error('Error refreshing user data:', error);
          if (error.status === 401) {
            this.clearAuth();
          }
          return throwError(() => error);
        })
      );
  }

  private setAuthData(user: User, token: string, refreshToken: string): void {
    localStorage.setItem(this.TOKEN_KEY, token);
    localStorage.setItem(this.REFRESH_TOKEN_KEY, refreshToken);
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
    
    this.currentUserSubject.next(user);
    this.isAuthenticatedSubject.next(true);
  }

  private updateUserInStorage(user: User): void {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  }

  private clearAuth(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.REFRESH_TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    
    this.currentUserSubject.next(null);
    this.isAuthenticatedSubject.next(false);
  }

  // Utility methods
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  isAuthenticated(): boolean {
    return this.isAuthenticatedSubject.value;
  }

  hasRole(role: string): boolean {
    const user = this.getCurrentUser();
    return user?.role === role;
  }

  hasAnyRole(roles: string[]): boolean {
    const user = this.getCurrentUser();
    return user ? roles.includes(user.role) : false;
  }

  canPerformAction(action: string): boolean {
    const user = this.getCurrentUser();
    if (!user) return false;

    // Define role-based permissions
    const permissions: Record<string, string[]> = {
      'USER': ['create:alert', 'view:own-alert', 'update:profile'],
      'EMERGENCY_CONTACT': ['view:all-alert', 'update:alert', 'respond:alert'],
      'MEDICAL_STAFF': ['view:medical-alert', 'update:medical-info'],
      'DISPATCHER': ['view:all-alert', 'update:all-alert', 'assign:responder'],
      'ADMIN': ['*'] // Admin has all permissions
    };

    const rolePermissions = permissions[user.role] || [];
    
    // Admin can do everything
    if (rolePermissions.includes('*')) return true;
    
    return rolePermissions.includes(action);
  }
}