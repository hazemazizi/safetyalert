import { createFeature, createReducer, on } from '@ngrx/store';
import { Alert, AlertFilters, PaginatedResponse } from '../../models/types';
import { AlertActions } from './alert.actions';

export interface AlertState {
  alerts: Alert[];
  activeAlerts: Alert[];
  selectedAlert: Alert | null;
  filters: AlertFilters;
  pagination: {
    currentPage: number;
    totalPages: number;
    totalItems: number;
    itemsPerPage: number;
  };
  statistics: any | null;
  isLoading: boolean;
  error: string | null;
  isInitialized: boolean;
}

const initialState: AlertState = {
  alerts: [],
  activeAlerts: [],
  selectedAlert: null,
  filters: {},
  pagination: {
    currentPage: 1,
    totalPages: 1,
    totalItems: 0,
    itemsPerPage: 20,
  },
  statistics: null,
  isLoading: false,
  error: null,
  isInitialized: false,
};

export const alertFeature = createFeature({
  name: 'alert',
  reducer: createReducer(
    initialState,

    // Load alerts
    on(AlertActions.loadAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.loadAlertsSuccess, (state, { response }) => ({
      ...state,
      alerts: response.data,
      pagination: {
        currentPage: response.pagination.page,
        totalPages: response.pagination.totalPages,
        totalItems: response.pagination.total,
        itemsPerPage: response.pagination.limit,
      },
      isLoading: false,
      error: null,
      isInitialized: true,
    })),
    on(AlertActions.loadAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
      isInitialized: true,
    })),

    // Load single alert
    on(AlertActions.loadAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.loadAlertSuccess, (state, { alert }) => {
      // Update the alert in the list or add it if not exists
      const existingIndex = state.alerts.findIndex(a => a.id === alert.id);
      let updatedAlerts = [...state.alerts];
      
      if (existingIndex >= 0) {
        updatedAlerts[existingIndex] = alert;
      } else {
        updatedAlerts = [alert, ...updatedAlerts];
      }

      // Update active alerts if needed
      let updatedActiveAlerts = [...state.activeAlerts];
      const activeIndex = updatedActiveAlerts.findIndex(a => a.id === alert.id);
      
      if (alert.status === 'ACTIVE') {
        if (activeIndex >= 0) {
          updatedActiveAlerts[activeIndex] = alert;
        } else {
          updatedActiveAlerts = [alert, ...updatedActiveAlerts];
        }
      } else if (activeIndex >= 0) {
        updatedActiveAlerts.splice(activeIndex, 1);
      }

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.loadAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Create alert
    on(AlertActions.createAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.createAlertSuccess, (state, { alert }) => ({
      ...state,
      alerts: [alert, ...state.alerts],
      activeAlerts: alert.status === 'ACTIVE' ? [alert, ...state.activeAlerts] : state.activeAlerts,
      isLoading: false,
      error: null,
    })),
    on(AlertActions.createAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Update alert
    on(AlertActions.updateAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.updateAlertSuccess, (state, { alert }) => {
      const updatedAlerts = state.alerts.map(a => a.id === alert.id ? alert : a);
      const updatedActiveAlerts = alert.status === 'ACTIVE' 
        ? state.activeAlerts.map(a => a.id === alert.id ? alert : a).filter(a => a.status === 'ACTIVE')
        : state.activeAlerts.filter(a => a.id !== alert.id);
      
      const updatedSelectedAlert = state.selectedAlert?.id === alert.id ? alert : state.selectedAlert;

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        selectedAlert: updatedSelectedAlert,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.updateAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Delete alert
    on(AlertActions.deleteAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.deleteAlertSuccess, (state, { id }) => ({
      ...state,
      alerts: state.alerts.filter(a => a.id !== id),
      activeAlerts: state.activeAlerts.filter(a => a.id !== id),
      selectedAlert: state.selectedAlert?.id === id ? null : state.selectedAlert,
      isLoading: false,
      error: null,
    })),
    on(AlertActions.deleteAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Alert status actions
    on(AlertActions.resolveAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.resolveAlertSuccess, (state, { alert }) => {
      const updatedAlerts = state.alerts.map(a => a.id === alert.id ? alert : a);
      const updatedActiveAlerts = state.activeAlerts.filter(a => a.id !== alert.id);
      const updatedSelectedAlert = state.selectedAlert?.id === alert.id ? alert : state.selectedAlert;

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        selectedAlert: updatedSelectedAlert,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.resolveAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AlertActions.cancelAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.cancelAlertSuccess, (state, { alert }) => {
      const updatedAlerts = state.alerts.map(a => a.id === alert.id ? alert : a);
      const updatedActiveAlerts = state.activeAlerts.filter(a => a.id !== alert.id);
      const updatedSelectedAlert = state.selectedAlert?.id === alert.id ? alert : state.selectedAlert;

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        selectedAlert: updatedSelectedAlert,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.cancelAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AlertActions.acknowledgeAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.acknowledgeAlertSuccess, (state, { alert }) => {
      const updatedAlerts = state.alerts.map(a => a.id === alert.id ? alert : a);
      const updatedSelectedAlert = state.selectedAlert?.id === alert.id ? alert : state.selectedAlert;

      return {
        ...state,
        alerts: updatedAlerts,
        selectedAlert: updatedSelectedAlert,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.acknowledgeAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AlertActions.assignAlert, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.assignAlertSuccess, (state, { alert }) => {
      const updatedAlerts = state.alerts.map(a => a.id === alert.id ? alert : a);
      const updatedActiveAlerts = state.activeAlerts.map(a => a.id === alert.id ? alert : a);
      const updatedSelectedAlert = state.selectedAlert?.id === alert.id ? alert : state.selectedAlert;

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        selectedAlert: updatedSelectedAlert,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.assignAlertFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Load active alerts
    on(AlertActions.loadActiveAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.loadActiveAlertsSuccess, (state, { alerts }) => ({
      ...state,
      activeAlerts: alerts,
      isLoading: false,
      error: null,
      isInitialized: true,
    })),
    on(AlertActions.loadActiveAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
      isInitialized: true,
    })),

    // Load nearby alerts
    on(AlertActions.loadNearbyAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.loadNearbyAlertsSuccess, (state, { alerts }) => ({
      ...state,
      alerts: [...alerts, ...state.alerts].filter((alert, index, self) => 
        index === self.findIndex(a => a.id === alert.id)
      ),
      isLoading: false,
      error: null,
    })),
    on(AlertActions.loadNearbyAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Search and filters
    on(AlertActions.updateFilters, (state, { filters }) => ({
      ...state,
      filters: { ...state.filters, ...filters },
    })),
    on(AlertActions.clearFilters, (state) => ({
      ...state,
      filters: {},
    })),
    on(AlertActions.searchAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.searchAlertsSuccess, (state, { alerts }) => ({
      ...state,
      alerts: alerts,
      isLoading: false,
      error: null,
    })),
    on(AlertActions.searchAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Selection
    on(AlertActions.selectAlert, (state, { alert }) => ({
      ...state,
      selectedAlert: alert,
    })),
    on(AlertActions.clearSelectedAlert, (state) => ({
      ...state,
      selectedAlert: null,
    })),

    // Refresh
    on(AlertActions.refreshAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.refreshAlertsSuccess, (state, { alerts }) => ({
      ...state,
      alerts: alerts,
      isLoading: false,
      error: null,
    })),
    on(AlertActions.refreshAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // Statistics
    on(AlertActions.loadAlertStatistics, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.loadAlertStatisticsSuccess, (state, { statistics }) => ({
      ...state,
      statistics,
      isLoading: false,
      error: null,
    })),
    on(AlertActions.loadAlertStatisticsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    // WebSocket events
    on(AlertActions.alertCreated, (state, { alert }) => ({
      ...state,
      alerts: [alert, ...state.alerts].slice(0, 100), // Keep only latest 100
      activeAlerts: alert.status === 'ACTIVE' ? [alert, ...state.activeAlerts] : state.activeAlerts,
    })),
    on(AlertActions.alertUpdated, (state, { alert }) => {
      const updatedAlerts = state.alerts.map(a => a.id === alert.id ? alert : a);
      const updatedActiveAlerts = alert.status === 'ACTIVE' 
        ? state.activeAlerts.map(a => a.id === alert.id ? alert : a).filter(a => a.status === 'ACTIVE')
        : state.activeAlerts.filter(a => a.id !== alert.id);
      const updatedSelectedAlert = state.selectedAlert?.id === alert.id ? alert : state.selectedAlert;

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        selectedAlert: updatedSelectedAlert,
      };
    }),
    on(AlertActions.alertDeleted, (state, { id }) => ({
      ...state,
      alerts: state.alerts.filter(a => a.id !== id),
      activeAlerts: state.activeAlerts.filter(a => a.id !== id),
      selectedAlert: state.selectedAlert?.id === id ? null : state.selectedAlert,
    })),

    // Clear actions
    on(AlertActions.clearAlertError, (state) => ({
      ...state,
      error: null,
    })),
    on(AlertActions.clearAlertState, () => ({
      ...initialState,
      isInitialized: true,
    })),

    // Batch operations
    on(AlertActions.batchUpdateAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.batchUpdateAlertsSuccess, (state, { alerts }) => {
      const updatedAlerts = state.alerts.map(alert => {
        const updatedAlert = alerts.find(a => a.id === alert.id);
        return updatedAlert || alert;
      });
      
      const updatedActiveAlerts = state.activeAlerts
        .map(alert => {
          const updatedAlert = alerts.find(a => a.id === alert.id);
          return updatedAlert || alert;
        })
        .filter(alert => alert.status === 'ACTIVE');

      return {
        ...state,
        alerts: updatedAlerts,
        activeAlerts: updatedActiveAlerts,
        isLoading: false,
        error: null,
      };
    }),
    on(AlertActions.batchUpdateAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),

    on(AlertActions.batchDeleteAlerts, (state) => ({
      ...state,
      isLoading: true,
      error: null,
    })),
    on(AlertActions.batchDeleteAlertsSuccess, (state, { ids }) => ({
      ...state,
      alerts: state.alerts.filter(a => !ids.includes(a.id)),
      activeAlerts: state.activeAlerts.filter(a => !ids.includes(a.id)),
      selectedAlert: ids.includes(state.selectedAlert?.id || '') ? null : state.selectedAlert,
      isLoading: false,
      error: null,
    })),
    on(AlertActions.batchDeleteAlertsFailure, (state, { error }) => ({
      ...state,
      isLoading: false,
      error,
    })),
  ),
});