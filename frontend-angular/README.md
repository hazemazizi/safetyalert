# Safety Alert System - Angular Frontend

A modern, responsive web application built with **Angular 16** for the Safety Alert System - Microservice Edition.

## 🚀 Features

### Core Functionality
- **Real-time Alert Management** - Create, view, update, and manage safety alerts
- **User Authentication & Authorization** - JWT-based auth with role-based access control
- **Real-time Updates** - WebSocket integration for live notifications
- **Responsive Design** - Mobile-first design with Tailwind CSS
- **State Management** - NgRx for predictable state management
- **Progressive Web App** - PWA capabilities for mobile experience

### User Roles & Permissions
- **ADMIN** - Full system access and user management
- **USER** - Create and view own alerts, manage profile
- **EMERGENCY_CONTACT** - View all alerts, respond to incidents
- **MEDICAL_STAFF** - View medical alerts, manage medical information
- **DISPATCHER** - Manage alerts, assign responders, coordinate responses

### Technical Features
- **Angular 16** - Latest Angular framework with standalone components support
- **TypeScript** - Full type safety and modern JavaScript features
- **RxJS** - Reactive programming for data streams
- **NgRx** - State management with effects and selectors
- **Tailwind CSS** - Utility-first CSS framework
- **Chart.js Integration** - Data visualization and analytics
- **Socket.io Client** - Real-time bidirectional communication
- **Responsive Design** - Mobile, tablet, and desktop optimized

## 🛠️ Technology Stack

### Frontend Framework
- **Angular 16.2.12** - Modern web framework
- **TypeScript 5.1.6** - Type-safe JavaScript
- **RxJS 7.8.1** - Reactive programming
- **Zone.js 0.13.3** - Change detection

### State Management
- **NgRx Store 16.3.0** - State container
- **NgRx Effects 16.3.0** - Side effect management
- **NgRx Store DevTools 16.3.0** - Development debugging

### UI & Styling
- **Tailwind CSS 3.3.5** - Utility-first CSS
- **Lucide Angular 0.279.0** - Icon library
- **Chart.js 4.4.0** - Charts and graphs
- **ng2-charts 4.1.1** - Angular charts wrapper

### Real-time Communication
- **Socket.io Client 4.7.2** - WebSocket communication
- **Date-fns 2.30.0** - Date manipulation

### Development Tools
- **Angular CLI 16.2.8** - Development and build tool
- **Karma & Jasmine** - Testing framework
- **ESLint** - Code linting
- **Prettier** - Code formatting

## 📁 Project Structure

```
src/
├── app/
│   ├── core/                 # Core functionality
│   │   ├── guards/          # Route guards
│   │   ├── interceptors/    # HTTP interceptors
│   │   ├── models/          # TypeScript interfaces
│   │   ├── services/        # Core services
│   │   └── store/           # NgRx store
│   ├── features/            # Feature modules
│   │   ├── auth/           # Authentication
│   │   ├── dashboard/      # Dashboard
│   │   ├── alerts/         # Alert management
│   │   ├── analytics/      # Analytics
│   │   ├── users/          # User management
│   │   ├── profile/        # User profile
│   │   ├── settings/       # Settings
│   │   └── admin/          # Admin panel
│   ├── layout/             # Layout components
│   ├── shared/             # Shared components
│   ├── app.component.ts    # Root component
│   ├── app.module.ts       # Root module
│   └── app-routing.module.ts # Routing configuration
├── assets/                 # Static assets
├── environments/           # Environment configurations
└── styles.scss            # Global styles
```

## 🚀 Quick Start

### Prerequisites
- Node.js 18.x or higher
- npm 9.x or higher
- Angular CLI 16.x

### Installation

1. **Install dependencies**
   ```bash
   npm install
   ```

2. **Development server**
   ```bash
   npm start
   # Runs on http://localhost:3000
   ```

3. **Build for production**
   ```bash
   npm run build:prod
   ```

4. **Run tests**
   ```bash
   npm test
   ```

5. **Run e2e tests**
   ```bash
   npm run e2e
   ```

## 🏗️ Architecture

### State Management (NgRx)

The application uses **NgRx** for state management with the following structure:

- **Actions** - Define what happened
- **Reducers** - Define how state changes
- **Effects** - Handle side effects (API calls, WebSocket events)
- **Selectors** - Query state slices
- **Store** - Single source of truth

### Services Architecture

- **ApiService** - HTTP client wrapper with interceptors
- **AuthService** - Authentication and authorization
- **WebSocketService** - Real-time communication
- **AlertService** - Alert CRUD operations
- **UserService** - User management
- **AnalyticsService** - Data analytics
- **NotificationService** - UI notifications

### Component Architecture

- **Smart Components** - Connected to NgRx store
- **Dumb Components** - Pure presentation components
- **Shared Components** - Reusable UI components
- **Layout Components** - Shell and navigation

## 🔧 Configuration

### Environment Variables

