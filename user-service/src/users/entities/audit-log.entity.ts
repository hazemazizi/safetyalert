import { Entity, PrimaryGeneratedColumn, Column, CreateDateColumn, Index } from 'typeorm';

export enum AuditEventType {
  USER_LOGIN = 'user_login',
  USER_LOGOUT = 'user_logout',
  USER_CREATED = 'user_created',
  USER_UPDATED = 'user_updated',
  USER_DELETED = 'user_deleted',
  USER_PASSWORD_CHANGED = 'user_password_changed',
  USER_PROFILE_UPDATED = 'user_profile_updated',
  USER_EMAIL_VERIFIED = 'user_email_verified',
  USER_PHONE_VERIFIED = 'user_phone_verified',
  USER_ACCOUNT_LOCKED = 'user_account_locked',
  USER_ACCOUNT_UNLOCKED = 'user_account_unlocked',
  USER_ROLE_CHANGED = 'user_role_changed',
  USER_STATUS_CHANGED = 'user_status_changed',
  FAILED_LOGIN_ATTEMPT = 'failed_login_attempt',
  PASSWORD_RESET_REQUESTED = 'password_reset_requested',
  PASSWORD_RESET_COMPLETED = 'password_reset_completed',
  EMAIL_VERIFICATION_SENT = 'email_verification_sent',
  TWO_FACTOR_ENABLED = 'two_factor_enabled',
  TWO_FACTOR_DISABLED = 'two_factor_disabled',
  DEVICE_REGISTERED = 'device_registered',
  DEVICE_DEREGISTERED = 'device_deregistered',
  PRIVACY_SETTINGS_UPDATED = 'privacy_settings_updated',
  EMERGENCY_CONTACT_UPDATED = 'emergency_contact_updated',
  MEDICAL_INFO_UPDATED = 'medical_info_updated',
  PROFILE_COMPLETED = 'profile_completed',
  CONSENT_GIVEN = 'consent_given',
  CONSENT_WITHDRAWN = 'consent_withdrawn',
  ADMIN_ACTION = 'admin_action',
  SECURITY_EVENT = 'security_event',
  DATA_EXPORT = 'data_export',
  DATA_DELETION = 'data_deletion',
}

export enum AuditSeverity {
  LOW = 'low',
  MEDIUM = 'medium',
  HIGH = 'high',
  CRITICAL = 'critical',
}

@Entity('audit_logs')
@Index(['userId', 'createdAt'])
@Index(['eventType', 'createdAt'])
@Index(['severity', 'createdAt'])
@Index(['ipAddress', 'createdAt'])
export class AuditLog {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column({ nullable: true })
  userId: string;

  @Column({ type: 'enum', enum: AuditEventType })
  eventType: AuditEventType;

  @Column({ type: 'enum', enum: AuditSeverity, default: AuditSeverity.LOW })
  severity: AuditSeverity;

  @Column({ type: 'text' })
  description: string;

  @Column({ type: 'jsonb', nullable: true })
  metadata: Record<string, any>;

  @Column({ type: 'jsonb', nullable: true })
  oldValues: Record<string, any>;

  @Column({ type: 'jsonb', nullable: true })
  newValues: Record<string, any>;

  @Column({ type: 'inet', nullable: true })
  ipAddress: string;

  @Column({ type: 'varchar', nullable: true })
  userAgent: string;

  @Column({ type: 'varchar', nullable: true })
  sessionId: string;

  @Column({ type: 'varchar', nullable: true })
  deviceId: string;

  @Column({ type: 'varchar', nullable: true })
  deviceType: string;

  @Column({ type: 'varchar', nullable: true })
  browser: string;

  @Column({ type: 'varchar', nullable: true })
  operatingSystem: string;

  @Column({ type: 'varchar', nullable: true })
  location: string;

  @Column({ type: 'varchar', nullable: true })
  requestId: string;

  @Column({ type: 'varchar', nullable: true })
  serviceName: string;

  @Column({ type: 'varchar', nullable: true })
  correlationId: string;

  @Column({ type: 'boolean', default: false })
  isSystemGenerated: boolean;

  @Column({ type: 'boolean', default: false })
  isSecurityEvent: boolean;

  @Column({ type: 'boolean', default: false })
  requiresReview: boolean;

  @Column({ type: 'text', nullable: true })
  reviewNotes: string;

  @Column({ type: 'varchar', nullable: true })
  reviewedBy: string;

  @Column({ type: 'timestamp', nullable: true })
  reviewedAt: Date;

  @CreateDateColumn()
  createdAt: Date;
}