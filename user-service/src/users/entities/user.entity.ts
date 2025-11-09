import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { Document } from 'mongoose';
import { ApiProperty } from '@nestjs/swagger';

export enum UserRole {
  ADMIN = 'admin',
  USER = 'user',
  EMERGENCY_CONTACT = 'emergency_contact',
  MEDICAL_STAFF = 'medical_staff',
  DISPATCHER = 'dispatcher',
}

export enum UserStatus {
  ACTIVE = 'active',
  INACTIVE = 'inactive',
  SUSPENDED = 'suspended',
  PENDING_VERIFICATION = 'pending_verification',
}

export enum VerificationMethod {
  EMAIL = 'email',
  PHONE = 'phone',
  IDENTITY = 'identity',
}

@Schema({ 
  timestamps: true,
  collection: 'users',
  toJSON: {
    transform: (doc, ret) => {
      delete ret.password;
      delete ret.__v;
      return ret;
    },
  },
})
export class User extends Document {
  @ApiProperty({ 
    description: 'Unique username', 
    example: 'johndoe',
    uniqueItems: true 
  })
  @Prop({ 
    required: true, 
    unique: true, 
    trim: true,
    lowercase: true,
    minlength: 3,
    maxlength: 50,
  })
  username: string;

  @ApiProperty({ 
    description: 'User email address', 
    example: 'john.doe@example.com' 
  })
  @Prop({ 
    required: true, 
    unique: true, 
    trim: true,
    lowercase: true,
    match: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
  })
  email: string;

  @ApiProperty({ 
    description: 'Hashed password (never store plain text)', 
    example: '$2b$12$...' 
  })
  @Prop({ 
    required: true,
    minlength: 60, // bcrypt hash length
  })
  password: string;

  @ApiProperty({ 
    description: 'User first name', 
    example: 'John' 
  })
  @Prop({ 
    required: true, 
    trim: true,
    maxlength: 50,
  })
  firstName: string;

  @ApiProperty({ 
    description: 'User last name', 
    example: 'Doe' 
  })
  @Prop({ 
    required: true, 
    trim: true,
    maxlength: 50,
  })
  lastName: string;

  @ApiProperty({ 
    description: 'Phone number', 
    example: '+1234567890' 
  })
  @Prop({ 
    trim: true,
    match: /^\+?[1-9]\d{1,14}$/,
  })
  phoneNumber?: string;

  @ApiProperty({ 
    description: 'User avatar URL', 
    example: 'https://example.com/avatar.jpg' 
  })
  @Prop({ trim: true })
  avatarUrl?: string;

  @ApiProperty({ 
    description: 'User role in the system', 
    enum: UserRole,
    example: UserRole.USER 
  })
  @Prop({ 
    enum: UserRole,
    default: UserRole.USER,
  })
  role: UserRole;

  @ApiProperty({ 
    description: 'User account status', 
    enum: UserStatus,
    example: UserStatus.ACTIVE 
  })
  @Prop({ 
    enum: UserStatus,
    default: UserStatus.PENDING_VERIFICATION,
  })
  status: UserStatus;

  @ApiProperty({ 
    description: 'Account verification status', 
    example: true 
  })
  @Prop({ default: false })
  isVerified: boolean;

  @ApiProperty({ 
    description: 'Email verification timestamp' 
  })
  @Prop()
  emailVerifiedAt?: Date;

  @ApiProperty({ 
    description: 'Phone verification timestamp' 
  })
  @Prop()
  phoneVerifiedAt?: Date;

  @ApiProperty({ 
    description: 'Last login timestamp' 
  })
  @Prop()
  lastLoginAt?: Date;

  @ApiProperty({ 
    description: 'Failed login attempts count' 
  })
  @Prop({ default: 0 })
  failedLoginAttempts: number;

  @ApiProperty({ 
    description: 'Account lockout timestamp' 
  })
  @Prop()
  lockedUntil?: Date;

  @ApiProperty({ 
    description: 'Password reset token' 
  })
  @Prop()
  resetPasswordToken?: string;

  @ApiProperty({ 
    description: 'Password reset token expiration' 
  })
  @Prop()
  resetPasswordExpires?: Date;

  @ApiProperty({ 
    description: 'Email verification token' 
  })
  @Prop()
  emailVerificationToken?: string;

  @ApiProperty({ 
    description: 'Email verification token expiration' 
  })
  @Prop()
  emailVerificationExpires?: Date;

  @ApiProperty({ 
    description: 'Two-factor authentication secret' 
  })
  @Prop()
  twoFactorSecret?: string;

  @ApiProperty({ 
    description: 'Two-factor authentication enabled' 
  })
  @Prop({ default: false })
  isTwoFactorEnabled: boolean;

  @ApiProperty({ 
    description: 'User preferences as JSON' 
  })
  @Prop({ type: Object, default: {} })
  preferences: Record<string, any>;

  @ApiProperty({ 
    description: 'Emergency contact information' 
  })
  @Prop({ type: Object, default: {} })
  emergencyContact?: {
    name?: string;
    phone?: string;
    email?: string;
    relationship?: string;
  };

  @ApiProperty({ 
    description: 'Medical information' 
  })
  @Prop({ type: Object, default: {} })
  medicalInfo?: {
    allergies?: string[];
    conditions?: string[];
    medications?: string[];
    bloodType?: string;
    doctorContact?: string;
  };

