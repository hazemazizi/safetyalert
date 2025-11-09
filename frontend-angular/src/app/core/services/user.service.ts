import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { 
  User, 
  EmergencyContact, 
  MedicalInfo, 
  Device, 
  UpdateProfileRequest,
  PaginatedResponse,
  ApiResponse
} from '../models/types';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  constructor(private apiService: ApiService) {}

  // User Profile Management
  getProfile(): Observable<ApiResponse<User>> {
    return this.apiService.get<User>('/users/profile');
  }

  updateProfile(updates: UpdateProfileRequest): Observable<ApiResponse<User>> {
    return this.apiService.put<User>('/users/profile', updates);
  }

  deleteAccount(): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/users/profile');
  }

  // User List Management (Admin only)
  getUsers(page = 1, limit = 20, search?: string): Observable<ApiResponse<PaginatedResponse<User>>> {
    const params: any = { page, limit };
    if (search) {
      params.search = search;
    }
    return this.apiService.get<PaginatedResponse<User>>('/users', params);
  }

  getUserById(id: string): Observable<ApiResponse<User>> {
    return this.apiService.get<User>(`/users/${id}`);
  }

  createUser(userData: Partial<User>): Observable<ApiResponse<User>> {
    return this.apiService.post<User>('/users', userData);
  }

  updateUser(id: string, updates: Partial<User>): Observable<ApiResponse<User>> {
    return this.apiService.put<User>(`/users/${id}`, updates);
  }

  deleteUser(id: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>(`/users/${id}`);
  }

  // Emergency Contacts Management
  getEmergencyContacts(): Observable<ApiResponse<EmergencyContact[]>> {
    return this.apiService.get<EmergencyContact[]>('/users/emergency-contacts');
  }

  addEmergencyContact(contact: Omit<EmergencyContact, 'id'>): Observable<ApiResponse<EmergencyContact>> {
    return this.apiService.post<EmergencyContact>('/users/emergency-contacts', contact);
  }

  updateEmergencyContact(id: string, updates: Partial<EmergencyContact>): Observable<ApiResponse<EmergencyContact>> {
    return this.apiService.put<EmergencyContact>(`/users/emergency-contacts/${id}`, updates);
  }

  deleteEmergencyContact(id: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>(`/users/emergency-contacts/${id}`);
  }

  setPrimaryEmergencyContact(id: string): Observable<ApiResponse<void>> {
    return this.apiService.patch<void>(`/users/emergency-contacts/${id}/primary`);
  }

  // Medical Information Management
  getMedicalInfo(): Observable<ApiResponse<MedicalInfo>> {
    return this.apiService.get<MedicalInfo>('/users/medical-info');
  }

  updateMedicalInfo(medicalInfo: Omit<MedicalInfo, 'id' | 'userId'>): Observable<ApiResponse<MedicalInfo>> {
    return this.apiService.put<MedicalInfo>('/users/medical-info', medicalInfo);
  }

  deleteMedicalInfo(): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/users/medical-info');
  }

  // Device Management
  getDevices(): Observable<ApiResponse<Device[]>> {
    return this.apiService.get<Device[]>('/users/devices');
  }

  addDevice(device: Omit<Device, 'id' | 'lastSeen'>): Observable<ApiResponse<Device>> {
    return this.apiService.post<Device>('/users/devices', device);
  }

  updateDevice(id: string, updates: Partial<Device>): Observable<ApiResponse<Device>> {
    return this.apiService.put<Device>(`/users/devices/${id}`, updates);
  }

  removeDevice(id: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>(`/users/devices/${id}`);
  }

  registerPushToken(token: string, deviceType: string): Observable<ApiResponse<Device>> {
    return this.apiService.post<Device>('/users/devices/register-push', {
      pushToken: token,
      deviceType
    });
  }

  unregisterPushToken(token: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/users/devices/unregister-push', { 
      body: { pushToken: token }
    });
  }

  // User Preferences
  getPreferences(): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/users/preferences');
  }

  updatePreferences(preferences: any): Observable<ApiResponse<any>> {
    return this.apiService.put<any>('/users/preferences', preferences);
  }

  // User Activity & Analytics
  getUserActivity(userId?: string, period = 'week'): Observable<ApiResponse<any>> {
    const endpoint = userId ? `/users/${userId}/activity` : '/users/activity';
    return this.apiService.get<any>(endpoint, { period });
  }

  getUserStatistics(userId?: string): Observable<ApiResponse<any>> {
    const endpoint = userId ? `/users/${userId}/statistics` : '/users/statistics';
    return this.apiService.get<any>(endpoint);
  }

  // User Search and Filtering
  searchUsers(query: string, filters?: any): Observable<ApiResponse<User[]>> {
    const params: any = { query, ...filters };
    return this.apiService.get<User[]>('/users/search', params);
  }

  getUsersByRole(role: string, page = 1, limit = 20): Observable<ApiResponse<PaginatedResponse<User>>> {
    return this.apiService.get<PaginatedResponse<User>>(`/users/role/${role}`, { page, limit });
  }

  getUsersByStatus(active: boolean, page = 1, limit = 20): Observable<ApiResponse<PaginatedResponse<User>>> {
    return this.apiService.get<PaginatedResponse<User>>('/users/status', { 
      page, 
      limit, 
      active: active.toString() 
    });
  }

  // User Role Management
  updateUserRole(userId: string, role: string): Observable<ApiResponse<User>> {
    return this.apiService.patch<User>(`/users/${userId}/role`, { role });
  }

  activateUser(userId: string): Observable<ApiResponse<User>> {
    return this.apiService.patch<User>(`/users/${userId}/activate`);
  }

  deactivateUser(userId: string): Observable<ApiResponse<User>> {
    return this.apiService.patch<User>(`/users/${userId}/deactivate`);
  }

  // User Password Management
  changePassword(currentPassword: string, newPassword: string): Observable<ApiResponse<void>> {
    return this.apiService.patch<void>('/users/change-password', {
      currentPassword,
      newPassword
    });
  }

  // User Avatar/Profile Picture
  uploadAvatar(file: File): Observable<ApiResponse<{ avatarUrl: string }>> {
    return this.apiService.upload<{ avatarUrl: string }>('/users/avatar', file);
  }

  deleteAvatar(): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/users/avatar');
  }

  // Bulk Operations (Admin)
  bulkUpdateUsers(userIds: string[], updates: Partial<User>): Observable<ApiResponse<User[]>> {
    return this.apiService.patch<User[]>('/users/bulk', {
      userIds,
      updates
    });
  }

  bulkDeleteUsers(userIds: string[]): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/users/bulk', {
      body: { userIds }
    });
  }

  bulkExportUsers(filters?: any, format: 'csv' | 'json' = 'csv'): Observable<Blob> {
    const params: any = { format, ...filters };
    return this.apiService.download(`/users/export?${new URLSearchParams(params).toString()}`);
  }

  // User Permissions and Access
  getUserPermissions(userId?: string): Observable<ApiResponse<string[]>> {
    const endpoint = userId ? `/users/${userId}/permissions` : '/users/permissions';
    return this.apiService.get<string[]>(endpoint);
  }

  checkPermission(permission: string): Observable<ApiResponse<{ hasPermission: boolean }>> {
    return this.apiService.get<{ hasPermission: boolean }>('/users/permissions/check', { permission });
  }

  // User Sessions and Security
  getUserSessions(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<any[]>('/users/sessions');
  }

  terminateSession(sessionId: string): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>(`/users/sessions/${sessionId}`);
  }

  terminateAllSessions(): Observable<ApiResponse<void>> {
    return this.apiService.delete<void>('/users/sessions/all');
  }

  // User Notifications
  getNotificationSettings(): Observable<ApiResponse<any>> {
    return this.apiService.get<any>('/users/notifications');
  }

  updateNotificationSettings(settings: any): Observable<ApiResponse<any>> {
    return this.apiService.put<any>('/users/notifications', settings);
  }

  // User Import/Export
  importUsers(file: File): Observable<ApiResponse<{ imported: number; errors: any[] }>> {
    return this.apiService.upload<{ imported: number; errors: any[] }>('/users/import', file);
  }

  exportUsers(filters?: any, format: 'csv' | 'json' = 'csv'): Observable<Blob> {
    const params: any = { format, ...filters };
    return this.apiService.download(`/users/export?${new URLSearchParams(params).toString()}`);
  }
}