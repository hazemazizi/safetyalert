# Discovery Service

Eureka Discovery Server for the Safety Alert System microservices architecture.

## Features

- **Service Discovery**: Registers and discovers all microservices in the system
- **Health Monitoring**: Monitors the health status of all registered services
- **Dashboard**: Web-based dashboard available at http://localhost:8761
- **API Endpoints**: REST API for monitoring registered services
- **Self-Preservation**: Built-in fault tolerance and self-preservation mechanisms

## Configuration

The service is configured to:
- **Port**: 8761
- **Self-Registration**: Disabled (it's the server, not a client)
- **Registry Fetch**: Disabled (server doesn't need to fetch registry)
- **Self-Preservation**: Enabled for better fault tolerance
- **Eviction Interval**: 60 seconds
- **Response Cache Update**: 30 seconds

## Endpoints

### Eureka Dashboard
- `GET /` - Eureka Server dashboard
- `GET /eureka/apps` - List of all registered applications
- `GET /eureka/apps/{appName}` - Instances of specific application

### Custom Monitoring API
- `GET /api/discovery/services` - Get all registered services
- `GET /api/discovery/health` - Get health status of all services
- `GET /api/discovery/eureka/apps` - Detailed application information

### Health Check
- `GET /actuator/health` - Service health endpoint

## Registered Services

The following services will be registered with this Eureka server:

1. **config-service** (Port: 8888) - Spring Cloud Config Server
2. **api-gateway** (Port: 8080) - Spring Cloud Gateway
3. **alert-service** (Port: 8081) - Alert management service
4. **analytics-service** (Port: 8082) - Analytics service
5. **user-service** (Port: 8083) - User management service (NestJS)

## Running the Service

### Local Development
```bash
# Build the project
mvn clean package

# Run the service
java -jar target/discovery-service-1.0.0.jar
```

### Docker
```bash
# Build Docker image
docker build -t discovery-service:1.0.0 .

# Run container
docker run -p 8761:8761 discovery-service:1.0.0
```

## Accessing the Dashboard

After starting the service, access the Eureka dashboard at:
- **URL**: http://localhost:8761
- **Features**:
  - View all registered applications
  - Monitor service status (UP/DOWN)
  - See instance details and health
  - Track service registration and deregistration

## API Usage Examples

### Get All Services
```bash
curl http://localhost:8761/api/discovery/services
```

### Get Health Status
```bash
curl http://localhost:8761/api/discovery/health
```

### Get Detailed Application Info
```bash
curl http://localhost:8761/api/discovery/eureka/apps
```