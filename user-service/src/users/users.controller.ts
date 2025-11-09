import {
  Controller,
  Get,
  Post,
  Body,
  Patch,
  Param,
  Delete,
  Query,
  UseGuards,
  Request,
  ParseIntPipe,
  DefaultValuePipe,
} from '@nestjs/common';
import {
  ApiTags,
  ApiOperation,
  ApiResponse,
  ApiBearerAuth,
  ApiParam,
  ApiQuery,
} from '@nestjs/swagger';
import { JwtAuthGuard } from '../auth/guards/jwt-auth.guard';
import { RolesGuard } from '../auth/guards/roles.guard';
import { Roles } from '../common/decorators/roles.decorator';
import { UserRole, UserStatus } from '../entities/user.entity';
import { UsersService, PaginatedResult } from './users.service';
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
  BulkUserActionDto,
} from './dto/user.dto';
import { Request as ExpressRequest } from 'express';

@ApiTags('users')
@Controller('users')
@UseGuards(JwtAuthGuard, RolesGuard)
@ApiBearerAuth('JWT-auth')
export class UsersController {
  constructor(private readonly usersService: UsersService) {}

  @Post()
  @Roles(UserRole.ADMIN)
  @ApiOperation({ summary: 'Create a new user (Admin only)' })
  @ApiResponse({
    status: 201,
    description: 'User created successfully',
    type: CreateUserDto,
  })
  @ApiResponse({ status: 409, description: 'User already exists' })
  async create(
    @Body() createUserDto: CreateUserDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.create(
      createUserDto,
      request.user.userId,
      request,
    );
  }

  @Get()
  @Roles(UserRole.ADMIN, UserRole.DISPATCHER)
  @ApiOperation({ summary: 'Get all users with filtering and pagination' })
  @ApiQuery({ name: 'search', required: false, description: 'Search by username, email, or name' })
  @ApiQuery({ name: 'role', required: false, enum: UserRole, description: 'Filter by user role' })
  @ApiQuery({ name: 'status', required: false, enum: UserStatus, description: 'Filter by user status' })
  @ApiQuery({ name: 'isVerified', required: false, type: Boolean, description: 'Filter by verification status' })
  @ApiQuery({ name: 'page', required: false, type: Number, description: 'Page number (1-based)' })
  @ApiQuery({ name: 'limit', required: false, type: Number, description: 'Items per page' })
  @ApiQuery({ name: 'sort', required: false, description: 'Sort field' })
  @ApiQuery({ name: 'order', required: false, enum: ['asc', 'desc'], description: 'Sort order' })
  @ApiResponse({
    status: 200,
    description: 'Users retrieved successfully',
    schema: {
      type: 'object',
      properties: {
        data: { type: 'array', items: { $ref: '#/components/schemas/User' } },
        total: { type: 'number' },
        page: { type: 'number' },
        limit: { type: 'number' },
        totalPages: { type: 'number' },
      },
    },
  })
  async findAll(@Query() query: UserQueryDto) {
    return this.usersService.findAll(query);
  }

  @Get('me')
  @ApiOperation({ summary: 'Get current user profile' })
  @ApiResponse({
    status: 200,
    description: 'Current user profile retrieved successfully',
  })
  async getProfile(@Request() request: ExpressRequest & { user: any }) {
    return this.usersService.findOne(request.user.userId);
  }

  @Get('stats')
  @Roles(UserRole.ADMIN, UserRole.DISPATCHER)
  @ApiOperation({ summary: 'Get user statistics' })
  @ApiResponse({
    status: 200,
    description: 'User statistics retrieved successfully',
  })
  async getStats() {
    return this.usersService.getUserStats();
  }

  @Get(':id')
  @ApiOperation({ summary: 'Get user by ID' })
  @ApiParam({ name: 'id', description: 'User ID' })
  @ApiResponse({
    status: 200,
    description: 'User found successfully',
  })
  @ApiResponse({ status: 404, description: 'User not found' })
  async findOne(@Param('id') id: string) {
    return this.usersService.findOne(id);
  }

  @Patch('me')
  @ApiOperation({ summary: 'Update current user profile' })
  @ApiResponse({
    status: 200,
    description: 'Profile updated successfully',
  })
  async updateProfile(
    @Body() updateUserDto: UpdateUserDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.update(
      request.user.userId,
      updateUserDto,
      request.user.userId,
      request,
    );
  }

  @Patch(':id')
  @Roles(UserRole.ADMIN)
  @ApiOperation({ summary: 'Update user by ID (Admin only)' })
  @ApiParam({ name: 'id', description: 'User ID' })
  @ApiResponse({
    status: 200,
    description: 'User updated successfully',
  })
  @ApiResponse({ status: 404, description: 'User not found' })
  async update(
    @Param('id') id: string,
    @Body() updateUserDto: UpdateUserDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.update(
      id,
      updateUserDto,
      request.user.userId,
      request,
    );
  }

  @Patch(':id/role')
  @Roles(UserRole.ADMIN)
  @ApiOperation({ summary: 'Update user role (Admin only)' })
  @ApiParam({ name: 'id', description: 'User ID' })
  @ApiResponse({
    status: 200,
    description: 'User role updated successfully',
  })
  @ApiResponse({ status: 404, description: 'User not found' })
  async updateRole(
    @Param('id') id: string,
    @Body() updateRoleDto: UpdateUserRoleDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateRole(
      id,
      updateRoleDto,
      request.user.userId,
      request,
    );
  }

