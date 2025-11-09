import { Injectable } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { map, catchError, exhaustMap, tap } from 'rxjs/operators';
import { AuthService } from '../../services/auth.service';
import { NotificationService } from '../../services/notification.service';
import { WebSocketService } from '../../services/websocket.service';
import { AuthActions } from './auth.actions';

@Injectable()
export class AuthEffects {
  constructor(
    private actions$: Actions,
    private authService: AuthService,
    private notificationService: NotificationService,
    private webSocketService: WebSocketService,
    private router: Router
  ) {}

  login$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.login),
      exhaustMap(({ credentials }) =>
        this.authService.login(credentials).pipe(
          map((user) => AuthActions.loginSuccess({ 
            user, 
            token: this.authService.getToken() || '' 
          })),
          catchError((error) =>
            of(AuthActions.loginFailure({ 
              error: error.error?.message || 'Login failed' 
            }))
          )
        )
      )
    )
  );

  loginSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.loginSuccess),
      tap(() => {
        this.notificationService.success('Login Successful', 'Welcome back!');
        this.webSocketService.connect();
        this.router.navigate(['/dashboard']);
      })
    ),
    { dispatch: false }
  );

  loginFailure$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.loginFailure),
      tap(({ error }) => {
        this.notificationService.showApiError(error, 'Login');
      })
    ),
    { dispatch: false }
  );

  register$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.register),
      exhaustMap(({ userData }) =>
        this.authService.register(userData).pipe(
          map((user) => AuthActions.registerSuccess({ 
            user, 
            token: this.authService.getToken() || '' 
          })),
          catchError((error) =>
            of(AuthActions.registerFailure({ 
              error: error.error?.message || 'Registration failed' 
            }))
          )
        )
      )
    )
  );

  registerSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.registerSuccess),
      tap(() => {
        this.notificationService.success('Registration Successful', 'Welcome to Safety Alert System!');
        this.webSocketService.connect();
        this.router.navigate(['/dashboard']);
      })
    ),
    { dispatch: false }
  );

  registerFailure$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.registerFailure),
      tap(({ error }) => {
        this.notificationService.showApiError(error, 'Registration');
      })
    ),
    { dispatch: false }
  );

  logout$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.logout),
      exhaustMap(() =>
        this.authService.logout().pipe(
          map(() => AuthActions.logoutSuccess()),
          catchError((error) =>
            of(AuthActions.logoutFailure({ 
              error: error.error?.message || 'Logout failed' 
            }))
          )
        )
      )
    )
  );

  logoutSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.logoutSuccess),
      tap(() => {
        this.notificationService.info('Logged Out', 'You have been successfully logged out.');
        this.webSocketService.disconnect();
        this.router.navigate(['/auth/login']);
      })
    ),
    { dispatch: false }
  );

  refreshToken$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.refreshToken),
      exhaustMap(() =>
        this.authService.refreshToken().pipe(
          map((tokens) => AuthActions.refreshTokenSuccess(tokens)),
          catchError((error) =>
            of(AuthActions.refreshTokenFailure({ 
              error: error.error?.message || 'Token refresh failed' 
            }))
          )
        )
      )
    )
  );

  refreshTokenSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.refreshTokenSuccess),
      tap(() => {
        // Token refreshed successfully, no notification needed
        this.webSocketService.connect();
      })
    ),
    { dispatch: false }
  );

  refreshTokenFailure$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.refreshTokenFailure),
      tap(() => {
        this.notificationService.error('Session Expired', 'Please login again.');
        this.router.navigate(['/auth/login']);
      })
    ),
    { dispatch: false }
  );

  loadUserProfile$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.loadUserProfile),
      exhaustMap(() =>
        this.authService.refreshUserData().pipe(
          map((user) => AuthActions.loadUserProfileSuccess({ user })),
          catchError((error) =>
            of(AuthActions.loadUserProfileFailure({ 
              error: error.error?.message || 'Failed to load user profile' 
            }))
          )
        )
      )
    )
  );

  updateUserProfile$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.updateUserProfile),
      exhaustMap(({ updates }) =>
        this.authService.apiService.put('/users/profile', updates).pipe(
          map((response) => {
            if (response.data) {
              return AuthActions.updateUserProfileSuccess({ user: response.data });
            }
            throw new Error('Invalid response');
          }),
          catchError((error) =>
            of(AuthActions.updateUserProfileFailure({ 
              error: error.error?.message || 'Failed to update profile' 
            }))
          )
        )
      )
    )
  );

  updateUserProfileSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.updateUserProfileSuccess),
      tap(() => {
        this.notificationService.showSaveSuccess('Profile');
      })
    ),
    { dispatch: false }
  );

  changePassword$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.changePassword),
      exhaustMap(({ currentPassword, newPassword }) =>
        this.authService.apiService.patch('/users/change-password', {
          currentPassword,
          newPassword
        }).pipe(
          map(() => AuthActions.changePasswordSuccess()),
          catchError((error) =>
            of(AuthActions.changePasswordFailure({ 
              error: error.error?.message || 'Failed to change password' 
            }))
          )
        )
      )
    )
  );

  changePasswordSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.changePasswordSuccess),
      tap(() => {
        this.notificationService.success('Password Changed', 'Your password has been updated successfully.');
      })
    ),
    { dispatch: false }
  );

  forgotPassword$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.forgotPassword),
      exhaustMap(({ email }) =>
        this.authService.forgotPassword(email).pipe(
          map(() => AuthActions.forgotPasswordSuccess()),
          catchError((error) =>
            of(AuthActions.forgotPasswordFailure({ 
              error: error.error?.message || 'Failed to send reset email' 
            }))
          )
        )
      )
    )
  );

  forgotPasswordSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.forgotPasswordSuccess),
      tap(() => {
        this.notificationService.success('Email Sent', 'Password reset instructions have been sent to your email.');
        this.router.navigate(['/auth/login']);
      })
    ),
    { dispatch: false }
  );

  resetPassword$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.resetPassword),
      exhaustMap(({ token, password }) =>
        this.authService.resetPassword(token, password).pipe(
          map(() => AuthActions.resetPasswordSuccess()),
          catchError((error) =>
            of(AuthActions.resetPasswordFailure({ 
              error: error.error?.message || 'Failed to reset password' 
            }))
          )
        )
      )
    )
  );

  resetPasswordSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.resetPasswordSuccess),
      tap(() => {
        this.notificationService.success('Password Reset', 'Your password has been reset successfully.');
        this.router.navigate(['/auth/login']);
      })
    ),
    { dispatch: false }
  );

  verifyEmail$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.verifyEmail),
      exhaustMap(({ token }) =>
        this.authService.verifyEmail(token).pipe(
          map(() => AuthActions.verifyEmailSuccess()),
          catchError((error) =>
            of(AuthActions.verifyEmailFailure({ 
              error: error.error?.message || 'Failed to verify email' 
            }))
          )
        )
      )
    )
  );

  verifyEmailSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.verifyEmailSuccess),
      tap(() => {
        this.notificationService.success('Email Verified', 'Your email has been verified successfully.');
        this.router.navigate(['/dashboard']);
      })
    ),
    { dispatch: false }
  );

  resendVerification$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.resendVerification),
      exhaustMap(({ email }) =>
        this.authService.resendVerification(email).pipe(
          map(() => AuthActions.resendVerificationSuccess()),
          catchError((error) =>
            of(AuthActions.resendVerificationFailure({ 
              error: error.error?.message || 'Failed to resend verification' 
            }))
          )
        )
      )
    )
  );

  resendVerificationSuccess$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.resendVerificationSuccess),
      tap(() => {
        this.notificationService.success('Email Sent', 'Verification email has been resent.');
      })
    ),
    { dispatch: false }
  );

  checkSession$ = createEffect(() =>
    this.actions$.pipe(
      ofType(AuthActions.checkSession),
      map(() => {
        if (this.authService.isAuthenticated()) {
          return AuthActions.sessionValid();
        } else {
          return AuthActions.sessionInvalid();
        }
      })
    )
  );
}