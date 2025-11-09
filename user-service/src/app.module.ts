import { Module } from '@nestjs/common';
import { ConfigModule, ConfigService } from '@nestjs/config';
import { MongooseModule } from '@nestjs/mongoose';
import { TypeOrmModule } from '@nestjs/typeorm';
import { ThrottlerModule } from '@nestjs/throttler';
import { ScheduleModule } from '@nestjs/schedule';
import { JwtModule } from '@nestjs/jwt';
import { PassportModule } from '@nestjs/passport';
import { HttpModule } from '@nestjs/axios';

// Configuration
import { DatabaseConfig } from './config/database.config';
import { AuthConfig } from './config/auth.config';
import { EurekaConfig } from './config/eureka.config';

// Modules
import { AuthModule } from './auth/auth.module';
import { UsersModule } from './users/users.module';

// Controllers
import { AppController } from './app.controller';

// Services
import { AppService } from './app.service';
import { HealthController } from './health/health.controller';

@Module({
  imports: [
    // Configuration
    ConfigModule.forRoot({
      isGlobal: true,
      envFilePath: ['.env.local', '.env'],
      load: [DatabaseConfig, AuthConfig, EurekaConfig],
    }),

    // Database - MongoDB for user data
    MongooseModule.forRootAsync({
      imports: [ConfigModule],
      useFactory: async (configService: ConfigService) => ({
        uri: configService.get<string>('database.mongo.uri'),
        dbName: configService.get<string>('database.mongo.dbName', 'safety_alert_users'),
        retryAttempts: 3,
        retryDelay: 1000,
        connectionFactory: (connection) => {
          connection.plugin(require('mongoose-autopopulate'));
          return connection;
        },
      }),
      inject: [ConfigService],
    }),

    // Database - PostgreSQL for audit logs
    TypeOrmModule.forRootAsync({
      imports: [ConfigModule],
      useFactory: async (configService: ConfigService) => ({
        type: 'postgres',
        host: configService.get<string>('database.postgres.host'),
        port: configService.get<number>('database.postgres.port'),
        username: configService.get<string>('database.postgres.username'),
        password: configService.get<string>('database.postgres.password'),
        database: configService.get<string>('database.postgres.database'),
        entities: [__dirname + '/**/*.entity{.ts,.js}'],
        synchronize: configService.get<string>('NODE_ENV') !== 'production',
        logging: configService.get<string>('NODE_ENV') === 'development',
        ssl: configService.get<string>('NODE_ENV') === 'production' ? { rejectUnauthorized: false } : false,
      }),
      inject: [ConfigService],
    }),

    // Rate limiting
    ThrottlerModule.forRootAsync({
      imports: [ConfigModule],
      useFactory: (configService: ConfigService) => [
        {
          ttl: configService.get<number>('throttling.ttl', 60000), // 1 minute
          limit: configService.get<number>('throttling.limit', 100), // 100 requests per minute
        },
      ],
      inject: [ConfigService],
    }),

    // Task scheduling
    ScheduleModule.forRoot(),

    // JWT
    JwtModule.registerAsync({
      imports: [ConfigModule],
      useFactory: (configService: ConfigService) => ({
        secret: configService.get<string>('auth.jwt.secret'),
        signOptions: {
          expiresIn: configService.get<string>('auth.jwt.expiresIn', '24h'),
        },
      }),
      inject: [ConfigService],
    }),

    // Passport
    PassportModule.register({ defaultStrategy: 'jwt' }),

    // HTTP client
    HttpModule.register({
      timeout: 5000,
      maxRedirects: 5,
    }),

    // Application modules
    AuthModule,
    UsersModule,
  ],
  controllers: [AppController, HealthController],
  providers: [AppService],
})
export class AppModule {
  constructor(private configService: ConfigService) {
    this.logServiceRegistration();
  }

  private logServiceRegistration() {
    const serviceName = this.configService.get<string>('SERVICE_NAME', 'user-service');
    const servicePort = this.configService.get<number>('PORT', 8080);
    const serviceVersion = this.configService.get<string>('SERVICE_VERSION', '1.0.0');
    
    console.log(`📋 Service Registration: ${serviceName} v${serviceVersion} on port ${servicePort}`);
  }
}