# Alert Service

A comprehensive Spring Boot 3 microservice for managing real-time safety alerts and emergency situations. This service handles the core functionality of detecting, processing, and managing safety incidents including fire, medical, security, and natural disaster alerts with real-time WebSocket notifications.

## 🚨 Features

### Core Functionality
- **Real-time Alert Management**: Create, update, acknowledge, and resolve safety alerts
- **Emergency/SOS Processing**: Handle emergency signals with escalation logic
- **Geospatial Search**: Find alerts near specific locations using MongoDB geospatial queries
- **WebSocket Notifications**: Real-time updates to clients and dashboards
- **Duplicate Detection**: Identify and handle potential duplicate alerts
- **Assignment Logic**: Auto-assign critical alerts to emergency responders

### Advanced Features
- **Escalation Management**: Automatic escalation of unresolved alerts
- **Geographic Proximity**: Find nearby alerts for users and responders
- **Priority-based Processing**: Critical, high, medium, low priority handling
- **Multi-channel Notifications**: Email, SMS, and push notifications
- **Analytics Integration**: Event tracking for analytics and reporting
- **Health Monitoring**: Comprehensive health checks and metrics

### Technical Features
- **MongoDB Integration**: Document-based storage with geospatial indexing
- **Service Discovery**: Eureka client integration
- **Config Server**: Centralized configuration management
- **Circuit Breaker**: Resilience with Hystrix/Hystrix-like patterns
- **Rate Limiting**: Request throttling and protection
- **Security**: CORS support and request validation
- **Monitoring**: Actuator endpoints and Prometheus metrics

## 🏗️ Architecture

### Service Overview
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web/Mobile    │    │   API Gateway   │    │  Alert Service  │
│     Clients     │◄──►│   (Port 8080)   │◄──►│   (Port 8085)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                             │
                        ┌─────────────────┐                 │
                        │   MongoDB       │◄────────────────┘
                        │   (Port 27017)  │
                        └─────────────────┘
                                                             │
                        ┌─────────────────┐                 │
                        │  WebSocket      │◄────────────────┘
                        │   (Real-time)   │
                        └─────────────────┘
```

### Data Models
- **Alert**: Represents safety incidents (fire, medical, security, etc.)
- **Emergency**: Specialized model for SOS and emergency signals
- **Location**: Geospatial coordinate and address information
- **MedicalInfo**: Medical details for emergency response
- **EmergencyContactInfo**: Contact information for emergencies
- **IncidentDetails**: Detailed incident tracking and follow-up

## 🚀 Quick Start

### Prerequisites
- Java 17+
- MongoDB 6.0+
- Maven 3.8+
- Docker (optional)

### Running with Docker

```bash
# Build the image
docker build -t alert-service:1.0.0 .

# Run with docker-compose
docker-compose up -d
```

### Running Locally

1. **Start Dependencies**:
   ```bash
   # Start MongoDB
   docker run -d -p 27017:27017 --name mongodb mongo:6.0
   
   # Start Eureka Discovery Service
   docker run -d -p 8761:8761 --name discovery-service discovery-service:1.0.0
   
   # Start Config Service  
   docker run -d -p 8888:8888 --name config-service config-service:1.0.0
   ```

2. **Build and Run**:
   ```bash
   # Build the service
   mvn clean package
   
   # Run the service
   java -jar target/alert-service-1.0.0.jar
   ```

3. **Verify Startup**:
   ```bash
   curl http://localhost:8085/actuator/health
   ```

## 📚 API Documentation

### Base URL
```
http://localhost:8085/api/alerts
```

### Authentication
Include the user ID in the `X-User-Id` header for user-specific operations:
```http
X-User-Id: user123
```

### Core Endpoints

#### Create Alert
```http
POST /api/alerts
Content-Type: application/json

{
  "type": "FIRE",
  "description": "Kitchen fire in apartment building",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "address": "123 Main St, New York, NY",
  "priority": "HIGH",
  "source": "MOBILE_APP"
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Alert created successfully",
  "data": {
    "id": "alert-uuid",
    "type": "FIRE",
    "status": "PENDING",
    "description": "Kitchen fire in apartment building",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "priority": "HIGH",
    "createdAt": "2025-01-15T10:30:00"
  }
}
```

#### Get Alert by ID
```http
GET /api/alerts/{alertId}
```

#### Update Alert
```http
PUT /api/alerts/{alertId}
Content-Type: application/json

