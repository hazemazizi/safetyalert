import { registerAs } from '@nestjs/config';

export const EurekaConfig = registerAs('eureka', () => ({
  client: {
    serviceUrls: {
      default: [process.env.EUREKA_URL || 'http://localhost:8761/eureka'],
    },
    servicePath: '/eureka/apps',
    maxRetries: 3,
    requestRetryDelay: 1000,
    filterUpInstances: true,
    preferSameZone: true,
    region: process.env.AWS_REGION || 'us-east-1',
    availabilityZones: {
      'us-east-1': ['us-east-1a', 'us-east-1b', 'us-east-1c'],
    },
    ssl: {
      enabled: process.env.EUREKA_SSL_ENABLED === 'true',
      keyPath: process.env.EUREKA_SSL_KEY_PATH,
      certPath: process.env.EUREKA_SSL_CERT_PATH,
      caPath: process.env.EUREKA_SSL_CA_PATH,
    },
  },
  instance: {
    appName: process.env.SERVICE_NAME || 'user-service',
    instanceId: process.env.SERVICE_INSTANCE_ID || 'user-service-instance',
    port: {
      '$': parseInt(process.env.PORT, 10) || 8080,
      '@enabled': true,
    },
    vipAddress: process.env.SERVICE_NAME || 'user-service',
    dataCenterInfo: {
      '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',
      name: 'MyOwn',
    },
    lease: {
      renewalIntervalInSecs: 30,
      durationInSecs: 90,
    },
    metadata: {
      version: process.env.SERVICE_VERSION || '1.0.0',
      environment: process.env.NODE_ENV || 'development',
      zone: process.env.AWS_AVAILABILITY_ZONE || 'us-east-1a',
    },
  },
}));