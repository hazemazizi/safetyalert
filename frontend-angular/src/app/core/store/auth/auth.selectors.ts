import { createSelector, createFeatureSelector } from '@ngrx/store';
import { AuthState } from './auth.reducer';

export const selectAuthState = createFeatureSelector<AuthState>('auth');

export const selectUser = createSelector(
  selectAuthState,
  (state) => state.user
);

export const selectToken = createSelector(
  selectAuthState,
  (state) => state.token
);

export const selectRefreshToken = createSelector(
  selectAuthState,
  (state) => state.refreshToken
);

export const selectIsAuthenticated = createSelector(
  selectAuthState,
  (state) => state.isAuthenticated
);

export const selectAuthLoading = createSelector(
  selectAuthState,
  (state) => state.isLoading
);

export const selectAuthError = createSelector(
  selectAuthState,
  (state) => state.error
);

export const selectIsInitialized = createSelector(
  selectAuthState,
  (state) => state.isInitialized
);

export const selectUserRole = createSelector(
  selectUser,
  (user) => user?.role
);

export const selectUserId = createSelector(
  selectUser,
  (user) => user?.id
);

export const selectUserEmail = createSelector(
  selectUser,
  (user) => user?.email
);

export const selectUserFullName = createSelector(
  selectUser,
  (user) => user ? `${user.firstName} ${user.lastName}` : ''
);

export const selectUserPreferences = createSelector(
  selectUser,
  (user) => user?.preferences
);

export const selectUserEmergencyContacts = createSelector(
  selectUser,
  (user) => user?.emergencyContacts || []
);

export const selectUserMedicalInfo = createSelector(
  selectUser,
  (user) => user?.medicalInfo
);

export const selectUserDevices = createSelector(
  selectUser,
  (user) => user?.devices || []
);

export const selectIsAdmin = createSelector(
  selectUserRole,
  (role) => role === 'ADMIN'
);

export const selectIsEmergencyContact = createSelector(
  selectUserRole,
  (role) => role === 'EMERGENCY_CONTACT'
);

export const selectIsMedicalStaff = createSelector(
  selectUserRole,
  (role) => role === 'MEDICAL_STAFF'
);

export const selectIsDispatcher = createSelector(
  selectUserRole,
  (role) => role === 'DISPATCHER'
);

export const selectIsRegularUser = createSelector(
  selectUserRole,
  (role) => role === 'USER'
);

export const selectCanCreateAlerts = createSelector(
  selectUserRole,
  (role) => ['USER', 'ADMIN'].includes(role || '')
);

export const selectCanViewAllAlerts = createSelector(
  selectUserRole,
  (role) => ['EMERGENCY_CONTACT', 'DISPATCHER', 'ADMIN'].includes(role || '')
);

export const selectCanManageUsers = createSelector(
  selectUserRole,
  (role) => role === 'ADMIN'
);

export const selectCanViewAnalytics = createSelector(
  selectUserRole,
  (role) => ['MEDICAL_STAFF', 'DISPATCHER', 'ADMIN'].includes(role || '')
);

export const selectAuthStatus = createSelector(
  selectIsAuthenticated,
  selectIsLoading,
  selectIsInitialized,
  selectAuthError,
  (isAuthenticated, isLoading, isInitialized, error) => ({
    isAuthenticated,
    isLoading,
    isInitialized,
    hasError: !!error,
    error
  })
);