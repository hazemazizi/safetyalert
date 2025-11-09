# Common Feign Interface

Shared module for Safety Alert System microservices architecture containing DTOs, Feign interfaces, and common utilities.

## Purpose

This module serves as a shared library for all microservices in the Safety Alert System, providing:

- **Data Transfer Objects (DTOs)** for consistent data structure across services
- **Feign Client Interfaces** for inter-service communication
- **Common Response Wrappers** for consistent API responses
- **Exception Classes** for centralized error handling
- **Common Enums** for consistent status and type definitions

## Dependencies

This module is intended to be used as a dependency in other services:

```xml
<dependency>
    <groupId>com.safetyalert</groupId>
    <artifactId>common-feign-interface</artifactId>
    <version>1.0.0</version>
</dependency>
```

## DTOs (Data Transfer Objects)

### AlertDTO
Represents a safety alert in the system.

```java
public class AlertDTO {
    private String id;
    private String title;
    private String description;
    private AlertType type;
    private AlertStatus status;
    private String location;
    private Double latitude;
    private Double longitude;
    // ... other fields
}
```

**Enums:**
- `AlertType`: FIRE, MEDICAL, SECURITY, ENVIRONMENTAL, INFRASTRUCTURE, OTHER
- `AlertStatus`: REPORTED, ACKNOWLEDGED, IN_PROGRESS, RESOLVED, CANCELLED, ESCALATED

### EmergencyDTO
Represents emergency situations and SOS alerts.

```java
public class EmergencyDTO {
    private String id;
    private EmergencyType type;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private String reportedBy;
    private List<String> emergencyContacts;
    private EmergencyStatus status;
    // ... other fields
}
```

**Enums:**
- `EmergencyType`: SOS, FIRE, MEDICAL_EMERGENCY, CRIME, ACCIDENT, NATURAL_DISASTER, OTHER
- `EmergencyStatus`: ACTIVE, ACKNOWLEDGED, RESPONDING, RESOLVED, CANCELLED

### UserDTO
Represents user information in the system.

```java
public class UserDTO {
    private String id;
    private String email;
    private String username;
    private String firstName;
    private String lastName;
    private UserStatus status;
    private UserType userType;
    private Set<String> roles;
    private String profileId;
    // ... other fields
}
```

**Enums:**
- `UserStatus`: ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION, DELETED
- `UserType`: CITIZEN, RESPONDER, ADMIN, MODERATOR, ORGANIZATION

### ProfileDTO
Represents user profile information including emergency contacts and medical info.

```java
public class ProfileDTO {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private List<EmergencyContact> emergencyContacts;
    private List<String> allergies;
    private List<String> medicalConditions;
    private SafetyPreferences safetyPreferences;
    private PrivacySettings privacySettings;
    // ... other fields
}
```

## Feign Client Interfaces

### UserFeignClient
Interface for communicating with the user-service.

**Key Methods:**
- `getUserById(String id)` - Get user by ID
- `getUserProfile(String id)` - Get user profile
- `getUsersNearby(Double latitude, Double longitude, Double radius)` - Find users near location
- `validateUser(String id)` - Validate user exists and is active
- `getEmergencyContacts(String id)` - Get emergency contacts
- `searchUsers(String query, Integer page, Integer size)` - Search users

### AnalyticsFeignClient
Interface for communicating with the analytics-service.

**Key Methods:**
- `recordAlertEvent(AlertDTO alertDTO)` - Record alert for analytics
- `recordEmergencyEvent(EmergencyDTO emergencyDTO)` - Record emergency for analytics
- `getAlertStatistics(Instant startDate, Instant endDate, TimeGranularity granularity)` - Get alert stats
- `getDashboardSummary()` - Get dashboard summary
- `getRiskTrends(Integer days, TimeGranularity granularity)` - Get risk trends

### AlertFeignClient
Interface for communicating with the alert-service.

**Key Methods:**
- `getAlertById(String id)` - Get alert by ID
- `createAlert(AlertDTO alertDTO)` - Create new alert
- `updateAlertStatus(String id, AlertStatus status)` - Update alert status
- `triggerSOS(EmergencyDTO emergencyDTO)` - Trigger SOS emergency
- `getNearbyAlerts(Double latitude, Double longitude, Double radius)` - Get nearby alerts

## Response Wrappers

