// User Types
export interface User {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  role: UserRole;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  preferences?: UserPreferences;
  emergencyContacts?: EmergencyContact[];
  medicalInfo?: MedicalInfo;
  devices?: Device[];
}

export interface UserPreferences {
  id: string;
  theme: 'light' | 'dark' | 'auto';
  language: string;
  timezone: string;
  notifications: NotificationPreferences;
  privacy: PrivacySettings;
}

export interface NotificationPreferences {
  email: boolean;
  sms: boolean;
  push: boolean;
  inApp: boolean;
  alertTypes: AlertType[];
}

export interface PrivacySettings {
  shareLocation: boolean;
  shareMedicalInfo: boolean;
  allowEmergencyContact: boolean;
}

export interface EmergencyContact {
  id: string;
  name: string;
  relationship: string;
  phone: string;
  email?: string;
  isPrimary: boolean;
}

export interface MedicalInfo {
  id: string;
  conditions: string;
  medications: string;
  allergies: string;
  bloodType?: string;
  insuranceProvider?: string;
}

export interface Device {
  id: string;
  deviceType: 'mobile' | 'tablet' | 'smartwatch' | 'sensor';
  deviceId: string;
  pushToken?: string;
  isActive: boolean;
  lastSeen?: string;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  USER = 'USER',
  EMERGENCY_CONTACT = 'EMERGENCY_CONTACT',
  MEDICAL_STAFF = 'MEDICAL_STAFF',
  DISPATCHER = 'DISPATCHER'
}

// Alert Types
export interface Alert {
  id: string;
  title: string;
  description: string;
  severity: AlertSeverity;
  status: AlertStatus;
  type: AlertType;
  location: Location;
  createdBy: string;
  assignedTo: string[];
  tags: string[];
  metadata: AlertMetadata;
  createdAt: string;
  updatedAt: string;
  resolvedAt?: string;
}

export interface Location {
  latitude: number;
  longitude: number;
  address?: string;
  floor?: number;
  room?: string;
  buildingCode?: string;
}

export interface AlertMetadata {
  detectionMethod: 'automatic' | 'manual' | 'sensor' | 'phone';
  equipmentId?: string;
  confidence?: number;
  sourceSystem?: string;
  relatedIncidentId?: string;
}

export enum AlertSeverity {
  CRITICAL = 'CRITICAL',
  HIGH = 'HIGH',
  MEDIUM = 'MEDIUM',
  LOW = 'LOW',
  INFO = 'INFO'
}

export enum AlertStatus {
  PENDING = 'PENDING',
  ACTIVE = 'ACTIVE',
  ACKNOWLEDGED = 'ACKNOWLEDGED',
  RESOLVED = 'RESOLVED',
  CANCELLED = 'CANCELLED'
}

export enum AlertType {
  FIRE = 'FIRE',
  MEDICAL = 'MEDICAL',
  SECURITY = 'SECURITY',
  ENVIRONMENTAL = 'ENVIRONMENTAL',
  INFRASTRUCTURE = 'INFRASTRUCTURE',
  OTHER = 'OTHER'
}

// Analytics Types
export interface Analytics {
  id: string;
  alertId: string;
  responseTime?: number;
  resolutionTime?: number;
  severity: AlertSeverity;
  locationId: string;
  metrics: Record<string, any>;
  processedAt: string;
}

export interface TrendData {
  period: string;
  periodType: 'hour' | 'day' | 'week' | 'month';
  totalAlerts: number;
  resolvedAlerts: number;
  avgResponseTime: number;
  resolutionRate: number;
}

export interface DashboardMetrics {
  timestamp: string;
  activeAlerts: number;
  totalUsers: number;
  dailyAlerts: number;
  systemUptime: number;
  avgResponseTime: number;
}

// API Response Types
export interface ApiResponse<T> {
  data: T;
  message?: string;
  success: boolean;
  timestamp: string;
}

export interface PaginatedResponse<T> {
  data: T[];
  pagination: {
    page: number;
    limit: number;
    total: number;
    totalPages: number;
  };
  success: boolean;
}

// Form Types
export interface LoginRequest {
  email: string;
  password: string;
  rememberMe?: boolean;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
  role: UserRole;
  agreeToTerms: boolean;
}

export interface CreateAlertRequest {
  title: string;
  description: string;
  severity: AlertSeverity;
  type: AlertType;
  location: Location;
  tags?: string[];
  assignedTo?: string[];
}

export interface UpdateProfileRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  preferences?: Partial<UserPreferences>;
}

// Notification Types
export interface Notification {
  id: string;
  type: 'success' | 'error' | 'warning' | 'info';
  title: string;
  message: string;
  duration?: number;
  dismissible?: boolean;
  action?: {
    label: string;
    handler: () => void;
  };
}

// WebSocket Event Types
export interface WebSocketEvent {
  type: string;
  data: any;
  timestamp: string;
}

export interface AlertEvent extends WebSocketEvent {
  type: 'alert:new' | 'alert:update' | 'alert:delete';
  data: Alert;
}

export interface SystemNotification extends WebSocketEvent {
  type: 'system:notification';
  data: Notification;
}

// Store State Types
export interface AuthState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
}

export interface AlertState {
  alerts: Alert[];
  activeAlerts: Alert[];
  selectedAlert: Alert | null;
  filters: AlertFilters;
  isLoading: boolean;
  error: string | null;
}

export interface AlertFilters {
  status?: AlertStatus[];
  severity?: AlertSeverity[];
  type?: AlertType[];
  search?: string;
  dateRange?: {
    start: Date;
    end: Date;
  };
}

// Component Props Types
export interface TableColumn<T> {
  key: keyof T;
  label: string;
  sortable?: boolean;
  render?: (value: any, item: T) => string;
}

export interface ChartData {
  labels: string[];
  datasets: {
    label: string;
    data: number[];
    backgroundColor?: string | string[];
    borderColor?: string;
    borderWidth?: number;
  }[];
}

export interface SelectOption {
  value: string | number;
  label: string;
  disabled?: boolean;
}

// Error Types
export interface ApiError {
  message: string;
  code: string;
  details?: Record<string, any>;
  timestamp: string;
}

export interface ValidationError {
  field: string;
  message: string;
}

// Utility Types
export type Optional<T, K extends keyof T> = Omit<T, K> & Partial<Pick<T, K>>;
export type RequiredFields<T, K extends keyof T> = T & Required<Pick<T, K>>;
export type DeepPartial<T> = {
  [P in keyof T]?: T[P] extends object ? DeepPartial<T[P]> : T[P];
};