# Analytics Service

A comprehensive analytics and reporting service for the Safety Alert System, built with Spring Boot 3.2 and MongoDB.

## Overview

The Analytics Service provides advanced data analytics capabilities including:

- **Data Aggregation**: Collects and processes data from multiple services
- **Real-time Metrics**: Provides live dashboard metrics and KPIs
- **Trend Analysis**: Performs pattern recognition and predictive analytics
- **Report Generation**: Creates executive, operational, and analytical reports
- **Geographic Analytics**: Analyzes location-based data patterns
- **Performance Monitoring**: Tracks system and service performance

## Architecture

### Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: MongoDB with geospatial indexing
- **Service Discovery**: Eureka Client
- **API Documentation**: Swagger/OpenAPI 3
- **Security**: Spring Security with OAuth2
- **Build Tool**: Maven
- **Container**: Docker with multi-stage builds

### Microservice Integration

The Analytics Service integrates with:
- **Alert Service**: Alert data and statistics
- **User Service**: User activity and engagement metrics
- **Config Service**: Centralized configuration
- **Discovery Service**: Service registration and discovery
- **API Gateway**: Request routing and load balancing

## Features

### Data Models

#### AnalyticsData
- Aggregated analytics data from multiple sources
- Geospatial support with MongoDB 2dsphere indexing
- Flexible metrics storage with Map-based structure
- Time-based indexing for efficient queries

#### AlertStatistics
- Comprehensive alert statistics and KPIs
- Response time analysis and trends
- Geographic distribution analysis
- Performance metrics and SLAs

#### TrendAnalysis
- Advanced pattern recognition
- Anomaly detection algorithms
- Predictive analytics capabilities
- Confidence scoring for predictions

#### DashboardMetrics
- Real-time dashboard data
- Key Performance Indicators (KPIs)
- System health monitoring
- Alert trend analysis

### Core Services

#### AnalyticsService
- **Data Aggregation**: Processes data from external services
- **Statistics Processing**: Calculates comprehensive metrics
- **Trend Analysis**: Generates predictive insights
- **Dashboard Updates**: Maintains real-time metrics

#### DataAggregationService
- **External Data Sources**: Integrates with alert and user services
- **Real-time Data**: Provides live system metrics
- **Geographic Analysis**: Location-based analytics
- **Performance Monitoring**: System health metrics

#### TrendAnalysisService
- **Pattern Recognition**: Identifies trends and patterns
- **Anomaly Detection**: Detects unusual patterns
- **Statistical Analysis**: Comprehensive statistical measures
- **Predictive Modeling**: Future trend predictions

#### ReportGenerationService
- **Executive Reports**: High-level summaries for leadership
- **Operational Reports**: Detailed performance metrics
- **Trend Reports**: Pattern and prediction analysis
- **Dashboard Reports**: Real-time metrics summaries

## API Endpoints

### Data Aggregation
```
POST /api/analytics/aggregate
POST /api/analytics/process-alert-statistics
```

### Analytics Queries
```
GET /api/analytics/data
GET /api/analytics/statistics
GET /api/analytics/nearby
```

### Trend Analysis
```
POST /api/analytics/trend-analysis
GET /api/analytics/trends
GET /api/analytics/trends/critical
GET /api/analytics/trends/patterns
```

### Dashboard Metrics
```
POST /api/analytics/dashboard-metrics
GET /api/analytics/dashboard
GET /api/analytics/dashboard/realtime
GET /api/analytics/dashboard/kpis
GET /api/analytics/dashboard/health
```

### Report Generation
```
POST /api/analytics/reports/executive
POST /api/analytics/reports/operational
POST /api/analytics/reports/trend
POST /api/analytics/reports/dashboard
GET /api/analytics/reports/available
```

### System Health
```
GET /api/analytics/health
GET /api/analytics/status
GET /api/analytics/summary
GET /api/analytics/metrics/overview
```

## Configuration

### Environment Variables

```bash
# Database
MONGODB_URI=mongodb://localhost:27017/safety_alert_analytics

# Service Discovery
EUREKA_URL=http://discovery-service:8761/eureka

# Security
JWT_ISSUER_URI=http://localhost:8080

# Logging
LOG_LEVEL=INFO
LOG_FILE=logs/analytics-service.log

# Analytics
ANALYTICS_BATCH_SIZE=1000
ANALYTICS_TIMEOUT=30s
ANALYTICS_UPDATE_INTERVAL=30s
```

