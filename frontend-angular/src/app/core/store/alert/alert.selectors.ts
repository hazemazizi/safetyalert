import { createSelector, createFeatureSelector } from '@ngrx/store';
import { AlertState } from './alert.reducer';
import { Alert, AlertStatus, AlertSeverity, AlertType } from '../../models/types';

export const selectAlertState = createFeatureSelector<AlertState>('alert');

export const selectAllAlerts = createSelector(
  selectAlertState,
  (state) => state.alerts
);

export const selectActiveAlerts = createSelector(
  selectAlertState,
  (state) => state.activeAlerts
);

export const selectSelectedAlert = createSelector(
  selectAlertState,
  (state) => state.selectedAlert
);

export const selectAlertFilters = createSelector(
  selectAlertState,
  (state) => state.filters
);

export const selectAlertPagination = createSelector(
  selectAlertState,
  (state) => state.pagination
);

export const selectAlertStatistics = createSelector(
  selectAlertState,
  (state) => state.statistics
);

export const selectAlertLoading = createSelector(
  selectAlertState,
  (state) => state.isLoading
);

export const selectAlertError = createSelector(
  selectAlertState,
  (state) => state.error
);

export const selectAlertIsInitialized = createSelector(
  selectAlertState,
  (state) => state.isInitialized
);

// Filtered selectors
export const selectAlertsByStatus = (status: AlertStatus) =>
  createSelector(selectAllAlerts, (alerts) =>
    alerts.filter((alert) => alert.status === status)
  );

export const selectAlertsBySeverity = (severity: AlertSeverity) =>
  createSelector(selectAllAlerts, (alerts) =>
    alerts.filter((alert) => alert.severity === severity)
  );

export const selectAlertsByType = (type: AlertType) =>
  createSelector(selectAllAlerts, (alerts) =>
    alerts.filter((alert) => alert.type === type)
  );

export const selectAlertsByUser = (userId: string) =>
  createSelector(selectAllAlerts, (alerts) =>
    alerts.filter((alert) => 
      alert.createdBy === userId || alert.assignedTo.includes(userId)
    )
  );

export const selectAlertsInTimeRange = (startDate: Date, endDate: Date) =>
  createSelector(selectAllAlerts, (alerts) =>
    alerts.filter((alert) => {
      const alertDate = new Date(alert.createdAt);
      return alertDate >= startDate && alertDate <= endDate;
    })
  );

export const selectAlertsByLocation = (latitude: number, longitude: number, radiusKm: number) =>
  createSelector(selectAllAlerts, (alerts) =>
    alerts.filter((alert) => {
      if (!alert.location) return false;
      
      const distance = calculateDistance(
        latitude,
        longitude,
        alert.location.latitude,
        alert.location.longitude
      );
      return distance <= radiusKm;
    })
  );

// Count selectors
export const selectActiveAlertsCount = createSelector(
  selectActiveAlerts,
  (alerts) => alerts.length
);

export const selectCriticalAlertsCount = createSelector(
  selectAllAlerts,
  (alerts) => alerts.filter((alert) => alert.severity === 'CRITICAL' && alert.status === 'ACTIVE').length
);

export const selectAlertsCountByStatus = createSelector(
  selectAllAlerts,
  (alerts) => {
    const counts: Record<AlertStatus, number> = {
      PENDING: 0,
      ACTIVE: 0,
      ACKNOWLEDGED: 0,
      RESOLVED: 0,
      CANCELLED: 0,
    };
    
    alerts.forEach((alert) => {
      counts[alert.status]++;
    });
    
    return counts;
  }
);

export const selectAlertsCountBySeverity = createSelector(
  selectAllAlerts,
  (alerts) => {
    const counts: Record<AlertSeverity, number> = {
      CRITICAL: 0,
      HIGH: 0,
      MEDIUM: 0,
      LOW: 0,
      INFO: 0,
    };
    
    alerts.forEach((alert) => {
      counts[alert.severity]++;
    });
    
    return counts;
  }
);

