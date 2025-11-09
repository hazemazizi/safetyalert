# Common Feign Interface Module

## Summary
Complete shared module for Safety Alert System microservices with:
- ✅ 4 DTOs (AlertDTO, EmergencyDTO, UserDTO, ProfileDTO)
- ✅ 3 Feign Client Interfaces (UserFeignClient, AnalyticsFeignClient, AlertFeignClient)
- ✅ Response Wrappers (ApiResponse, PaginatedResponse)
- ✅ Exception Classes (SafetyAlertException, ResourceNotFoundException, ValidationException)
- ✅ Common Enums and Utilities
- ✅ Comprehensive documentation

## Structure
```
common-feign-interface/
├── pom.xml
├── src/main/java/com/safetyalert/common/
│   ├── config/FeignConfig.java
│   ├── dto/ (4 DTOs with nested classes)
│   ├── exception/ (3 exception classes)
│   ├── feign/ (3 Feign client interfaces)
│   ├── response/ (2 response wrappers)
│   ├── util/CommonUtils.java
│   └── enums/CommonEnums.java
└── README.md
```

## Features
- **Inter-service Communication**: Ready-to-use Feign clients
- **Data Consistency**: Shared DTOs across all services
- **Error Handling**: Standardized exception classes
- **Response Formatting**: Consistent API responses
- **Utility Functions**: Common helper methods

## Usage
Add as dependency to any microservice:
```xml
<dependency>
    <groupId>com.safetyalert</groupId>
    <artifactId>common-feign-interface</artifactId>
    <version>1.0.0</version>
</dependency>
```

Ready to be used by:
- ✅ alert-service
- ✅ analytics-service  
- ✅ user-service (NestJS)

## Build
```bash
mvn clean package
mvn clean install  # Install to local repo
```

This module enables seamless communication and data consistency across all microservices in the Safety Alert System architecture.