### Application Properties

Key configuration sections in `application.yml`:

- **Spring Data MongoDB**: Database connection and settings
- **Eureka Client**: Service discovery configuration
- **Feign Clients**: External service communication
- **Analytics Settings**: Processing and analysis parameters
- **Security Configuration**: API protection and rate limiting
- **Performance Tuning**: Concurrent request handling

## Deployment

### Docker Deployment

```bash
# Build the image
docker build -t analytics-service:1.0.0 .

# Run the container
docker run -d \
  --name analytics-service \
  -p 8082:8082 \
  -e MONGODB_URI=mongodb://mongo:27017/safety_alert_analytics \
  -e EUREKA_URL=http://discovery-service:8761/eureka \
  analytics-service:1.0.0
```

### Docker Compose

```yaml
version: '3.8'
services:
  analytics-service:
    build: .
    ports:
      - "8082:8082"
    environment:
      - MONGODB_URI=mongodb://mongo:27017/safety_alert_analytics
      - EUREKA_URL=http://discovery-service:8761/eureka
    depends_on:
      - mongo
      - discovery-service
    networks:
      - safety-alert-network
```

### Kubernetes Deployment

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: analytics-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: analytics-service
  template:
    metadata:
      labels:
        app: analytics-service
    spec:
      containers:
      - name: analytics-service
        image: analytics-service:1.0.0
        ports:
        - containerPort: 8082
        env:
        - name: MONGODB_URI
          valueFrom:
            secretKeyRef:
              name: mongodb-secret
              key: uri
        - name: EUREKA_URL
          value: "http://discovery-service:8761/eureka"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
```

## Database Schema

### Collections

#### analytics_data
```javascript
{
  "_id": ObjectId,
  "dataType": String,
  "date": ISODate,
  "location": {
    "coordinates": [longitude, latitude],
    "address": String,
    "city": String,
    "state": String,
    "country": String
  },
  "metrics": {},
  "counts": {},
  "tags": [String],
  "source": String,
  "createdAt": ISODate,
  "status": String
}
```

#### alert_statistics
```javascript
{
  "_id": ObjectId,
  "alertType": String,
  "alertStatus": String,
  "date": ISODate,
  "location": LocationData,
  "totalAlerts": Number,
  "resolvedAlerts": Number,
  "pendingAlerts": Number,
  "averageResponseTimeMinutes": Number,
  "resolutionRate": Number,
  "createdAt": ISODate
}
```

#### trend_analysis
```javascript
{
  "_id": ObjectId,
  "analysisType": String,
  "subject": String,
  "dateRange": {
    "start": ISODate,
    "end": ISODate
  },
  "trendPoints": [TrendPoint],
  "identifiedPatterns": [String],
  "anomalies": [String],
  "predictions": [String],
  "patternConfidence": Number,
  "impactLevel": String,
  "createdAt": ISODate
}
```

#### dashboard_metrics
```javascript
{
  "_id": ObjectId,
  "dashboardType": String,
  "metricCategory": String,
  "date": ISODate,
  "kpis": {},
  "totalAlerts": Number,
  "activeAlerts": Number,
  "systemStatus": String,
  "alertTrendChange": Number,
  "createdAt": ISODate
}
```

## Monitoring and Observability

### Health Checks

- **Liveness Probe**: `/actuator/health`
- **Readiness Probe**: `/actuator/health`
- **Startup Probe**: `/actuator/health`

### Metrics

Key metrics exposed:

- **Analytics Processing Time**: Time taken to process analytics
- **Trend Analysis Duration**: Time for trend analysis completion
- **Report Generation Time**: Time to generate reports
- **Database Query Performance**: Query execution times
- **External Service Response Time**: Feign client response times
- **Memory Usage**: Heap and non-heap memory consumption
- **CPU Usage**: Processor utilization

### Logging

Structured logging with:

- **Request/Response Logging**: API call tracking
- **Error Logging**: Exception and error details
- **Performance Logging**: Processing time metrics
- **Security Logging**: Authentication and authorization events

## Security

### Authentication & Authorization

- **OAuth2/JWT**: Token-based authentication
- **Role-based Access Control**: Different access levels
- **API Rate Limiting**: Request throttling
- **CORS Configuration**: Cross-origin resource sharing

### Data Protection

- **Input Validation**: Request parameter validation
- **SQL Injection Prevention**: MongoDB query sanitization
- **XSS Protection**: Cross-site scripting prevention
- **Sensitive Data Encryption**: PII data protection

## Performance Optimization

### Database Optimization

- **Geospatial Indexing**: Location-based queries
- **Time-based Indexing**: Date range queries
- **Compound Indexes**: Multi-field query optimization
- **Query Projection**: Field selection optimization

### Caching Strategy

- **In-Memory Caching**: Frequently accessed data
- **Cache Invalidation**: Data consistency
- **TTL Configuration**: Cache expiration policies
- **Cache Warming**: Preload critical data

### Asynchronous Processing

- **Async Data Processing**: Non-blocking operations
- **Thread Pool Management**: Resource utilization
- **Queue-based Processing**: Load distribution
- **Batch Processing**: Bulk operation optimization

## Testing

### Unit Tests

```bash
# Run unit tests
mvn test