  @Patch(':id/status')
  @Roles(UserRole.ADMIN, UserRole.DISPATCHER)
  @ApiOperation({ summary: 'Update user status (Admin/Dispatcher only)' })
  @ApiParam({ name: 'id', description: 'User ID' })
  @ApiResponse({
    status: 200,
    description: 'User status updated successfully',
  })
  @ApiResponse({ status: 404, description: 'User not found' })
  async updateStatus(
    @Param('id') id: string,
    @Body() updateStatusDto: UpdateUserStatusDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateStatus(
      id,
      updateStatusDto,
      request.user.userId,
      request,
    );
  }

  @Delete(':id')
  @Roles(UserRole.ADMIN)
  @ApiOperation({ summary: 'Delete/Deactivate user (Admin only)' })
  @ApiParam({ name: 'id', description: 'User ID' })
  @ApiResponse({
    status: 200,
    description: 'User deactivated successfully',
  })
  @ApiResponse({ status: 404, description: 'User not found' })
  async remove(
    @Param('id') id: string,
    @Request() request: ExpressRequest & { user: any },
  ) {
    await this.usersService.remove(
      id,
      request.user.userId,
      request,
    );
    return { message: 'User deactivated successfully' };
  }

  @Post('me/emergency-contact')
  @ApiOperation({ summary: 'Update emergency contact for current user' })
  @ApiResponse({
    status: 200,
    description: 'Emergency contact updated successfully',
  })
  async updateEmergencyContact(
    @Body() emergencyContact: EmergencyContactDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateEmergencyContact(
      request.user.userId,
      emergencyContact,
      request,
    );
  }

  @Post('me/medical-info')
  @ApiOperation({ summary: 'Update medical information for current user' })
  @ApiResponse({
    status: 200,
    description: 'Medical information updated successfully',
  })
  async updateMedicalInfo(
    @Body() medicalInfo: MedicalInfoDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateMedicalInfo(
      request.user.userId,
      medicalInfo,
      request,
    );
  }

  @Patch('me/notifications')
  @ApiOperation({ summary: 'Update notification settings for current user' })
  @ApiResponse({
    status: 200,
    description: 'Notification settings updated successfully',
  })
  async updateNotificationSettings(
    @Body() notifications: NotificationSettingsDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateNotificationSettings(
      request.user.userId,
      notifications,
      request,
    );
  }

  @Patch('me/consents')
  @ApiOperation({ summary: 'Update user consents for current user' })
  @ApiResponse({
    status: 200,
    description: 'User consents updated successfully',
  })
  async updateConsents(
    @Body() consents: ConsentsDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateConsents(
      request.user.userId,
      consents,
      request,
    );
  }

  @Post('me/devices')
  @ApiOperation({ summary: 'Register device for current user' })
  @ApiResponse({
    status: 200,
    description: 'Device registered successfully',
  })
  async registerDevice(
    @Body() deviceDto: DeviceRegistrationDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.registerDevice(
      request.user.userId,
      deviceDto,
      request,
    );
  }

  @Patch('me/devices/:deviceId')
  @ApiOperation({ summary: 'Update device for current user' })
  @ApiParam({ name: 'deviceId', description: 'Device ID' })
  @ApiResponse({
    status: 200,
    description: 'Device updated successfully',
  })
  @ApiResponse({ status: 404, description: 'Device not found' })
  async updateDevice(
    @Param('deviceId') deviceId: string,
    @Body() deviceUpdate: DeviceUpdateDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.updateDevice(
      request.user.userId,
      deviceId,
      deviceUpdate,
      request,
    );
  }

  @Delete('me/devices/:deviceId')
  @ApiOperation({ summary: 'Remove device for current user' })
  @ApiParam({ name: 'deviceId', description: 'Device ID' })
  @ApiResponse({
    status: 200,
    description: 'Device removed successfully',
  })
  @ApiResponse({ status: 404, description: 'Device not found' })
  async removeDevice(
    @Param('deviceId') deviceId: string,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.removeDevice(
      request.user.userId,
      deviceId,
      request,
    );
  }

  @Post('bulk-action')
  @Roles(UserRole.ADMIN)
  @ApiOperation({ summary: 'Perform bulk action on multiple users (Admin only)' })
  @ApiResponse({
    status: 200,
    description: 'Bulk action completed',
    schema: {
      type: 'object',
      properties: {
        successful: { type: 'array', items: { type: 'string' } },
        failed: {
          type: 'array',
          items: {
            type: 'object',
            properties: {
              userId: { type: 'string' },
              error: { type: 'string' },
            },
          },
        },
        total: { type: 'number' },
      },
    },
  })
  async bulkAction(
    @Body() bulkActionDto: BulkUserActionDto,
    @Request() request: ExpressRequest & { user: any },
  ) {
    return this.usersService.bulkAction(
      bulkActionDto.userIds,
      bulkActionDto.action,
      bulkActionDto.parameters,
      request,
    );
  }
}