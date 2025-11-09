import { Controller, Get } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiResponse } from '@nestjs/swagger';
import { Public } from '../auth/common/decorators/public.decorator';
import { UsersService } from '../users/users.service';

@ApiTags('health')
@Controller('health')
export class HealthController {
  constructor(private readonly usersService: UsersService) {}

  @Get()
  @Public()
  @ApiOperation({ summary: 'Health check endpoint' })
  @ApiResponse({
    status: 200,
    description: 'Service is healthy',
    schema: {
      type: 'object',
      properties: {
        status: { type: 'string', example: 'ok' },
        service: { type: 'string', example: 'user-service' },
        timestamp: { type: 'string', format: 'date-time' },
        version: { type: 'string', example: '1.0.0' },
        databases: {
          type: 'object',
          properties: {
            mongodb: { type: 'string', example: 'connected' },
            postgres: { type: 'string', example: 'connected' },
          },
        },
        uptime: { type: 'number', description: 'Uptime in seconds' },
        memory: {
          type: 'object',
          properties: {
            used: { type: 'string' },
            total: { type: 'string' },
            percentage: { type: 'number' },
          },
        },
      },
    },
  })
  async check() {
    const uptime = process.uptime();
    const memoryUsage = process.memoryUsage();
    
    return {
      status: 'ok',
      service: 'user-service',
      timestamp: new Date().toISOString(),
      version: '1.0.0',
      uptime: Math.floor(uptime),
      memory: {
        used: `${Math.round(memoryUsage.heapUsed / 1024 / 1024)} MB`,
        total: `${Math.round(memoryUsage.heapTotal / 1024 / 1024)} MB`,
        percentage: Math.round((memoryUsage.heapUsed / memoryUsage.heapTotal) * 100),
      },
    };
  }

  @Get('ready')
  @Public()
  @ApiOperation({ summary: 'Readiness check' })
  @ApiResponse({
    status: 200,
    description: 'Service is ready',
  })
  async readiness() {
    // In a real application, you would check database connections here
    return {
      status: 'ready',
      service: 'user-service',
      timestamp: new Date().toISOString(),
    };
  }

  @Get('live')
  @Public()
  @ApiOperation({ summary: 'Liveness check' })
  @ApiResponse({
    status: 200,
    description: 'Service is alive',
  })
  async liveness() {
    return {
      status: 'alive',
      service: 'user-service',
      timestamp: new Date().toISOString(),
    };
  }
}