  @ApiProperty({ 
    description: 'Profile completion percentage' 
  })
  @Prop({ min: 0, max: 100, default: 0 })
  profileCompletion: number;

  @ApiProperty({ 
    description: 'User timezone' 
  })
  @Prop({ default: 'UTC' })
  timezone: string;

  @ApiProperty({ 
    description: 'User language preference' 
  })
  @Prop({ default: 'en' })
  language: string;

  @ApiProperty({ 
    description: 'User notification settings' 
  })
  @Prop({ type: Object, default: {} })
  notifications: {
    email?: boolean;
    sms?: boolean;
    push?: boolean;
    marketing?: boolean;
  };

  @ApiProperty({ 
    description: 'Device information for push notifications' 
  })
  @Prop({ type: Array, default: [] })
  devices: Array<{
    deviceId: string;
    deviceType: string;
    deviceName: string;
    pushToken?: string;
    isActive: boolean;
    lastActiveAt: Date;
  }>;

  @ApiProperty({ 
    description: 'Privacy settings' 
  })
  @Prop({ type: Object, default: {} })
  privacy: {
    shareLocation?: boolean;
    shareWithEmergencyContacts?: boolean;
    allowAnalytics?: boolean;
    dataRetentionDays?: number;
  };

  @ApiProperty({ 
    description: 'User terms acceptance' 
  })
  @Prop({ 
    type: Object, 
    default: { 
      termsAccepted: false,
      privacyAccepted: false,
      marketingAccepted: false 
    } 
  })
  consents: {
    termsAccepted: boolean;
    termsAcceptedAt?: Date;
    privacyAccepted: boolean;
    privacyAcceptedAt?: Date;
    marketingAccepted: boolean;
    marketingAcceptedAt?: Date;
  };

  @ApiProperty({ 
    description: 'Account deletion request' 
  })
  @Prop({ type: Object })
  deletionRequest?: {
    requestedAt: Date;
    reason?: string;
    confirmationToken: string;
    scheduledFor: Date;
  };

  @ApiProperty({ 
    description: 'User activity tracking' 
  })
  @Prop({ type: Object, default: {} })
  activity: {
    lastActiveAt: Date;
    sessionsCount: number;
    totalLoginTime: number; // in minutes
    featureUsage: Record<string, number>;
  };

  @ApiProperty({ 
    description: 'Admin notes' 
  })
  @Prop({ type: Array, default: [] })
  adminNotes: Array<{
    addedBy: string;
    note: string;
    addedAt: Date;
    category: string;
  }>;
}

export const UserSchema = SchemaFactory.createForClass(User);

// Indexes for performance
UserSchema.index({ email: 1 });
UserSchema.index({ username: 1 });
UserSchema.index({ role: 1 });
UserSchema.index({ status: 1 });
UserSchema.index({ createdAt: -1 });
UserSchema.index({ lastLoginAt: -1 });
UserSchema.index({ 'consents.termsAcceptedAt': 1 });
UserSchema.index({ 'activity.lastActiveAt': 1 });

// Virtual for full name
UserSchema.virtual('fullName').get(function() {
  return `${this.firstName} ${this.lastName}`;
});

// Virtual for account age
UserSchema.virtual('accountAgeInDays').get(function() {
  const now = new Date();
  const created = new Date(this.createdAt);
  return Math.floor((now.getTime() - created.getTime()) / (1000 * 60 * 60 * 24));
});

// Virtual for account lock status
UserSchema.virtual('isLocked').get(function() {
  return this.lockedUntil && this.lockedUntil > new Date();
});

// Pre-save middleware to update profile completion
UserSchema.pre('save', function(next) {
  if (this.isModified('firstName') || this.isModified('lastName') || 
      this.isModified('email') || this.isModified('phoneNumber')) {
    this.updateProfileCompletion();
  }
  next();
});

// Method to calculate profile completion
UserSchema.methods.updateProfileCompletion = function() {
  let completion = 0;
  
  if (this.firstName) completion += 15;
  if (this.lastName) completion += 15;
  if (this.email) completion += 15;
  if (this.phoneNumber) completion += 10;
  if (this.avatarUrl) completion += 5;
  if (this.emergencyContact && this.emergencyContact.name) completion += 10;
  if (this.medicalInfo && this.medicalInfo.allergies) completion += 5;
  if (this.preferences && Object.keys(this.preferences).length > 0) completion += 5;
  if (this.isVerified) completion += 10;
  if (this.consents.termsAccepted) completion += 10;
  
  this.profileCompletion = Math.min(completion, 100);
};

// Method to check if account is locked
UserSchema.methods.isAccountLocked = function() {
  return this.lockedUntil && this.lockedUntil > new Date();
};

// Method to increment failed login attempts
UserSchema.methods.incrementFailedAttempts = function() {
  if (this.failedLoginAttempts < 5) {
    this.failedLoginAttempts += 1;
  } else {
    // Lock account for 15 minutes
    this.lockedUntil = new Date(Date.now() + 15 * 60 * 1000);
  }
};

// Method to reset failed login attempts
UserSchema.methods.resetFailedAttempts = function() {
  this.failedLoginAttempts = 0;
  this.lockedUntil = undefined;
  this.lastLoginAt = new Date();
};