export const selectAlertsCountByType = createSelector(
  selectAllAlerts,
  (alerts) => {
    const counts: Record<AlertType, number> = {
      FIRE: 0,
      MEDICAL: 0,
      SECURITY: 0,
      ENVIRONMENTAL: 0,
      INFRASTRUCTURE: 0,
      OTHER: 0,
    };
    
    alerts.forEach((alert) => {
      counts[alert.type]++;
    });
    
    return counts;
  }
);

// Search and filter selectors
export const selectFilteredAlerts = createSelector(
  selectAllAlerts,
  selectAlertFilters,
  (alerts, filters) => {
    let filtered = [...alerts];

    if (filters.status?.length) {
      filtered = filtered.filter(alert => filters.status!.includes(alert.status));
    }

    if (filters.severity?.length) {
      filtered = filtered.filter(alert => filters.severity!.includes(alert.severity));
    }

    if (filters.type?.length) {
      filtered = filtered.filter(alert => filters.type!.includes(alert.type));
    }

    if (filters.search) {
      const searchTerm = filters.search.toLowerCase();
      filtered = filtered.filter(alert =>
        alert.title.toLowerCase().includes(searchTerm) ||
        alert.description.toLowerCase().includes(searchTerm) ||
        alert.tags.some(tag => tag.toLowerCase().includes(searchTerm))
      );
    }

    if (filters.dateRange) {
      filtered = filtered.filter(alert => {
        const alertDate = new Date(alert.createdAt);
        return alertDate >= filters.dateRange!.start && alertDate <= filters.dateRange!.end;
      });
    }

    return filtered;
  }
);

// Summary selectors
export const selectAlertSummary = createSelector(
  selectAllAlerts,
  (alerts) => {
    const total = alerts.length;
    const active = alerts.filter(a => a.status === 'ACTIVE').length;
    const critical = alerts.filter(a => a.severity === 'CRITICAL' && a.status === 'ACTIVE').length;
    const resolved = alerts.filter(a => a.status === 'RESOLVED').length;
    const pending = alerts.filter(a => a.status === 'PENDING').length;

    return {
      total,
      active,
      critical,
      resolved,
      pending,
      resolvedRate: total > 0 ? (resolved / total) * 100 : 0,
    };
  }
);

export const selectRecentAlerts = createSelector(
  selectAllAlerts,
  (alerts) => {
    return [...alerts]
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 10);
  }
);

export const selectTopLocations = createSelector(
  selectAllAlerts,
  (alerts) => {
    const locationCount: Record<string, number> = {};
    
    alerts.forEach(alert => {
      if (alert.location?.address) {
        locationCount[alert.location.address] = (locationCount[alert.location.address] || 0) + 1;
      }
    });

    return Object.entries(locationCount)
      .sort(([,a], [,b]) => b - a)
      .slice(0, 10)
      .map(([address, count]) => ({ address, count }));
  }
);

export const selectAlertTrends = createSelector(
  selectAllAlerts,
  (alerts) => {
    // Group alerts by date for trend analysis
    const trends: Record<string, { date: string; count: number; resolved: number }> = {};
    
    alerts.forEach(alert => {
      const date = alert.createdAt.split('T')[0]; // Get date part only
      if (!trends[date]) {
        trends[date] = { date, count: 0, resolved: 0 };
      }
      trends[date].count++;
      if (alert.status === 'RESOLVED') {
        trends[date].resolved++;
      }
    });

    return Object.values(trends).sort((a, b) => a.date.localeCompare(b.date));
  }
);

// Utility function for distance calculation
function calculateDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6371; // Earth's radius in kilometers
  const dLat = (lat2 - lat1) * Math.PI / 180;
  const dLon = (lon2 - lon1) * Math.PI / 180;
  const a = 
    Math.sin(dLat/2) * Math.sin(dLat/2) +
    Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) * 
    Math.sin(dLon/2) * Math.sin(dLon/2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
  return R * c;
}

// Navigation helpers
export const selectHasNextPage = createSelector(
  selectAlertPagination,
  (pagination) => pagination.currentPage < pagination.totalPages
);

export const selectHasPreviousPage = createSelector(
  selectAlertPagination,
  (pagination) => pagination.currentPage > 1
);

export const selectCanLoadMore = createSelector(
  selectHasNextPage,
  selectAlertLoading,
  (hasNext, isLoading) => hasNext && !isLoading
);