package com.safetyalert.common_feign_interface.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private String id;

    @NotNull
    @Email
    private String email;

    @Size(min = 3, max = 50)
    private String username;

    private String password; // Only used for creation, never returned

    @NotNull
    @Size(min = 1, max = 50)
    private String firstName;

    @NotNull
    @Size(min = 1, max = 50)
    private String lastName;

    private String phoneNumber;

    private UserStatus status;
    private UserType userType;

    private Set<String> roles;
    private Set<String> permissions;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastLoginAt;

    private Boolean emailVerified;
    private Boolean phoneVerified;

    private String profileId; // Reference to ProfileDTO

    // Security and session information
    private String resetPasswordToken;
    private Instant resetPasswordExpires;
    private String emailVerificationToken;

    // Preferences and settings
    private UserPreferences preferences;

    // Account lockout information
    private Integer failedLoginAttempts;
    private Instant lockedUntil;
    private Boolean accountLocked;

    public enum UserStatus {
        ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION, DELETED
    }

    public enum UserType {
        CITIZEN, RESPONDER, ADMIN, MODERATOR, ORGANIZATION
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserPreferences {
        private String language;
        private String timezone;
        private String theme;
        private Boolean notificationsEnabled;
        private Boolean emailNotifications;
        private Boolean smsNotifications;
        private Boolean pushNotifications;

        // Safety-specific preferences
        private Boolean allowLocationTracking;
        private Boolean allowEmergencyContact;
        private Boolean enableAutoSOS;
        private String preferredContactMethod;
    }
}