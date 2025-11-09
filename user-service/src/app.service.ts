import { Injectable } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';

@Injectable()
export class AppService {
  constructor(private configService: ConfigService) {}

  getApplicationInfo() {
    return {
      name: 'User Service',
      description: 'User Management and Authentication Service for Safety Alert System',
      version: this.configService.get<string>('SERVICE_VERSION', '1.0.0'),
      environment: this.configService.get<string>('NODE_ENV', 'development'),
      documentation: `/api/docs`,
      healthCheck: `/health`,
      uptime: process.uptime(),
      memory: process.memoryUsage(),
      timestamp: new Date().toISOString(),
      features: [
        'User Registration and Authentication',
        'JWT Token-based Authentication',
        'Role-based Access Control',
        'Profile Management',
        'Emergency Contact Management',
        'Medical Information Storage',
        'Device Management',
        'Audit Logging',
        'Security Monitoring',
        'Email and Phone Verification',
        'Two-Factor Authentication Support',
        'Account Lockout Protection',
        'Password Reset Functionality',
        'Bulk User Operations',
        'Comprehensive Analytics',
      ],
      databases: {
        mongodb: {
          purpose: 'User data storage',
          collections: ['users'],
        },
        postgresql: {
          purpose: 'Audit logs and system data',
          tables: ['audit_logs'],
        },
      },
      api: {
        baseUrl: '/api',
        version: 'v1',
        endpoints: {
          auth: '/api/auth',
          users: '/api/users',
          health: '/health',
          docs: '/api/docs',
        },
      },
    };
  }

  getVersion() {
    return {
      version: this.configService.get<string>('SERVICE_VERSION', '1.0.0'),
      build: process.env.BUILD_NUMBER || 'unknown',
      commit: process.env.GIT_COMMIT || 'unknown',
      timestamp: new Date().toISOString(),
    };
  }
}