Create `src/environments/environment.ts`:

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
  wsUrl: 'http://localhost:8080',
  appName: 'Safety Alert System',
  version: '1.0.0'
};
```

### API Configuration

The frontend expects the following API endpoints:

- `GET /api/auth/login` - User authentication
- `GET /api/users/profile` - User profile
- `GET /api/alerts` - List alerts
- `GET /api/alerts/active` - Active alerts
- `GET /api/analytics/dashboard` - Dashboard metrics

### WebSocket Events

- `alert:new` - New alert created
- `alert:update` - Alert status changed
- `alert:delete` - Alert deleted
- `system:notification` - System notifications
- `user:update` - User information updated

## 🎨 Design System

### Color Palette
- **Primary**: Blue (#3b82f6)
- **Secondary**: Gray (#64748b)
- **Success**: Green (#22c55e)
- **Warning**: Orange (#f59e0b)
- **Error**: Red (#ef4444)

### Typography
- **Font Family**: Inter
- **Base Size**: 16px
- **Scale**: Modular scale for consistent sizing

### Components
- **Cards** - Content containers
- **Forms** - Input validation and submission
- **Tables** - Data display with sorting/filtering
- **Modals** - Overlay dialogs
- **Notifications** - Toast messages
- **Charts** - Data visualization

## 🔐 Security

### Authentication
- **JWT Tokens** - Stateless authentication
- **Refresh Tokens** - Automatic token renewal
- **Route Guards** - Protected routes
- **HTTP Interceptors** - Automatic token injection

### Authorization
- **Role-based Access Control (RBAC)**
- **Route-level Permissions**
- **Component-level Visibility**
- **API Endpoint Protection**

### Data Protection
- **Input Validation** - Client and server-side
- **XSS Prevention** - Sanitized content
- **CSRF Protection** - Token-based requests
- **Secure Headers** - Security-focused HTTP headers

## 📱 Progressive Web App

### Features
- **Service Worker** - Offline capability
- **App Manifest** - Installable app
- **Push Notifications** - Real-time alerts
- **Background Sync** - Offline data sync

### Configuration
The app is configured as a PWA with:
- Offline functionality
- Push notification support
- App-like experience
- Responsive design

## 🧪 Testing

### Unit Tests
- **Component Testing** - Angular Testing Utilities
- **Service Testing** - Mocked dependencies
- **Store Testing** - NgRx testing utilities
- **Guard Testing** - Route protection

### E2E Tests
- **User Journeys** - Complete workflows
- **API Integration** - Backend communication
- **Cross-browser** - Browser compatibility
- **Mobile Testing** - Responsive behavior

### Test Commands
```bash
npm test                 # Unit tests
npm run test:coverage    # Coverage report
npm run e2e             # End-to-end tests
npm run lint            # Code linting
```

## 📦 Build & Deployment

### Development Build
```bash
npm run build
```

### Production Build
```bash
npm run build:prod
```

### Docker Build
```dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build:prod

FROM nginx:alpine
COPY --from=build /app/dist/safety-alert-frontend /usr/share/nginx/html
EXPOSE 80
```

### Environment Configuration

#### Development
- API URL: `http://localhost:8080/api`
- WebSocket URL: `http://localhost:8080`
- Debug: Enabled
- Logging: Verbose

#### Production
- API URL: `https://api.safety-alert.com/api`
- WebSocket URL: `https://api.safety-alert.com`
- Debug: Disabled
- Logging: Error only

## 🔍 Monitoring & Analytics

### Performance Monitoring
- **Bundle Analysis** - Size optimization
- **Core Web Vitals** - User experience metrics
- **Error Tracking** - Runtime error monitoring
- **User Analytics** - Usage patterns

### Development Tools
- **Angular DevTools** - Component inspection
- **Redux DevTools** - State debugging
- **Source Maps** - Original code mapping
- **Hot Reload** - Development efficiency

## 🚀 Performance Optimization

### Code Splitting
- **Lazy Loading** - Route-based code splitting
- **Dynamic Imports** - On-demand loading
- **Tree Shaking** - Dead code elimination
- **Bundle Optimization** - Minification and compression

### Runtime Optimization
- **OnPush Strategy** - Change detection optimization
- **Track By Functions** - List rendering optimization
- **Virtual Scrolling** - Large list handling
- **Image Optimization** - Lazy loading and compression

## 🤝 Contributing

### Development Guidelines
1. **Code Style** - Follow Angular style guide
2. **Commit Messages** - Conventional commits
3. **Testing** - Write tests for new features
4. **Documentation** - Update docs for changes
5. **Review Process** - Pull request review

### Code Organization
- **Feature Modules** - Logical grouping
- **Shared Components** - Reusable code
- **Services** - Business logic
- **Models** - Type definitions
- **Guards** - Route protection

## 📄 License

This project is part of the Safety Alert System - Microservice Edition. See the main project license for details.

## 🆘 Support

For technical support:
- **Documentation**: [Main project docs](../README.md)
- **Issues**: Create an issue in the repository
- **API Reference**: Backend API documentation
- **User Guide**: End-user documentation

---

**Built with ❤️ using Angular 16 and modern web technologies**