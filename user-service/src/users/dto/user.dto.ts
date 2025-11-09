import { ApiProperty } from '@nestjs/swagger';
import { 
  IsString, 
  IsEmail, 
  IsOptional, 
  IsEnum, 
  IsBoolean, 
  IsArray, 
  IsObject,
  IsDateString,
  Matches,
  MinLength,
  MaxLength,
  ValidateNested
} from 'class-validator';
import { Type } from 'class-transformer';
import { UserRole, UserStatus } from '../entities/user.entity';

export class CreateUserDto {
  @ApiProperty({ 
    description: 'Unique username', 
    example: 'johndoe',
    minLength: 3,
    maxLength: 50 
  })
  @IsString()
  @Matches(/^[a-zA-Z0-9_]+$/, {
    message: 'Username can only contain letters, numbers, and underscores'
  })
  username: string;

  @ApiProperty({ 
    description: 'User email address', 
    example: 'john.doe@example.com' 
  })
  @IsEmail()
  email: string;

  @ApiProperty({ 
    description: 'User password', 
    example: 'SecurePassword123!',
    minLength: 8 
  })
  @IsString()
  @MinLength(8)
  password: string;

  @ApiProperty({ 
    description: 'User first name', 
    example: 'John',
    maxLength: 50 
  })
  @IsString()
  @Matches(/^[a-zA-Z\s]+$/, {
    message: 'First name can only contain letters and spaces'
  })
  firstName: string;

  @ApiProperty({ 
    description: 'User last name', 
    example: 'Doe',
    maxLength: 50 
  })
  @IsString()
  @Matches(/^[a-zA-Z\s]+$/, {
    message: 'Last name can only contain letters and spaces'
  })
  lastName: string;

