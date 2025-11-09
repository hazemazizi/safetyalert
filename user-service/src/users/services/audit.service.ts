import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { AuditLog, AuditEventType, AuditSeverity } from '../entities/audit-log.entity';

export interface AuditEvent {
  userId?: string;
  eventType: AuditEventType;
  severity: AuditSeverity;
  description: string;
  metadata?: any;
  oldValues?: any;
  newValues?: any;
  ipAddress?: string;
  userAgent?: string;
  sessionId?: string;
  deviceId?: string;
  deviceType?: string;
  browser?: string;
  operatingSystem?: string;
  location?: string;
  requestId?: string;
  serviceName?: string;
  correlationId?: string;
  isSystemGenerated?: boolean;
  isSecurityEvent?: boolean;
  requiresReview?: boolean;
}

@Injectable()
export class AuditService {
  constructor(
    @InjectRepository(AuditLog) private auditRepository: Repository<AuditLog>,
  ) {}

  async logEvent(eventData: AuditEvent): Promise<AuditLog> {
    const auditLog = this.auditRepository.create({
      ...eventData,
      createdAt: new Date(),
    });
    
    return this.auditRepository.save(auditLog);
  }

  async logSecurityEvent(eventData: AuditEvent): Promise<AuditLog> {
    return this.logEvent({
      ...eventData,
      severity: AuditSeverity.HIGH,
      isSecurityEvent: true,
      requiresReview: true,
    });
  }

  async getUserAuditTrail(
    userId: string, 
    startDate?: Date, 
    endDate?: Date, 
    eventType?: AuditEventType,
    limit: number = 100
  ): Promise<AuditLog[]> {
    const query = this.auditRepository
      .createQueryBuilder('audit')
      .where('audit.userId = :userId', { userId });

    if (startDate) {
      query.andWhere('audit.createdAt >= :startDate', { startDate });
    }

    if (endDate) {
      query.andWhere('audit.createdAt <= :endDate', { endDate });
    }

    if (eventType) {
      query.andWhere('audit.eventType = :eventType', { eventType });
    }

    return query
      .orderBy('audit.createdAt', 'DESC')
      .limit(limit)
      .getMany();
  }

  async getEventsByType(
    eventType: AuditEventType,
    startDate?: Date,
    endDate?: Date,
    limit: number = 1000
  ): Promise<AuditLog[]> {
    const query = this.auditRepository
      .createQueryBuilder('audit')
      .where('audit.eventType = :eventType', { eventType });

    if (startDate) {
      query.andWhere('audit.createdAt >= :startDate', { startDate });
    }

    if (endDate) {
      query.andWhere('audit.createdAt <= :endDate', { endDate });
    }

    return query
      .orderBy('audit.createdAt', 'DESC')
      .limit(limit)
      .getMany();
  }

  async getSecurityEvents(
    startDate?: Date,
    endDate?: Date,
    limit: number = 1000
  ): Promise<AuditLog[]> {
    const query = this.auditRepository
      .createQueryBuilder('audit')
      .where('audit.isSecurityEvent = true');

    if (startDate) {
      query.andWhere('audit.createdAt >= :startDate', { startDate });
    }

    if (endDate) {
      query.andWhere('audit.createdAt <= :endDate', { endDate });
    }

    return query
      .orderBy('audit.createdAt', 'DESC')
      .limit(limit)
      .getMany();
  }

  async getEventsRequiringReview(limit: number = 100): Promise<AuditLog[]> {
    return this.auditRepository
      .createQueryBuilder('audit')
      .where('audit.requiresReview = true')
      .andWhere('audit.reviewedAt IS NULL')
      .orderBy('audit.createdAt', 'DESC')
      .limit(limit)
      .getMany();
  }

  async markEventAsReviewed(
    eventId: string,
    reviewedBy: string,
    notes?: string
  ): Promise<AuditLog> {
    const event = await this.auditRepository.findOne({ where: { id: eventId } });
    if (!event) {
      throw new Error('Audit event not found');
    }

    event.reviewedBy = reviewedBy;
    event.reviewedAt = new Date();
    if (notes) {
      event.reviewNotes = notes;
    }

    return this.auditRepository.save(event);
  }

