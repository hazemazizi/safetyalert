// MongoDB initialization script for User Service

// Switch to the user database
db = db.getSiblingDB('safety_alert_users');

// Create indexes for better performance
db.users.createIndex({ "email": 1 }, { unique: true });
db.users.createIndex({ "username": 1 }, { unique: true });
db.users.createIndex({ "role": 1 });
db.users.createIndex({ "status": 1 });
db.users.createIndex({ "createdAt": -1 });
db.users.createIndex({ "lastLoginAt": -1 });
db.users.createIndex({ "emailVerifiedAt": 1 });
db.users.createIndex({ "activity.lastActiveAt": 1 });
db.users.createIndex({ "consents.termsAcceptedAt": 1 });

// Create a test admin user (password: admin123)
db.users.insertOne({
  username: "admin",
  email: "admin@safetyalert.com",
  password: "$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewfhP3XoXRbt2t9S", // admin123
  firstName: "System",
  lastName: "Administrator",
  role: "admin",
  status: "active",
  isVerified: true,
  emailVerifiedAt: new Date(),
  phoneNumber: "+1234567890",
  timezone: "UTC",
  language: "en",
  profileCompletion: 100,
  preferences: {
    theme: "light",
    notifications: {
      email: true,
      sms: true,
      push: true
    }
  },
  notifications: {
    email: true,
    sms: true,
    push: true,
    marketing: false
  },
  privacy: {
    shareLocation: true,
    shareWithEmergencyContacts: true,
    allowAnalytics: true,
    dataRetentionDays: 365
  },
  consents: {
    termsAccepted: true,
    termsAcceptedAt: new Date(),
    privacyAccepted: true,
    privacyAcceptedAt: new Date(),
    marketingAccepted: false
  },
  emergencyContact: {
    name: "Emergency Contact",
    phone: "+1234567891",
    email: "emergency@safetyalert.com",
    relationship: "emergency_contact"
  },
  medicalInfo: {
    allergies: [],
    conditions: [],
    medications: [],
    bloodType: "O+"
  },
  devices: [],
  activity: {
    lastActiveAt: new Date(),
    sessionsCount: 0,
    totalLoginTime: 0,
    featureUsage: {}
  },
  adminNotes: [],
  createdAt: new Date(),
  updatedAt: new Date()
});

print('User Service database initialized successfully');
print('Test admin user created:');
print('- Email: admin@safetyalert.com');
print('- Password: admin123');
print('- Role: admin');