{
  "status": "ACKNOWLEDGED",
  "priority": "CRITICAL"
}
```

#### Search Alerts
```http
GET /api/alerts/search?type=FIRE&status=PENDING&priority=HIGH&page=0&size=20
```

#### Get Alerts Near Location
```http
GET /api/alerts/near?latitude=40.7128&longitude=-74.0060&radiusKm=1.0
```

#### Acknowledge Alert
```http
POST /api/alerts/{alertId}/acknowledge
X-User-Id: user123
```

#### Resolve Alert
```http
POST /api/alerts/{alertId}/resolve
Content-Type: application/json

{
  "resolutionNotes": "Fire extinguished, residents safe"
}
```

### Emergency Endpoints

#### Create Emergency
```http
POST /api/emergencies
Content-Type: application/json

{
  "type": "SOS",
  "sosType": "BUTTON_PRESS",
  "description": "Medical emergency",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "priority": "URGENT",
  "severity": "CRITICAL"
}
```

### Analytics Endpoints

#### Get Statistics
```http
GET /api/alerts/statistics?since=2025-01-01T00:00:00
```

### WebSocket Endpoints

The service provides WebSocket connections for real-time updates:

#### Connect to WebSocket
```
ws://localhost:8085/ws
```

#### Subscribe to Topics
- `/topic/alerts` - All alert updates
- `/topic/emergencies` - Emergency updates  
- `/topic/responders` - Responder-specific updates
- `/queue/user/{userId}` - User-specific notifications
- `/queue/user/emergency/{userId}` - Emergency notifications

#### Message Format
```json
{
  "type": "ALERT_CREATED",
  "data": { /* alert object */ },
  "timestamp": 1642234567000,
  "userId": "user123"
}
```

## 🗄️ Database Schema

### Alert Collection
```javascript
{
  "_id": "ObjectId",
  "type": "FIRE|MEDICAL|SECURITY|NATURAL_DISASTER|ACCIDENT|THREAT",
  "status": "PENDING|ACKNOWLEDGED|IN_PROGRESS|RESOLVED|CANCELLED", 
  "description": "string",
  "userId": "string",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "address": "string",
  "priority": "LOW|MEDIUM|HIGH|CRITICAL",
  "confidenceScore": 0.85,
  "mediaUrls": ["url1", "url2"],
  "tags": ["kitchen", "apartment"],
  "assignedTo": "responder123",
  "acknowledgedBy": "user123",
  "acknowledgedAt": "2025-01-15T10:30:00",
  "resolvedBy": "responder123", 
  "resolvedAt": "2025-01-15T11:00:00",
  "resolutionNotes": "string",
  "isActive": true,
  "source": "MOBILE_APP|WEB|API|SENSOR|EMERGENCY_BUTTON",
  "affectedRadius": 100.0,
  "estimatedDuration": 30,
  "customFields": {},
  "createdAt": "2025-01-15T10:30:00",
  "updatedAt": "2025-01-15T10:30:00"
}
```

### Emergency Collection
```javascript
{
  "_id": "ObjectId",
  "type": "SOS|FIRE|MEDICAL|SECURITY|ACCIDENT",
  "status": "ACTIVE|DISPATCHED|RESPONDED|RESOLVED|CANCELLED",
  "userId": "string",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "address": "string", 
  "priority": "LOW|MEDIUM|HIGH|CRITICAL|URGENT",
  "severity": "MINOR|MODERATE|SEVERE|CRITICAL",
  "sosType": "BUTTON_PRESS|VOICE_COMMAND|AUTOMATIC|FALL_DETECTION",
  "escalationLevel": 0,
  "assignedResponder": "responder123",
  "medicalInfo": { /* medical details */ },
  "contactInfo": { /* emergency contacts */ },
  "incidentDetails": { /* incident specifics */ },
  "isMockEmergency": false,
  "createdAt": "2025-01-15T10:30:00",
  "updatedAt": "2025-01-15T10:30:00"
}
```

### Indexes
The service automatically creates the following MongoDB indexes:

#### Alerts Collection
- `userId_createdAt` - User-based queries
- `status_createdAt` - Status filtering
- `type_createdAt` - Type-based queries
- `priority_createdAt` - Priority filtering
- `location_2dsphere` - Geospatial queries
- `userId_status` - User and status combination
- `isActive_status` - Active status queries

#### Emergencies Collection  
- `userId_createdAt` - User-based queries
- `status_createdAt` - Status filtering
- `type_createdAt` - Type-based queries
- `priority_createdAt` - Priority filtering
- `location_2dsphere` - Geospatial queries
- `assignedResponder` - Responder assignment queries
- `escalationLevel_status` - Escalation management

## 🔧 Configuration

### Environment Variables
```bash
# MongoDB Configuration
MONGODB_HOST=localhost
MONGODB_PORT=27017
MONGODB_DATABASE=safety_alerts
MONGODB_USERNAME=alert_user
MONGODB_PASSWORD=secure_password