### ApiResponse<T>
Generic response wrapper for consistent API responses.

```java
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private String error;
    private Instant timestamp;
    private String correlationId;
}
```

**Usage:**
```java
// Success response
return ApiResponse.success(user, "User retrieved successfully");

// Error response
return ApiResponse.error("User not found", "INVALID_USER");
```

### PaginatedResponse<T>
Response wrapper for paginated data.

```java
public class PaginatedResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    // ... other pagination fields
}
```

## Exception Classes

### SafetyAlertException
Base exception class for the application.

```java
public class SafetyAlertException extends RuntimeException {
    private final String errorCode;
    // ... methods
}
```

### ResourceNotFoundException
Thrown when a requested resource is not found.

```java
// Usage
throw new ResourceNotFoundException("User", "id", userId);
```

### ValidationException
Thrown when validation fails.

```java
// Usage
throw new ValidationException("email", "Invalid email format");
```

## Common Enums

```java
public class CommonEnums {
    public enum Status { ACTIVE, INACTIVE, PENDING, SUSPENDED, DELETED }
    public enum Priority { LOW(1), MEDIUM(2), HIGH(3), CRITICAL(4), URGENT(5) }
    public enum AlertCategory { FIRE, MEDICAL, SECURITY, ENVIRONMENTAL, ... }
    public enum ResponseStatus { PENDING, ACKNOWLEDGED, IN_PROGRESS, ... }
    public enum LocationType { ADDRESS, COORDINATES, LANDMARK, ... }
}
```

## Usage in Microservices

### Adding as Dependency

In any microservice's `pom.xml`:

```xml
<dependency>
    <groupId>com.safetyalert</groupId>
    <artifactId>common-feign-interface</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Using Feign Clients

In a Spring Boot service:

```java
@Service
public class AlertService {
    
    @Autowired
    private UserFeignClient userFeignClient;
    
    @Autowired
    private AnalyticsFeignClient analyticsFeignClient;
    
    public void processAlert(AlertDTO alert) {
        // Get user information
        ResponseEntity<UserDTO> userResponse = userFeignClient.getUserById(alert.getCreatedBy());
        
        // Record analytics event
        analyticsFeignClient.recordAlertEvent(alert);
        
        // Process alert...
    }
}
```

### Using DTOs

```java
@RestController
public class AlertController {
    
    @PostMapping("/alerts")
    public ResponseEntity<ApiResponse<AlertDTO>> createAlert(@RequestBody @Valid AlertDTO alertDTO) {
        // Create alert logic
        return ResponseEntity.ok(ApiResponse.success(alertDTO, "Alert created successfully"));
    }
}
```

## Configuration

The module includes Feign configuration through `@EnableFeignClients` annotation which enables:

- **Service Discovery Integration** - Uses Eureka for load balancing
- **Circuit Breaker Support** - (when Hystrix is configured)
- **Request/Response Logging** - Configurable logging for debugging
- **Retry Logic** - Automatic retry for failed requests

## Best Practices

### 1. DTO Usage
- Always use DTOs for inter-service communication
- Validate DTOs at service boundaries
- Keep DTOs minimal and focused

### 2. Feign Client Usage
- Use proper HTTP methods (GET, POST, PUT, DELETE)
- Handle exceptions appropriately
- Use `@RequestParam` for query parameters
- Use `@PathVariable` for path parameters

### 3. Error Handling
- Use appropriate exception types
- Provide meaningful error messages
- Log exceptions with correlation IDs

### 4. Response Consistency
- Always use `ApiResponse<T>` for controller responses
- Use `PaginatedResponse<T>` for paginated endpoints
- Include proper HTTP status codes

## Build and Version

```bash
# Build the module
mvn clean package

# Install to local repository
mvn clean install

# Deploy to remote repository (if configured)
mvn clean deploy
```

## Dependencies

- Spring Boot 3.2.0
- Spring Cloud OpenFeign
- Spring Boot Starter Validation
- Jackson for JSON serialization
- Lombok (optional, for reduced boilerplate)

## Notes

- This module is designed to be versioned independently
- Changes to DTOs should be backward compatible when possible
- Feign clients should be tested against live services
- The module should not contain any service-specific business logic
- All classes are designed to be serializable for inter-service communication

This shared module ensures consistent data structures, communication patterns, and error handling across all microservices in the Safety Alert System architecture.