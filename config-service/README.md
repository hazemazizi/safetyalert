# Config Service

Spring Cloud Config Server for the Safety Alert System microservices architecture.

## Features

- Serves configuration files from Git repository
- Supports multiple application profiles
- Provides centralized configuration management
- Health check endpoints available

## Configuration

The service is configured to connect to:
- Git Repository: `https://github.com/example/config-repo`
- Port: 8888

## Endpoints

- `GET /{application}/{profile}` - Get configuration for specific application and profile
- `GET /{application}/{profile}/{label}` - Get configuration with specific label
- `GET /actuator/health` - Health check endpoint

## Running the Service

```bash
# Build the project
mvn clean package

# Run the service
java -jar target/config-service-1.0.0.jar
```

## Docker

```bash
# Build Docker image
docker build -t config-service:1.0.0 .

# Run container
docker run -p 8888:8888 config-service:1.0.0
```