  @ApiProperty({ 
    description: 'Phone number with country code', 
    example: '+1234567890',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^\+?[1-9]\d{1,14}$/, {
    message: 'Phone number must be in international format'
  })
  phoneNumber?: string;

  @ApiProperty({ 
    description: 'User role', 
    enum: UserRole,
    example: UserRole.USER,
    required: false 
  })
  @IsOptional()
  @IsEnum(UserRole)
  role?: UserRole;

  @ApiProperty({ 
    description: 'User timezone', 
    example: 'America/New_York',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^[A-Za-z_\/]+$/, {
    message: 'Invalid timezone format'
  })
  timezone?: string;

  @ApiProperty({ 
    description: 'User language preference', 
    example: 'en',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^[a-z]{2}$/, {
    message: 'Language must be a 2-letter ISO code'
  })
  language?: string;
}

export class UpdateUserDto {
  @ApiProperty({ 
    description: 'User first name', 
    example: 'John',
    maxLength: 50,
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^[a-zA-Z\s]+$/, {
    message: 'First name can only contain letters and spaces'
  })
  firstName?: string;

  @ApiProperty({ 
    description: 'User last name', 
    example: 'Doe',
    maxLength: 50,
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^[a-zA-Z\s]+$/, {
    message: 'Last name can only contain letters and spaces'
  })
  lastName?: string;

  @ApiProperty({ 
    description: 'Phone number with country code', 
    example: '+1234567890',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^\+?[1-9]\d{1,14}$/, {
    message: 'Phone number must be in international format'
  })
  phoneNumber?: string;

  @ApiProperty({ 
    description: 'User avatar URL', 
    example: 'https://example.com/avatar.jpg',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^https?:\/\/.+/, {
    message: 'Avatar URL must be a valid HTTP/HTTPS URL'
  })
  avatarUrl?: string;

  @ApiProperty({ 
    description: 'User timezone', 
    example: 'America/New_York',
    required: false 
  })
  @IsOptional()
  @IsString()
  timezone?: string;

  @ApiProperty({ 
    description: 'User language preference', 
    example: 'en',
    required: false 
  })
  @IsOptional()
  @IsString()
  language?: string;

  @ApiProperty({ 
    description: 'User preferences', 
    example: { theme: 'dark', notifications: { email: true } },
    required: false 
  })
  @IsOptional()
  @IsObject()
  preferences?: Record<string, any>;

  @ApiProperty({ 
    description: 'User privacy settings', 
    example: { shareLocation: true, allowAnalytics: false },
    required: false 
  })
  @IsOptional()
  @IsObject()
  privacy?: {
    shareLocation?: boolean;
    shareWithEmergencyContacts?: boolean;
    allowAnalytics?: boolean;
    dataRetentionDays?: number;
  };
}

export class UpdateUserRoleDto {
  @ApiProperty({ 
    description: 'User role', 
    enum: UserRole,
    example: UserRole.ADMIN 
  })
  @IsEnum(UserRole)
  role: UserRole;
}

export class UpdateUserStatusDto {
  @ApiProperty({ 
    description: 'User status', 
    enum: UserStatus,
    example: UserStatus.ACTIVE 
  })
  @IsEnum(UserStatus)
  status: UserStatus;

  @ApiProperty({ 
    description: 'Reason for status change', 
    example: 'User requested account activation',
    required: false 
  })
  @IsOptional()
  @IsString()
  @MaxLength(500)
  reason?: string;
}

export class EmergencyContactDto {
  @ApiProperty({ 
    description: 'Emergency contact name', 
    example: 'Jane Doe' 
  })
  @IsString()
  @MaxLength(100)
  name: string;

  @ApiProperty({ 
    description: 'Emergency contact phone', 
    example: '+1234567890' 
  })
  @IsString()
  @Matches(/^\+?[1-9]\d{1,14}$/, {
    message: 'Phone number must be in international format'
  })
  phone: string;

  @ApiProperty({ 
    description: 'Emergency contact email', 
    example: 'jane.doe@example.com',
    required: false 
  })
  @IsOptional()
  @IsEmail()
  email?: string;

  @ApiProperty({ 
    description: 'Relationship to user', 
    example: 'Spouse' 
  })
  @IsString()
  @MaxLength(50)
  relationship: string;
}

export class MedicalInfoDto {
  @ApiProperty({ 
    description: 'Known allergies', 
    example: ['Penicillin', 'Peanuts'],
    required: false 
  })
  @IsOptional()
  @IsArray()
  @IsString({ each: true })
  allergies?: string[];

  @ApiProperty({ 
    description: 'Medical conditions', 
    example: ['Diabetes', 'Hypertension'],
    required: false 
  })
  @IsOptional()
  @IsArray()
  @IsString({ each: true })
  conditions?: string[];

  @ApiProperty({ 
    description: 'Current medications', 
    example: ['Metformin 500mg', 'Lisinopril 10mg'],
    required: false 
  })
  @IsOptional()
  @IsArray()
  @IsString({ each: true })
  medications?: string[];

  @ApiProperty({ 
    description: 'Blood type', 
    example: 'A+',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^[ABO][+-]$/, {
    message: 'Blood type must be in format A+, B-, AB+, or O-'
  })
  bloodType?: string;

  @ApiProperty({ 
    description: 'Doctor contact information', 
    example: 'Dr. Smith - (555) 123-4567',
    required: false 
  })
  @IsOptional()
  @IsString()
  @MaxLength(200)
  doctorContact?: string;
}

export class NotificationSettingsDto {
  @ApiProperty({ 
    description: 'Email notifications enabled', 
    example: true,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  email?: boolean;

  @ApiProperty({ 
    description: 'SMS notifications enabled', 
    example: false,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  sms?: boolean;

  @ApiProperty({ 
    description: 'Push notifications enabled', 
    example: true,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  push?: boolean;

  @ApiProperty({ 
    description: 'Marketing emails enabled', 
    example: false,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  marketing?: boolean;
}

export class ConsentsDto {
  @ApiProperty({ 
    description: 'Terms of service accepted', 
    example: true 
  })
  @IsBoolean()
  termsAccepted: boolean;

  @ApiProperty({ 
    description: 'Privacy policy accepted', 
    example: true 
  })
  @IsBoolean()
  privacyAccepted: boolean;

  @ApiProperty({ 
    description: 'Marketing consent given', 
    example: false,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  marketingAccepted?: boolean;
}

export class UserQueryDto {
  @ApiProperty({ 
    description: 'Search by username or email', 
    example: 'john',
    required: false 
  })
  @IsOptional()
  @IsString()
  search?: string;

  @ApiProperty({ 
    description: 'Filter by role', 
    enum: UserRole,
    required: false 
  })
  @IsOptional()
  @IsEnum(UserRole)
  role?: UserRole;

  @ApiProperty({ 
    description: 'Filter by status', 
    enum: UserStatus,
    required: false 
  })
  @IsOptional()
  @IsEnum(UserStatus)
  status?: UserStatus;

  @ApiProperty({ 
    description: 'Filter by verification status', 
    example: true,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  isVerified?: boolean;

  @ApiProperty({ 
    description: 'Page number (starting from 1)', 
    example: 1,
    required: false 
  })
  @IsOptional()
  @Type(() => Number)
  page?: number = 1;

  @ApiProperty({ 
    description: 'Items per page', 
    example: 20,
    required: false 
  })
  @IsOptional()
  @Type(() => Number)
  limit?: number = 20;

  @ApiProperty({ 
    description: 'Sort field', 
    example: 'createdAt',
    required: false 
  })
  @IsOptional()
  @IsString()
  sort?: string = 'createdAt';

  @ApiProperty({ 
    description: 'Sort order', 
    example: 'desc',
    required: false 
  })
  @IsOptional()
  @IsString()
  @Matches(/^(asc|desc)$/, {
    message: 'Sort order must be either asc or desc'
  })
  order?: 'asc' | 'desc' = 'desc';
}

export class DeviceRegistrationDto {
  @ApiProperty({ 
    description: 'Device ID' 
  })
  @IsString()
  deviceId: string;

  @ApiProperty({ 
    description: 'Device type', 
    example: 'mobile' 
  })
  @IsString()
  deviceType: string;

  @ApiProperty({ 
    description: 'Device name', 
    example: 'iPhone 14' 
  })
  @IsString()
  deviceName: string;

  @ApiProperty({ 
    description: 'Push notification token', 
    example: 'device_push_token_here',
    required: false 
  })
  @IsOptional()
  @IsString()
  pushToken?: string;
}

export class DeviceUpdateDto {
  @ApiProperty({ 
    description: 'Updated device name', 
    example: 'iPhone 14 Pro',
    required: false 
  })
  @IsOptional()
  @IsString()
  deviceName?: string;

  @ApiProperty({ 
    description: 'Updated push notification token', 
    example: 'updated_push_token_here',
    required: false 
  })
  @IsOptional()
  @IsString()
  pushToken?: string;

  @ApiProperty({ 
    description: 'Device active status', 
    example: true,
    required: false 
  })
  @IsOptional()
  @IsBoolean()
  isActive?: boolean;
}

export class BulkUserActionDto {
  @ApiProperty({ 
    description: 'User IDs to perform action on', 
    example: ['user-id-1', 'user-id-2'] 
  })
  @IsArray()
  @IsString({ each: true })
  userIds: string[];

  @ApiProperty({ 
    description: 'Action to perform', 
    example: 'activate' 
  })
  @IsString()
  @Matches(/^(activate|deactivate|delete|verify|send_welcome_email)$/, {
    message: 'Action must be one of: activate, deactivate, delete, verify, send_welcome_email'
  })
  action: string;

  @ApiProperty({ 
    description: 'Additional parameters for the action', 
    example: { reason: 'Manual verification' },
    required: false 
  })
  @IsOptional()
  @IsObject()
  parameters?: Record<string, any>;
}