# Run with coverage
mvn jacoco:report
```

### Integration Tests

```bash
# Run integration tests
mvn integration-test

# Run with test profile
mvn test -Dspring.profiles.active=test
```

### Performance Tests

- **Load Testing**: Concurrent request handling
- **Stress Testing**: System limits and breaking points
- **Endurance Testing**: Long-running stability
- **Volume Testing**: Large dataset processing

## Development

### Local Setup

1. **Prerequisites**:
   ```bash
   # Java 17
   java -version
   
   # Maven 3.9+
   mvn -version
   
   # MongoDB 5.0+
   mongod --version
   ```

2. **Clone and Build**:
   ```bash
   git clone <repository-url>
   cd analytics-service
   mvn clean package
   ```

3. **Run Locally**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access Application**:
   - **API Documentation**: http://localhost:8082/swagger-ui.html
   - **Health Check**: http://localhost:8082/actuator/health
   - **Metrics**: http://localhost:8082/actuator/metrics

### Development Guidelines

- **Code Style**: Follow Spring Boot conventions
- **Documentation**: Comprehensive Javadoc
- **Testing**: Minimum 80% code coverage
- **Error Handling**: Proper exception management
- **Logging**: Structured and contextual logging
- **Security**: Input validation and sanitization

## Troubleshooting

### Common Issues

#### Connection Issues
```bash
# Check MongoDB connectivity
mongo --host localhost:27017

# Check Eureka registration
curl http://localhost:8761/eureka/apps/analytics-service
```

#### Performance Issues
```bash
# Monitor memory usage
jstat -gc <pid>

# Check thread usage
jstack <pid>

# Database performance
db.currentOp()
```

#### Configuration Issues
```bash
# Validate configuration
curl http://localhost:8082/actuator/configprops

# Check environment variables
env | grep ANALYTICS
```

### Log Analysis

```bash
# Follow logs
tail -f logs/analytics-service.log

# Search for errors
grep ERROR logs/analytics-service.log

# Performance analysis
grep "processing time" logs/analytics-service.log
```

## Contributing

### Development Workflow

1. **Fork Repository**
2. **Create Feature Branch**: `git checkout -b feature/analytics-enhancement`
3. **Make Changes**: Follow coding standards
4. **Run Tests**: Ensure all tests pass
5. **Submit Pull Request**: Include detailed description

### Code Review Checklist

- [ ] Code follows project conventions
- [ ] All tests pass locally
- [ ] Documentation updated
- [ ] Security considerations addressed
- [ ] Performance impact assessed
- [ ] Error handling implemented

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Support

For support and questions:

- **Documentation**: Check this README and API docs
- **Issues**: Create GitHub issue for bugs
- **Feature Requests**: Submit enhancement proposals
- **Security**: Report security issues privately

---

**Version**: 1.0.0  
**Last Updated**: 2025-11-07  
**Author**: MiniMax Agent