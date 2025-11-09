# User Service

User Management and Authentication Service for the Safety Alert System built with NestJS, featuring comprehensive user management, JWT authentication, role-based access control, and audit logging.

## 🚀 Features

### Core Features
- **User Registration & Authentication**: Secure user registration with email/username and password
- **JWT Token-based Authentication**: Stateless JWT authentication with configurable expiration
- **Role-based Access Control (RBAC)**: Support for multiple user roles (Admin, User, Emergency Contact, Medical Staff, Dispatcher)
- **Profile Management**: Comprehensive user profiles with personal information, preferences, and settings
- **Emergency Contact Management**: Store and manage emergency contact information
- **Medical Information Storage**: Secure storage of medical information (allergies, conditions, medications)
- **Device Management**: Support for multiple device registration and push notifications
- **Account Security**: Account lockout protection, password strength validation, and security monitoring

### Authentication & Security
- **Email Verification**: Secure email verification with token-based confirmation
- **Phone Verification**: SMS-based phone number verification
- **Password Reset**: Secure password reset with time-limited tokens
- **Account Lockout**: Protection against brute force attacks with configurable lockout periods
- **Two-Factor Authentication Support**: Framework for implementing 2FA
- **Security Event Logging**: Comprehensive audit logging for all security-related events
- **Session Management**: JWT-based sessions with refresh token support

### Data Management
- **Dual Database Support**: MongoDB for user data, PostgreSQL for audit logs
- **Audit Logging**: Complete audit trail of user activities and system events
- **Data Validation**: Comprehensive input validation using class-validator
- **Soft Deletes**: Safe user deactivation rather than hard deletion
- **Data Retention**: Configurable data retention policies

### API Features
- **RESTful API**: Well-structured RESTful API with consistent naming conventions
- **OpenAPI/Swagger Documentation**: Comprehensive API documentation with interactive testing
- **Rate Limiting**: Built-in rate limiting to prevent abuse
- **CORS Support**: Cross-origin resource sharing configuration
- **Health Checks**: Health, readiness, and liveness endpoints
- **Error Handling**: Consistent error responses and logging

### Monitoring & Analytics
- **Prometheus Metrics**: Application metrics exposed for monitoring
- **User Statistics**: Real-time user statistics and analytics
- **Audit Analytics**: Security event analysis and reporting
- **Performance Monitoring**: Built-in performance monitoring capabilities

## 🏗️ Architecture

### Technology Stack
- **Framework**: NestJS with TypeScript
- **Databases**: 
  - MongoDB (primary data store for user information)
  - PostgreSQL (audit logs and system data)
- **Authentication**: JWT with Passport.js
- **Validation**: class-validator and class-transformer
- **Documentation**: Swagger/OpenAPI
- **Security**: Helmet, CORS, rate limiting
- **Testing**: Jest with comprehensive test coverage
- **Containerization**: Docker with multi-stage builds

### Database Schema

#### MongoDB (User Data)
```javascript
{
  _id: ObjectId,
  username: String (unique, indexed),
  email: String (unique, indexed),
  password: String (hashed),
  firstName: String,
  lastName: String,
  phoneNumber: String,
  avatarUrl: String,
  role: Enum [admin, user, emergency_contact, medical_staff, dispatcher],
  status: Enum [active, inactive, suspended, pending_verification],
  isVerified: Boolean,
  emailVerifiedAt: Date,
  phoneVerifiedAt: Date,
  lastLoginAt: Date,
  failedLoginAttempts: Number,
  lockedUntil: Date,
  resetPasswordToken: String,
  resetPasswordExpires: Date,
  emailVerificationToken: String,
  emailVerificationExpires: Date,
  twoFactorSecret: String,
  isTwoFactorEnabled: Boolean,
  preferences: Object,
  emergencyContact: Object,
  medicalInfo: Object,
  profileCompletion: Number (0-100),
  timezone: String,
  language: String,
  notifications: Object,
  devices: Array,
  privacy: Object,
  consents: Object,
  activity: Object,
  adminNotes: Array,
  createdAt: Date,
  updatedAt: Date
}
```

