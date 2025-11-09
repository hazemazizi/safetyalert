# API Gateway

Spring Cloud Gateway for the Safety Alert System microservices architecture.

## Features

- **Request Routing**: Routes requests to appropriate microservices using service discovery
- **Load Balancing**: Automatic load balancing with Eureka integration
- **Request/Response Logging**: Comprehensive request and response logging with correlation IDs
- **CORS Support**: Cross-origin resource sharing configuration
- **Rate Limiting**: Request rate limiting for each service
- **Retry Logic**: Automatic retry for failed requests
- **Error Handling**: Global error handling and fallback responses
- **Health Monitoring**: Health checks and service discovery integration
- **Prometheus Metrics**: Metrics export for monitoring
- **Security**: Basic security configuration

## Route Configuration

The gateway routes requests to the following services:

| Path Pattern | Target Service | Service Name | Port | Rate Limit |
|--------------|----------------|--------------|------|------------|
| `/alerts/**` | Alert Service | alert-service | 8081 | 10 req/s |
| `/sos/**` | Alert Service | alert-service | 8081 | 10 req/s |
| `/analytics/**` | Analytics Service | analytics-service | 8082 | 5 req/s |
| `/users/**` | User Service | user-service | 8083 | 10 req/s |
| `/profiles/**` | User Service | user-service | 8083 | 10 req/s |
| `/eureka/**` | Discovery Service | discovery-service | 8761 | N/A |

## Request Flow

```
Client Request
     ↓
[API Gateway :8080]
     ↓ (Service Discovery)
[Route Matching]
     ↓ (Load Balancing)
[Microservice]
     ↓
[Response with Logging]
     ↓
Client Response
```

## Filters and Middleware

### 1. Logging Filter (Global)
- **Order**: -1 (executes first)
- **Features**:
  - Adds correlation IDs for request tracing
  - Logs request details (method, path, user agent, client IP)
  - Logs response status and duration
  - Adds X-Request-Start header

### 2. Error Handler Filter (Global)
- **Order**: -10
- **Features**:
  - Catches and handles gateway errors
  - Sets appropriate HTTP status codes
  - Returns JSON error responses
  - Logs error details

### 3. CORS Configuration
- **Features**:
  - Allows all origins (*)
  - Supports all HTTP methods
  - Allows all headers
  - Enables credentials
  - 1-hour preflight cache

### 4. Rate Limiting
- **Alert Service**: 10 req/s (burst 20)
- **Analytics Service**: 5 req/s (burst 10)
- **User Service**: 10 req/s (burst 20)
- **Redis**: Required for rate limiting

## Endpoints

### Gateway Management
- `GET /actuator/gateway/routes` - Get all configured routes
- `GET /actuator/health` - Gateway health check
- `GET /actuator/metrics` - Prometheus metrics
- `GET /actuator/prometheus` - Prometheus format metrics

### Custom API
- `GET /api/gateway/routes` - Get routes in JSON format
- `GET /api/gateway/health` - Gateway health status
- `GET /api/gateway/info` - Gateway information

## Configuration

### Eureka Integration
- **Service Name**: api-gateway
- **Discovery URL**: http://localhost:8761/eureka/
- **Auto-registration**: Enabled
- **Service Discovery**: Enabled for load balancing

### Rate Limiting
- **Redis Required**: Yes
- **Redis Host**: localhost
- **Redis Port**: 6379
- **Database**: 0

### Security
- **CORS**: Enabled for all origins
- **Request Size**: Default Spring Boot limits
- **Timeout**: Default gateway timeouts

## Environment Variables

```bash
# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
REDIS_DATABASE=0

# Eureka Configuration
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://localhost:8761/eureka/

# JWT Configuration (for future auth)
JWT_ISSUER_URI=http://localhost:8080

# Logging
LOGGING_LEVEL_COM_SAFETYALERT_GATEWAY=DEBUG
LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_CLOUD_GATEWAY=DEBUG
```

## Running the Service

### Local Development
```bash
# Build the project
mvn clean package

# Run the service
java -jar target/api-gateway-1.0.0.jar
```

### Docker
```bash
# Build Docker image
docker build -t api-gateway:1.0.0 .

# Run container
docker run -p 8080:8080 api-gateway:1.0.0
```

### With Docker Compose
```bash
# Start all services including Redis for rate limiting
docker-compose up -d
```

## Usage Examples

### Testing Route Configuration
```bash
# Get all configured routes
curl http://localhost:8080/api/gateway/routes

# Get gateway health
curl http://localhost:8080/api/gateway/health

# Get gateway info
curl http://localhost:8080/api/gateway/info
```

### Testing Service Routing
```bash
# Test alert service route
curl http://localhost:8080/alerts/health

# Test analytics service route
curl http://localhost:8080/analytics/health

# Test user service route
curl http://localhost:8080/users/health
```

### Rate Limiting Test
```bash
# This should be rate limited after exceeding the limit
for i in {1..25}; do
  curl http://localhost:8080/alerts/test
  echo "Request $i"
done
```

## Monitoring and Observability

### Prometheus Metrics
- Gateway request metrics
- Route metrics
- Response time metrics
- Error rate metrics

### Logging
- Request/response correlation IDs
- Detailed request information
- Service routing decisions
- Error details and stack traces

### Health Checks
- Gateway health endpoint
- Service discovery connectivity
- Redis connectivity (for rate limiting)

## Troubleshooting

### Common Issues

1. **Service Not Found**
   - Check if target service is registered with Eureka
   - Verify service name matches exactly
   - Check Eureka dashboard at http://localhost:8761

2. **Rate Limiting Not Working**
   - Ensure Redis is running on localhost:6379
   - Check Redis connection in logs
   - Verify Redis database configuration

3. **CORS Issues**
   - Check CORS configuration in CorsConfig
   - Verify client is sending correct headers
   - Check preflight requests in browser

4. **High Latency**
   - Check service response times
   - Verify load balancing configuration
   - Monitor network latency between services

### Debug Commands
```bash
# Check routes configuration
curl http://localhost:8080/actuator/gateway/routes

# Monitor gateway logs
tail -f logs/api-gateway.log

# Check Eureka registration
curl http://localhost:8761/eureka/apps

# Test individual service endpoints
curl -v http://localhost:8080/alerts/health
```