  async getAuditStatistics(
    startDate: Date,
    endDate: Date
  ): Promise<{
    totalEvents: number;
    eventsByType: Record<AuditEventType, number>;
    eventsBySeverity: Record<AuditSeverity, number>;
    eventsByDay: Record<string, number>;
    topUsers: Array<{ userId: string; count: number }>;
    topIPAddresses: Array<{ ipAddress: string; count: number }>;
  }> {
    // Total events
    const totalEvents = await this.auditRepository.count({
      where: {
        createdAt: { $gte: startDate, $lte: endDate },
      },
    });

    // Events by type
    const eventsByTypeQuery = await this.auditRepository
      .createQueryBuilder('audit')
      .select('audit.eventType', 'eventType')
      .addSelect('COUNT(*)', 'count')
      .where('audit.createdAt >= :startDate AND audit.createdAt <= :endDate', { startDate, endDate })
      .groupBy('audit.eventType')
      .getRawMany();

    const eventsByType = eventsByTypeQuery.reduce((acc, row) => {
      acc[row.eventType] = parseInt(row.count);
      return acc;
    }, {} as Record<AuditEventType, number>);

    // Events by severity
    const eventsBySeverityQuery = await this.auditRepository
      .createQueryBuilder('audit')
      .select('audit.severity', 'severity')
      .addSelect('COUNT(*)', 'count')
      .where('audit.createdAt >= :startDate AND audit.createdAt <= :endDate', { startDate, endDate })
      .groupBy('audit.severity')
      .getRawMany();

    const eventsBySeverity = eventsBySeverityQuery.reduce((acc, row) => {
      acc[row.severity] = parseInt(row.count);
      return acc;
    }, {} as Record<AuditSeverity, number>);

    // Events by day
    const eventsByDayQuery = await this.auditRepository
      .createQueryBuilder('audit')
      .select("DATE(audit.createdAt)", 'date')
      .addSelect('COUNT(*)', 'count')
      .where('audit.createdAt >= :startDate AND audit.createdAt <= :endDate', { startDate, endDate })
      .groupBy('DATE(audit.createdAt)')
      .orderBy('date', 'ASC')
      .getRawMany();

    const eventsByDay = eventsByDayQuery.reduce((acc, row) => {
      acc[row.date] = parseInt(row.count);
      return acc;
    }, {} as Record<string, number>);

    // Top users
    const topUsersQuery = await this.auditRepository
      .createQueryBuilder('audit')
      .select('audit.userId', 'userId')
      .addSelect('COUNT(*)', 'count')
      .where('audit.userId IS NOT NULL AND audit.createdAt >= :startDate AND audit.createdAt <= :endDate', { startDate, endDate })
      .groupBy('audit.userId')
      .orderBy('count', 'DESC')
      .limit(10)
      .getRawMany();

    const topUsers = topUsersQuery.map(row => ({
      userId: row.userId,
      count: parseInt(row.count),
    }));

    // Top IP addresses
    const topIPAddressesQuery = await this.auditRepository
      .createQueryBuilder('audit')
      .select('audit.ipAddress', 'ipAddress')
      .addSelect('COUNT(*)', 'count')
      .where('audit.ipAddress IS NOT NULL AND audit.createdAt >= :startDate AND audit.createdAt <= :endDate', { startDate, endDate })
      .groupBy('audit.ipAddress')
      .orderBy('count', 'DESC')
      .limit(10)
      .getRawMany();

    const topIPAddresses = topIPAddressesQuery.map(row => ({
      ipAddress: row.ipAddress,
      count: parseInt(row.count),
    }));

    return {
      totalEvents,
      eventsByType,
      eventsBySeverity,
      eventsByDay,
      topUsers,
      topIPAddresses,
    };
  }

  async cleanupOldEvents(retentionDays: number = 365): Promise<number> {
    const cutoffDate = new Date();
    cutoffDate.setDate(cutoffDate.getDate() - retentionDays);

    const result = await this.auditRepository
      .createQueryBuilder()
      .delete()
      .where('createdAt < :cutoffDate', { cutoffDate })
      .execute();

    return result.affected || 0;
  }
}