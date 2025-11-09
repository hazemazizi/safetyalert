import { createActionGroup, emptyProps, props } from '@ngrx/store';
import { 
  Alert, 
  CreateAlertRequest, 
  AlertFilters, 
  PaginatedResponse 
} from '../../models/types';

export const AlertActions = createActionGroup({
  source: 'Alert',
  events: {
    // Load alerts
    'Load Alerts': props<{ filters?: AlertFilters; page?: number; limit?: number }>(),
    'Load Alerts Success': props<{ response: PaginatedResponse<Alert> }>(),
    'Load Alerts Failure': props<{ error: string }>(),

    // Load single alert
    'Load Alert': props<{ id: string }>(),
    'Load Alert Success': props<{ alert: Alert }>(),
    'Load Alert Failure': props<{ error: string }>(),

    // Create alert
    'Create Alert': props<{ alertData: CreateAlertRequest }>(),
    'Create Alert Success': props<{ alert: Alert }>(),
    'Create Alert Failure': props<{ error: string }>(),

    // Update alert
    'Update Alert': props<{ id: string; updates: Partial<Alert> }>(),
    'Update Alert Success': props<{ alert: Alert }>(),
    'Update Alert Failure': props<{ error: string }>(),

    // Delete alert
    'Delete Alert': props<{ id: string }>(),
    'Delete Alert Success': props<{ id: string }>(),
    'Delete Alert Failure': props<{ error: string }>(),

    // Alert status actions
    'Resolve Alert': props<{ id: string; resolution?: string }>(),
    'Resolve Alert Success': props<{ alert: Alert }>(),
    'Resolve Alert Failure': props<{ error: string }>(),

    'Cancel Alert': props<{ id: string; reason?: string }>(),
    'Cancel Alert Success': props<{ alert: Alert }>(),
    'Cancel Alert Failure': props<{ error: string }>(),

    'Acknowledge Alert': props<{ id: string }>(),
    'Acknowledge Alert Success': props<{ alert: Alert }>(),
    'Acknowledge Alert Failure': props<{ error: string }>(),

    'Assign Alert': props<{ id: string; userIds: string[] }>(),
    'Assign Alert Success': props<{ alert: Alert }>(),
    'Assign Alert Failure': props<{ error: string }>(),

    // Load specialized alert lists
    'Load Active Alerts': emptyProps(),
    'Load Active Alerts Success': props<{ alerts: Alert[] }>(),
    'Load Active Alerts Failure': props<{ error: string }>(),

    'Load Nearby Alerts': props<{ latitude: number; longitude: number; radius?: number }>(),
    'Load Nearby Alerts Success': props<{ alerts: Alert[] }>(),
    'Load Nearby Alerts Failure': props<{ error: string }>(),

    'Load User Alerts': props<{ userId: string; page?: number; limit?: number }>(),
    'Load User Alerts Success': props<{ response: PaginatedResponse<Alert> }>(),
    'Load User Alerts Failure': props<{ error: string }>(),

    'Load Alerts By Severity': props<{ severity: string; page?: number; limit?: number }>(),
    'Load Alerts By Severity Success': props<{ response: PaginatedResponse<Alert> }>(),
    'Load Alerts By Severity Failure': props<{ error: string }>(),

    // Search and filters
    'Update Filters': props<{ filters: AlertFilters }>(),
    'Clear Filters': emptyProps(),
    'Search Alerts': props<{ query: string }>(),
    'Search Alerts Success': props<{ alerts: Alert[] }>(),
    'Search Alerts Failure': props<{ error: string }>(),

    // Selection
    'Select Alert': props<{ alert: Alert | null }>(),
    'Clear Selected Alert': emptyProps(),

    // Refresh
    'Refresh Alerts': emptyProps(),
    'Refresh Alerts Success': props<{ alerts: Alert[] }>(),
    'Refresh Alerts Failure': props<{ error: string }>(),

    // Statistics
    'Load Alert Statistics': props<{ period?: 'day' | 'week' | 'month' | 'year' }>(),
    'Load Alert Statistics Success': props<{ statistics: any }>(),
    'Load Alert Statistics Failure': props<{ error: string }>(),

    // WebSocket events (handled by effects)
    'Alert Created': props<{ alert: Alert }>(),
    'Alert Updated': props<{ alert: Alert }>(),
    'Alert Deleted': props<{ id: string }>(),

    // Clear actions
    'Clear Alert Error': emptyProps(),
    'Clear Alert State': emptyProps(),

    // Batch operations
    'Batch Update Alerts': props<{ alertIds: string[]; updates: Partial<Alert> }>(),
    'Batch Update Alerts Success': props<{ alerts: Alert[] }>(),
    'Batch Update Alerts Failure': props<{ error: string }>(),

    'Batch Delete Alerts': props<{ alertIds: string[] }>(),
    'Batch Delete Alerts Success': props<{ ids: string[] }>(),
    'Batch Delete Alerts Failure': props<{ error: string }>(),
  }
});