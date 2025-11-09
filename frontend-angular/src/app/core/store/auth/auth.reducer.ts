import { createFeature, createReducer, on } from '@ngrx/store';
import { User } from '../../models/types';
import { AuthActions } from './auth.actions';

export interface AuthState {
  user: User | null;
  token: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
  isInitialized: boolean;
}

const initialState: AuthState = {
  user: null,
  token: null,
  refreshToken: null,
  isAuthenticated: false,
  isLoading: false,
  error: null,
  isInitialized: false,
};

export const authFeature = createFeature({
  name: 'auth',
  reducer: createReducer(
    initialState,
    
    // Login actions
    on(AuthActions.login, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.loginSuccess, (state, { user, token }) => ({
      ...state,
      user,
      token,
      isAuthenticated: true,
      isLoading: false,
      error: null,
      isInitialized: true,
    })),
    on(AuthActions.loginFailure, (state, { error }) => ({
      ...state,
      user: null,
      token: null,
      isAuthenticated: false,
      isLoading: false,
      error,
      isInitialized: true,
    })),

    // Register actions
    on(AuthActions.register, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.registerSuccess, (state, { user, token }) => ({
      ...state,
      user,
      token,
      isAuthenticated: true,
      isLoading: false,
      error: null,
      isInitialized: true,
    })),
    on(AuthActions.registerFailure, (state, { error }) => ({
      ...state,
      user: null,
      token: null,
      isAuthenticated: false,
      isLoading: false,
      error,
      isInitialized: true,
    })),

    // Logout actions
    on(AuthActions.logout, (state) => ({
      ...state,
      isLoading: true,
    })),
    on(AuthActions.logoutSuccess, (state) => ({
      ...initialState,
      isInitialized: true,
    })),
    on(AuthActions.logoutFailure, (state) => ({
      ...initialState,
      isInitialized: true,
    })),

    // Token refresh actions
    on(AuthActions.refreshToken, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.refreshTokenSuccess, (state, { token, refreshToken }) => ({
      ...state,
      token,
      refreshToken,
      isAuthenticated: true,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.refreshTokenFailure, (state, { error }) => ({
      ...state,
      token: null,
      refreshToken: null,
      isAuthenticated: false,
      isLoading: false,
      error,
    })),

    // User profile actions
    on(AuthActions.loadUserProfile, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.loadUserProfileSuccess, (state, { user }) => ({
      ...state,
      user,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.loadUserProfileFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AuthActions.updateUserProfile, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.updateUserProfileSuccess, (state, { user }) => ({
      ...state,
      user,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.updateUserProfileFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Password actions
    on(AuthActions.changePassword, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.changePasswordSuccess, (state) => ({
      ...state,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.changePasswordFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AuthActions.forgotPassword, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.forgotPasswordSuccess, (state) => ({
      ...state,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.forgotPasswordFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AuthActions.resetPassword, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.resetPasswordSuccess, (state) => ({
      ...state,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.resetPasswordFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Email verification actions
    on(AuthActions.verifyEmail, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.verifyEmailSuccess, (state) => ({
      ...state,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.verifyEmailFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AuthActions.resendVerification, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AuthActions.resendVerificationSuccess, (state) => ({
      ...state,
      isLoading: false,
      error: null,
    })),
    on(AuthActions.resendVerificationFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Clear actions
    on(AuthActions.clearAuthError, (state) => ({
      ...state,
      error: null,
    })),
    on(AuthActions.clearAuthState, () => ({
      ...initialState,
      isInitialized: true,
    })),

    // Session actions
    on(AuthActions.checkSession, (state) => ({
      ...state,
      isLoading: true,
    })),
    on(AuthActions.sessionValid, (state) => ({
      ...state,
      isLoading: false,
      isInitialized: true,
    })),
    on(AuthActions.sessionInvalid, (state) => ({
      ...state,
      isLoading: false,
      isInitialized: true,
    })),
  ),
});