#### PostgreSQL (Audit Logs)
```sql
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(255),
    event_type VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'low',
    description TEXT NOT NULL,
    metadata JSONB,
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    user_agent TEXT,
    session_id VARCHAR(255),
    device_id VARCHAR(255),
    device_type VARCHAR(100),
    browser VARCHAR(100),
    operating_system VARCHAR(100),
    location VARCHAR(255),
    request_id VARCHAR(255),
    service_name VARCHAR(255),
    correlation_id VARCHAR(255),
    is_system_generated BOOLEAN DEFAULT FALSE,
    is_security_event BOOLEAN DEFAULT FALSE,
    requires_review BOOLEAN DEFAULT FALSE,
    review_notes TEXT,
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 🔧 Installation & Setup

### Prerequisites
- Node.js 18+ and npm
- MongoDB 7.0+
- PostgreSQL 15+
- Redis (optional, for caching)
- Docker and Docker Compose (for containerized setup)

### Local Development

1. **Clone and Install Dependencies**
   ```bash
   cd user-service
   npm install
   ```

2. **Environment Configuration**
   ```bash
   cp .env.example .env
   # Edit .env with your configuration
   ```

3. **Database Setup**
   
   **MongoDB:**
   ```bash
   # Start MongoDB locally or use Docker
   docker run -d -p 27017:27017 --name mongodb mongo:7.0
   ```

   **PostgreSQL:**
   ```bash
   # Start PostgreSQL locally or use Docker
   docker run -d -p 5432:5432 --name postgres \\
     -e POSTGRES_DB=safety_alert_audit \\
     -e POSTGRES_USER=postgres \\
     -e POSTGRES_PASSWORD=password123 \\
     postgres:15-alpine
   ```

4. **Run the Service**
   ```bash
   # Development mode
   npm run start:dev
   
   # Production mode
   npm run build
   npm run start:prod
   ```

### Docker Setup

1. **Start All Services**
   ```bash
   docker-compose up -d
   ```

2. **Access Services**
   - User Service API: http://localhost:8080/api
   - API Documentation: http://localhost:8080/api/docs
   - Health Check: http://localhost:8080/health
   - MailHog (Email Testing): http://localhost:8025
   - Prometheus: http://localhost:9091
   - Grafana: http://localhost:3001 (admin/admin123)

## 📚 API Documentation

### Authentication Endpoints

#### POST /api/auth/register
Register a new user account.

**Request Body:**
```json
{
  "username": "johndoe",
  "email": "john.doe@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890"
}
```

**Response:**
```json
{
  "user": { /* user object */ },
  "accessToken": "jwt_token_here",
  "expiresIn": 7200,
  "tokenType": "Bearer"
}
```

#### POST /api/auth/login
Authenticate user and receive JWT token.

**Request Body:**
```json
{
  "identifier": "john.doe@example.com",
  "password": "SecurePassword123!",
  "rememberMe": false
}
```

#### POST /api/auth/forgot-password
Request password reset email.

**Request Body:**
```json
{
  "email": "john.doe@example.com"
}
```

#### POST /api/auth/reset-password
Reset password using token.

**Request Body:**
```json
{
  "token": "reset_token_here",
  "newPassword": "NewSecurePassword123!",
  "confirmPassword": "NewSecurePassword123!"
}
```

### User Management Endpoints

#### GET /api/users
Get all users (Admin/Dispatcher only).

**Query Parameters:**
- `search` (optional): Search by username, email, or name
- `role` (optional): Filter by user role
- `status` (optional): Filter by user status
- `isVerified` (optional): Filter by verification status
- `page` (optional): Page number (default: 1)
- `limit` (optional): Items per page (default: 20)
- `sort` (optional): Sort field (default: createdAt)
- `order` (optional): Sort order (asc/desc, default: desc)

**Response:**
```json
{
  "data": [ /* user objects */ ],
  "total": 100,
  "page": 1,
  "limit": 20,
  "totalPages": 5
}
```

#### GET /api/users/me
Get current user profile (authenticated).

#### PATCH /api/users/me
Update current user profile.

#### POST /api/users/me/emergency-contact
Update emergency contact information.

#### POST /api/users/me/medical-info
Update medical information.

#### PATCH /api/users/me/notifications
Update notification preferences.

#### POST /api/users/me/devices
Register a device for push notifications.

### Admin Endpoints

#### POST /api/users
Create a new user (Admin only).

#### PATCH /api/users/:id/role
Update user role (Admin only).

#### PATCH /api/users/:id/status
Update user status (Admin/Dispatcher only).

#### DELETE /api/users/:id
Deactivate user account (Admin only).

#### GET /api/users/stats
Get user statistics (Admin/Dispatcher only).

#### POST /api/users/bulk-action
Perform bulk actions on multiple users (Admin only).

## 🔐 Security Features

### Authentication Security
- **JWT Tokens**: Stateless authentication with configurable expiration
- **Password Hashing**: bcrypt with configurable salt rounds (default: 12)
- **Account Lockout**: Protection against brute force attacks
- **Token Validation**: Automatic token validation and refresh

### Input Validation
- **Comprehensive Validation**: All inputs validated using class-validator
- **SQL Injection Prevention**: Using parameterized queries
- **XSS Protection**: Input sanitization and output encoding
- **CSRF Protection**: Built-in CSRF protection mechanisms

### Audit Logging
- **Security Events**: All security-related events are logged
- **User Activity**: Comprehensive user activity tracking
- **Data Changes**: Before/after values for all data changes
- **IP Tracking**: Source IP and user agent tracking
- **Review System**: Flag events for manual review

### Rate Limiting
- **Configurable Limits**: Rate limiting based on configuration
- **Security Protection**: Protection against abuse and DoS attacks
- **User-based Limiting**: Different limits for authenticated users

## 🧪 Testing

### Unit Tests
```bash
npm run test
```

### Test Coverage
```bash
npm run test:cov
```

### E2E Tests
```bash
npm run test:e2e
```

### Test Categories
- **Authentication Tests**: Login, registration, token validation
- **User Management Tests**: CRUD operations, role management
- **Security Tests**: Input validation, security event logging
- **Integration Tests**: Database operations, external service integration

## 📊 Monitoring & Metrics

### Health Checks
- **Basic Health**: `/health` - Service health status
- **Readiness**: `/health/ready` - Service readiness for traffic
- **Liveness**: `/health/live` - Service liveness check

### Metrics
- **Application Metrics**: Exposed at `/metrics` for Prometheus
- **Performance Metrics**: Response times, throughput
- **Security Metrics**: Failed login attempts, security events
- **Business Metrics**: User registrations, active users

### Logging
- **Structured Logging**: JSON-formatted logs for better parsing
- **Log Levels**: Configurable log levels (error, warn, info, debug)
- **Security Logs**: Separate security event logging
- **Audit Trail**: Complete audit trail of all user actions

## 🔄 Service Integration

### Eureka Service Discovery
- **Automatic Registration**: Service registers with Eureka on startup
- **Health Monitoring**: Eureka monitors service health
- **Load Balancing**: Support for multiple service instances

### API Gateway Integration
- **Route Configuration**: Routes through API Gateway
- **Authentication**: JWT token validation at gateway level
- **Rate Limiting**: Centralized rate limiting

### Config Service Integration
- **Centralized Configuration**: Configuration managed by config service
- **Environment-specific Configs**: Different configs for dev/prod
- **Hot Reloading**: Configuration changes without service restart

## 🚀 Deployment

### Production Deployment

1. **Environment Variables**
   ```bash
   # Set production environment variables
   export NODE_ENV=production
   export JWT_SECRET=your-production-jwt-secret
   export POSTGRES_PROD_PASSWORD=your-secure-password
   # ... other production configs
   ```

2. **Database Migration**
   ```bash
   # Run database migrations
   npm run migration:run
   ```

3. **Build and Deploy**
   ```bash
   # Build Docker image
   docker build -t user-service:1.0.0 .
   
   # Deploy to your orchestration platform
   kubectl apply -f k8s/
   # or
   docker-compose -f docker-compose.prod.yml up -d
   ```

### Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: user-service:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: NODE_ENV
          value: "production"
        - name: MONGODB_URI
          valueFrom:
            secretKeyRef:
              name: db-secrets
              key: mongodb-uri
        # ... other environment variables
```

