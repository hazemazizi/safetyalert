import { Injectable, NotFoundException, ConflictException, BadRequestException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/mongoose';
import { Repository } from 'mongoose';
import { InjectDataSource } from '@nestjs/typeorm';
import { DataSource } from 'typeorm';
import { User, UserRole, UserStatus } from '../entities/user.entity';
import { AuditLog, AuditEventType, AuditSeverity } from '../entities/audit-log.entity';
import {
  CreateUserDto,
  UpdateUserDto,
  UpdateUserRoleDto,
  UpdateUserStatusDto,
  UserQueryDto,
  EmergencyContactDto,
  MedicalInfoDto,
  NotificationSettingsDto,
  ConsentsDto,
  DeviceRegistrationDto,
  DeviceUpdateDto,
} from '../dto/user.dto';

export interface PaginatedResult<T> {
  data: T[];
  total: number;
  page: number;
  limit: number;
  totalPages: number;
}

@Injectable()
export class UsersService {
  constructor(
    @InjectRepository(User) private userRepository: Repository<User>,
    @InjectRepository(AuditLog) private auditRepository: Repository<AuditLog>,
    @InjectDataSource() private dataSource: DataSource,
  ) {}

  async create(createUserDto: CreateUserDto, createdBy?: string, request?: any): Promise<User> {
    // Check for existing user
    const existingUser = await this.userRepository.findOne({
      $or: [
        { email: createUserDto.email.toLowerCase() },
        { username: createUserDto.username.toLowerCase() }
      ]
    }).exec();

    if (existingUser) {
      const field = existingUser.email === createUserDto.email.toLowerCase() ? 'email' : 'username';
      throw new ConflictException(`A user with this ${field} already exists`);
    }

    // Create user
    const user = new this.userRepository({
      ...createUserDto,
      email: createUserDto.email.toLowerCase(),
      username: createUserDto.username.toLowerCase(),
      role: createUserDto.role || UserRole.USER,
      status: UserStatus.PENDING_VERIFICATION,
      isVerified: false,
      language: createUserDto.language || 'en',
      timezone: createUserDto.timezone || 'UTC',
      notifications: {
        email: true,
        sms: false,
        push: true,
        marketing: false,
      },
      privacy: {
        shareLocation: true,
        shareWithEmergencyContacts: true,
        allowAnalytics: true,
        dataRetentionDays: 365,
      },
      consents: {
        termsAccepted: false,
        privacyAccepted: false,
        marketingAccepted: false,
      },
      activity: {
        lastActiveAt: new Date(),
        sessionsCount: 0,
        totalLoginTime: 0,
        featureUsage: {},
      },
    });

    await user.save();

    // Log user creation
    await this.logEvent({
      userId: user._id.toString(),
      eventType: AuditEventType.USER_CREATED,
      severity: AuditSeverity.MEDIUM,
      description: 'User created by admin',
      metadata: { createdBy, ...createUserDto },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async findAll(query: UserQueryDto): Promise<PaginatedResult<User>> {
    const { 
      search, 
      role, 
      status, 
      isVerified, 
      page = 1, 
      limit = 20, 
      sort = 'createdAt', 
      order = 'desc' 
    } = query;

    const filter: any = {};
    
    if (search) {
      filter.$or = [
        { username: { $regex: search, $options: 'i' } },
        { email: { $regex: search, $options: 'i' } },
        { firstName: { $regex: search, $options: 'i' } },
        { lastName: { $regex: search, $options: 'i' } },
      ];
    }

    if (role) filter.role = role;
    if (status) filter.status = status;
    if (typeof isVerified === 'boolean') filter.isVerified = isVerified;

    const skip = (page - 1) * limit;
    const sortOption = { [sort]: order === 'asc' ? 1 : -1 };

    const [users, total] = await Promise.all([
      this.userRepository
        .find(filter)
        .sort(sortOption)
        .skip(skip)
        .limit(limit)
        .exec(),
      this.userRepository.countDocuments(filter).exec(),
    ]);

    return {
      data: users,
      total,
      page,
      limit,
      totalPages: Math.ceil(total / limit),
    };
  }

  async findOne(id: string): Promise<User> {
    const user = await this.userRepository.findById(id).exec();
    if (!user) {
      throw new NotFoundException('User not found');
    }
    return user;
  }

  async findByEmail(email: string): Promise<User | null> {
    return this.userRepository.findOne({ email: email.toLowerCase() }).exec();
  }

  async findByUsername(username: string): Promise<User | null> {
    return this.userRepository.findOne({ username: username.toLowerCase() }).exec();
  }

  async update(id: string, updateUserDto: UpdateUserDto, updatedBy?: string, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldValues = { ...user.toObject() };

    // Update fields
    Object.assign(user, updateUserDto);

    // Update profile completion
    user.updateProfileCompletion();

    await user.save();

    // Log update
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.USER_UPDATED,
      severity: AuditSeverity.LOW,
      description: 'User profile updated',
      oldValues,
      newValues: updateUserDto,
      metadata: { updatedBy },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async updateRole(id: string, updateRoleDto: UpdateUserRoleDto, updatedBy?: string, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldRole = user.role;

    user.role = updateRoleDto.role;
    await user.save();

    // Log role change
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.USER_ROLE_CHANGED,
      severity: AuditSeverity.HIGH,
      description: `User role changed from ${oldRole} to ${updateRoleDto.role}`,
      oldValues: { role: oldRole },
      newValues: { role: updateRoleDto.role },
      metadata: { updatedBy },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async updateStatus(id: string, updateStatusDto: UpdateUserStatusDto, updatedBy?: string, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldStatus = user.status;

    user.status = updateStatusDto.status;
    await user.save();

    // Log status change
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.USER_STATUS_CHANGED,
      severity: AuditSeverity.MEDIUM,
      description: `User status changed from ${oldStatus} to ${updateStatusDto.status}`,
      oldValues: { status: oldStatus },
      newValues: { status: updateStatusDto.status },
      metadata: { updatedBy, reason: updateStatusDto.reason },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async remove(id: string, deletedBy?: string, request?: any): Promise<void> {
    const user = await this.findOne(id);

    // Soft delete - mark as deleted rather than actually removing
    user.status = UserStatus.INACTIVE;
    await user.save();

    // Log deletion
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.USER_DELETED,
      severity: AuditSeverity.HIGH,
      description: 'User account deactivated',
      metadata: { deletedBy },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });
  }

  async updateEmergencyContact(id: string, emergencyContact: EmergencyContactDto, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldContact = user.emergencyContact;

    user.emergencyContact = emergencyContact;
    await user.save();

    // Log emergency contact update
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.EMERGENCY_CONTACT_UPDATED,
      severity: AuditSeverity.LOW,
      description: 'Emergency contact information updated',
      oldValues: oldContact,
      newValues: emergencyContact,
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async updateMedicalInfo(id: string, medicalInfo: MedicalInfoDto, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldInfo = user.medicalInfo;

    user.medicalInfo = medicalInfo;
    await user.save();

    // Log medical info update
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.MEDICAL_INFO_UPDATED,
      severity: AuditSeverity.MEDIUM,
      description: 'Medical information updated',
      oldValues: oldInfo,
      newValues: medicalInfo,
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async updateNotificationSettings(id: string, notifications: NotificationSettingsDto, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldNotifications = user.notifications;

    user.notifications = { ...user.notifications, ...notifications };
    await user.save();

    // Log notification settings update
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.PRIVACY_SETTINGS_UPDATED,
      severity: AuditSeverity.LOW,
      description: 'Notification settings updated',
      oldValues: oldNotifications,
      newValues: user.notifications,
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async updateConsents(id: string, consents: ConsentsDto, request?: any): Promise<User> {
    const user = await this.findOne(id);
    const oldConsents = user.consents;

    const now = new Date();
    user.consents = {
      ...user.consents,
      termsAccepted: consents.termsAccepted,
      termsAcceptedAt: consents.termsAccepted ? now : user.consents.termsAcceptedAt,
      privacyAccepted: consents.privacyAccepted,
      privacyAcceptedAt: consents.privacyAccepted ? now : user.consents.privacyAcceptedAt,
      marketingAccepted: consents.marketingAccepted || false,
      marketingAcceptedAt: consents.marketingAccepted ? now : user.consents.marketingAcceptedAt,
    };

    await user.save();

    // Log consent update
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.CONSENT_GIVEN,
      severity: AuditSeverity.LOW,
      description: 'User consents updated',
      oldValues: oldConsents,
      newValues: user.consents,
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async registerDevice(id: string, deviceDto: DeviceRegistrationDto, request?: any): Promise<User> {
    const user = await this.findOne(id);

    // Check if device already exists
    const existingDeviceIndex = user.devices.findIndex(device => device.deviceId === deviceDto.deviceId);
    
    if (existingDeviceIndex >= 0) {
      // Update existing device
      user.devices[existingDeviceIndex] = {
        ...user.devices[existingDeviceIndex],
        deviceType: deviceDto.deviceType,
        deviceName: deviceDto.deviceName,
        pushToken: deviceDto.pushToken,
        isActive: true,
        lastActiveAt: new Date(),
      };
    } else {
      // Add new device
      user.devices.push({
        deviceId: deviceDto.deviceId,
        deviceType: deviceDto.deviceType,
        deviceName: deviceDto.deviceName,
        pushToken: deviceDto.pushToken,
        isActive: true,
        lastActiveAt: new Date(),
      });
    }

    await user.save();

    // Log device registration
    await this.logEvent({
      userId: id,
      eventType: existingDeviceIndex >= 0 ? AuditEventType.DEVICE_DEREGISTERED : AuditEventType.DEVICE_REGISTERED,
      severity: AuditSeverity.LOW,
      description: `Device ${existingDeviceIndex >= 0 ? 'updated' : 'registered'}: ${deviceDto.deviceName}`,
      metadata: { deviceId: deviceDto.deviceId, deviceType: deviceDto.deviceType },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async updateDevice(id: string, deviceId: string, deviceUpdate: DeviceUpdateDto, request?: any): Promise<User> {
    const user = await this.findOne(id);

    const deviceIndex = user.devices.findIndex(device => device.deviceId === deviceId);
    if (deviceIndex < 0) {
      throw new NotFoundException('Device not found');
    }

    const oldDevice = { ...user.devices[deviceIndex] };
    user.devices[deviceIndex] = { ...user.devices[deviceIndex], ...deviceUpdate };
    
    if (deviceUpdate.isActive === false) {
      await this.logEvent({
        userId: id,
        eventType: AuditEventType.DEVICE_DEREGISTERED,
        severity: AuditSeverity.LOW,
        description: `Device deactivated: ${user.devices[deviceIndex].deviceName}`,
        metadata: { deviceId, oldDevice },
        ipAddress: request?.ip,
        userAgent: request?.headers?.['user-agent'],
      });
    }

    await user.save();
    return user.toObject();
  }

  async removeDevice(id: string, deviceId: string, request?: any): Promise<User> {
    const user = await this.findOne(id);

    const deviceIndex = user.devices.findIndex(device => device.deviceId === deviceId);
    if (deviceIndex < 0) {
      throw new NotFoundException('Device not found');
    }

    const device = user.devices[deviceIndex];
    user.devices.splice(deviceIndex, 1);
    await user.save();

    // Log device removal
    await this.logEvent({
      userId: id,
      eventType: AuditEventType.DEVICE_DEREGISTERED,
      severity: AuditSeverity.LOW,
      description: `Device removed: ${device.deviceName}`,
      metadata: { deviceId, device },
      ipAddress: request?.ip,
      userAgent: request?.headers?.['user-agent'],
    });

    return user.toObject();
  }

  async getUserStats(): Promise<any> {
    const stats = await this.userRepository.aggregate([
      {
        $group: {
          _id: null,
          totalUsers: { $sum: 1 },
          activeUsers: {
            $sum: { $cond: [{ $eq: ['$status', UserStatus.ACTIVE] }, 1, 0] }
          },
          verifiedUsers: {
            $sum: { $cond: [{ $eq: ['$isVerified', true] }, 1, 0] }
          },
          suspendedUsers: {
            $sum: { $cond: [{ $eq: ['$status', UserStatus.SUSPENDED] }, 1, 0] }
          },
          pendingVerification: {
            $sum: { $cond: [{ $eq: ['$status', UserStatus.PENDING_VERIFICATION] }, 1, 0] }
          },
          adminUsers: {
            $sum: { $cond: [{ $eq: ['$role', UserRole.ADMIN] }, 1, 0] }
          },
          avgProfileCompletion: { $avg: '$profileCompletion' },
        }
      }
    ]).exec();

    return stats[0] || {
      totalUsers: 0,
      activeUsers: 0,
      verifiedUsers: 0,
      suspendedUsers: 0,
      pendingVerification: 0,
      adminUsers: 0,
      avgProfileCompletion: 0,
    };
  }

  async bulkAction(userIds: string[], action: string, parameters?: any, request?: any): Promise<any> {
    const results = {
      successful: [] as string[],
      failed: [] as { userId: string; error: string }[],
      total: userIds.length,
    };

    for (const userId of userIds) {
      try {
        switch (action) {
          case 'activate':
            await this.updateStatus(userId, { status: UserStatus.ACTIVE }, 'bulk_action', request);
            break;
          case 'deactivate':
            await this.updateStatus(userId, { status: UserStatus.INACTIVE }, 'bulk_action', request);
            break;
          case 'verify':
            const user = await this.findOne(userId);
            user.isVerified = true;
            user.emailVerifiedAt = new Date();
            await user.save();
            break;
          case 'delete':
            await this.remove(userId, 'bulk_action', request);
            break;
          default:
            throw new BadRequestException(`Unknown action: ${action}`);
        }
        results.successful.push(userId);
      } catch (error) {
        results.failed.push({ userId, error: error.message });
      }
    }

    return results;
  }

  private async logEvent(eventData: {
    userId?: string;
    eventType: AuditEventType;
    severity: AuditSeverity;
    description: string;
    metadata?: any;
    oldValues?: any;
    newValues?: any;
    ipAddress?: string;
    userAgent?: string;
  }): Promise<AuditLog> {
    const auditLog = new this.auditRepository({
      ...eventData,
      createdAt: new Date(),
    });
    return auditLog.save();
  }
}