# Service Discovery
EUREKA_HOST=localhost
EUREKA_PORT=8761

# Config Server
CONFIG_SERVER_URL=http://localhost:8888

# RabbitMQ (Event Streaming)
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest

# Application Settings
APP_ENVIRONMENT=dev
ALERT_DEFAULT_RADIUS=1.0
ALERT_MAX_RADIUS=50.0
```

### Alert Service Specific Configuration
```yaml
app:
  alert:
    default-search-radius: 1.0
    max-search-radius: 50.0
    escalation:
      enabled: true
      levels: 3
      timeouts:
        level1: 300s
        level2: 600s
        level3: 1200s
    assignment:
      auto-assign-critical: true
      max-alerts-per-responder: 5
  websocket:
    enabled: true
  notification:
    enabled: true
    methods:
      email: true
      sms: true
      push: true
```

## 🧪 Testing

### Unit Tests
```bash
# Run all unit tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# Run specific test class
mvn test -Dtest=AlertServiceTest
```

### Integration Tests
```bash
# Run integration tests
mvn test -Dtest.profile=integration

# Test with Testcontainers
mvn test -Dtest.profile=testcontainers
```

### Manual Testing

#### Using curl
```bash
# Create test alert
curl -X POST http://localhost:8085/api/alerts \
  -H "Content-Type: application/json" \
  -H "X-User-Id: test-user-123" \
  -d '{
    "type": "FIRE",
    "description": "Test fire alert",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "priority": "HIGH"
  }'

# Get alert
curl http://localhost:8085/api/alerts/{alertId}

# Search alerts
curl "http://localhost:8085/api/alerts/search?type=FIRE&page=0&size=10"
```

#### Using WebSocket Client
```javascript
// Connect to WebSocket
const ws = new WebSocket('ws://localhost:8085/ws');

// Subscribe to alerts
ws.send(JSON.stringify({
  command: "subscribe",
  destination: "/topic/alerts"
}));

// Listen for messages
ws.onmessage = (event) => {
  const message = JSON.parse(event.data);
  console.log('Alert update:', message);
};
```

## 📊 Monitoring

### Health Endpoints
- `/actuator/health` - Basic health check
- `/actuator/health/ping` - Simple ping
- `/actuator/health/mongo` - MongoDB connectivity
- `/actuator/health/eureka` - Eureka connectivity

### Metrics
- `/actuator/metrics` - Application metrics
- `/actuator/prometheus` - Prometheus format metrics
- `/actuator/metrics/http.server.requests` - HTTP request metrics
- `/actuator/metrics/alert.created` - Alert creation metrics
- `/actuator/metrics/alert.resolved` - Alert resolution metrics

### Log Levels
- `INFO` - General operational information
- `DEBUG` - Detailed debugging information
- `WARN` - Warning messages
- `ERROR` - Error messages and exceptions

## 🛡️ Security

### Authentication & Authorization
- **User Identification**: `X-User-Id` header for user context
- **Service-to-Service**: Eureka service discovery authentication
- **API Gateway**: Integration with Spring Cloud Gateway

### CORS Configuration
```yaml
app:
  security:
    cors:
      enabled: true
      allowed-origins: "*"
      allowed-methods: "GET,POST,PUT,DELETE,OPTIONS"
      allowed-headers: "*"
      allow-credentials: true
