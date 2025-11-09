import { ActionReducerMap, MetaReducer } from '@ngrx/store';
import { environment } from '@environments/environment';

// Import feature states
import { authFeature } from './auth/auth.reducer';
import { alertFeature } from './alert/alert.reducer';
import { userFeature } from './user/user.reducer';
import { analyticsFeature } from './analytics/analytics.reducer';

export interface AppState {
  [authFeature.name]: authFeature.State;
  [alertFeature.name]: alertFeature.State;
  [userFeature.name]: userFeature.State;
  [analyticsFeature.name]: analyticsFeature.State;
}

export const reducers: ActionReducerMap<AppState> = {
  [authFeature.name]: authFeature.reducer,
  [alertFeature.name]: alertFeature.reducer,
  [userFeature.name]: userFeature.reducer,
  [analyticsFeature.name]: analyticsFeature.reducer,
};

export const metaReducers: MetaReducer<AppState>[] = !environment.production
  ? []
  : [];

// Export feature selectors
export { 
  selectAuthState,
  selectUser,
  selectIsAuthenticated,
  selectAuthLoading,
  selectAuthError 
} from './auth/auth.selectors';

export {
  selectAlertState,
  selectAllAlerts,
  selectActiveAlerts,
  selectSelectedAlert,
  selectAlertFilters,
  selectAlertLoading,
  selectAlertError
} from './alert/alert.selectors';

export {
  selectUserState,
  selectUserProfile,
  selectEmergencyContacts,
  selectMedicalInfo,
  selectDevices,
  selectUserLoading,
  selectUserError
} from './user/user.selectors';

export {
  selectAnalyticsState,
  selectDashboardMetrics,
  selectAlertAnalytics,
  selectUserAnalytics,
  selectAnalyticsLoading,
  selectAnalyticsError
} from './analytics/analytics.selectors';