### Environment-Specific Configurations

#### Development
- Debug logging enabled
- Database synchronization enabled
- CORS allows local development URLs
- Hot reloading enabled

#### Production
- Security hardening enabled
- Database synchronization disabled
- SSL/TLS required
- Monitoring and alerting enabled
- Performance optimization enabled

## 🤝 Contributing

### Code Style
- **TypeScript**: Strict typing enabled
- **ESLint**: Code linting with NestJS recommended rules
- **Prettier**: Automatic code formatting
- **Commit Messages**: Conventional commits format

### Development Guidelines
1. **Follow NestJS Patterns**: Use decorators, modules, and dependency injection
2. **Comprehensive Testing**: Add unit tests for all new features
3. **Documentation**: Update API documentation for new endpoints
4. **Security**: Consider security implications of all changes
5. **Performance**: Monitor performance impact of changes

### Pull Request Process
1. Fork the repository
2. Create a feature branch
3. Make your changes with tests
4. Ensure all tests pass
5. Update documentation
6. Submit pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

### Common Issues

#### Database Connection Issues
```bash
# Check MongoDB connection
mongodb://localhost:27017

# Check PostgreSQL connection
psql -h localhost -p 5432 -U postgres -d safety_alert_audit
```

#### Authentication Issues
- Ensure JWT_SECRET is set and consistent
- Check token expiration settings
- Verify database contains test users

#### Permission Issues
- Check user roles and permissions
- Verify JWT token includes role information
- Review audit logs for security events

### Debug Mode
```bash
# Enable debug logging
DEBUG=* npm run start:dev

# Or set specific debug categories
DEBUG=nestjs:* npm run start:dev
```

### Logs
```bash
# View application logs
docker logs -f user-service-app

# View specific log levels
docker logs -f user-service-app 2>&1 | grep ERROR
```

## 📈 Performance Considerations

### Database Optimization
- **Indexes**: Properly indexed fields for common queries
- **Connection Pooling**: Database connection pooling enabled
- **Query Optimization**: Efficient database queries

### Caching Strategy
- **Redis Integration**: Optional Redis caching for sessions
- **User Data Caching**: Frequently accessed user data cached
- **Configuration Caching**: Service configuration cached

### Scalability
- **Horizontal Scaling**: Stateless design allows horizontal scaling
- **Load Balancing**: Multiple service instances supported
- **Database Sharding**: Support for database sharding strategies

---

**Built with ❤️ for the Safety Alert System**