```

### Data Protection
- **Input Validation**: Jakarta Bean Validation
- **SQL Injection**: No SQL used (MongoDB document store)
- **XSS Protection**: JSON serialization with proper escaping
- **Rate Limiting**: Configurable rate limits per endpoint

## 🔄 Integration

### Service Dependencies
- **Discovery Service** (Port 8761) - Service registry
- **Config Service** (Port 8888) - Configuration management
- **User Service** (Port 8082) - User profiles and preferences
- **Analytics Service** (Port 8083) - Event tracking and analytics
- **Notification Service** (Port 8084) - Email/SMS/Push notifications

### Feign Client Integration
```java
// User Service Integration
@FeignClient(name = "user-service")
public interface UserServiceClient {
    @GetMapping("/api/users/{userId}/profile")
    ApiResponse<UserProfileDTO> getUserProfile(@PathVariable String userId);
}

// Analytics Service Integration
@FeignClient(name = "analytics-service") 
public interface AnalyticsServiceClient {
    @PostMapping("/api/analytics/events")
    ApiResponse<Void> recordEvent(@RequestBody Map<String, Object> eventData);
}
```

### Event Publishing
```java
// Events published to RabbitMQ
- alert.created
- alert.updated
- alert.resolved
- emergency.created
- emergency.escalated
- responder.assigned
```

## 🐛 Troubleshooting

### Common Issues

#### MongoDB Connection Issues
```bash
# Check MongoDB status
docker ps | grep mongo

# Check connection
curl http://localhost:8085/actuator/health/mongo

# View logs
docker logs alert-service | grep "MongoDB"
```

#### WebSocket Connection Issues
```bash
# Check WebSocket endpoint
curl http://localhost:8085/actuator/health

# Verify CORS settings
curl -H "Origin: http://localhost:3000" \
     -H "Access-Control-Request-Method: GET" \
     -H "Access-Control-Request-Headers: X-Requested-With" \
     -X OPTIONS \
     http://localhost:8085/ws
```

#### Performance Issues
- **High Memory Usage**: Adjust JVM heap settings
- **Slow Queries**: Check MongoDB indexes
- **Connection Pooling**: Tune connection pool settings

### Log Analysis
```bash
# View application logs
docker logs alert-service -f

# Check for errors
docker logs alert-service | grep ERROR

# Monitor performance
docker logs alert-service | grep "took"
```

### Health Checks
```bash
# Comprehensive health check
curl http://localhost:8085/actuator/health

# Check specific components
curl http://localhost:8085/actuator/health/mongo
curl http://localhost:8085/actuator/health/eureka
```

## 📈 Performance

### Optimization Tips
- **Database Indexing**: MongoDB indexes for all query patterns
- **Connection Pooling**: Configured connection pools for MongoDB
- **Caching**: Caffeine cache for frequently accessed data
- **Async Processing**: Non-blocking I/O for external service calls
- **Circuit Breaker**: Prevent cascade failures

### Scaling Considerations
- **Horizontal Scaling**: Stateless service design
- **Database Sharding**: MongoDB sharding for large datasets
- **Read Replicas**: MongoDB read replica for query performance
- **Caching Layer**: Redis for session and cache data
- **Load Balancing**: Multiple service instances behind load balancer

## 🚀 Deployment

### Production Deployment
```yaml
# docker-compose.prod.yml
version: '3.8'
services:
  alert-service:
    image: alert-service:1.0.0
    ports:
      - "8085:8085"
    environment:
      - MONGODB_HOST=mongodb-cluster
      - EUREKA_HOST=discovery-cluster
      - APP_ENVIRONMENT=prod
    deploy:
      replicas: 3
      resources:
        limits:
          cpus: '1'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
```

### Kubernetes Deployment
```yaml
# k8s-deployment.yml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: alert-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: alert-service
  template:
    metadata:
      labels:
        app: alert-service
    spec:
      containers:
      - name: alert-service
        image: alert-service:1.0.0
        ports:
        - containerPort: 8085
        env:
        - name: MONGODB_HOST
          value: "mongodb-service"
        - name: EUREKA_HOST  
          value: "discovery-service"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
```

## 📝 License

This project is part of the Safety Alert System microservice architecture.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check the troubleshooting section
- Review the API documentation
- Contact the development team

---

**Alert Service** - Part of the Safety Alert System Microservices Architecture
*Real-time Safety Incident Management*