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
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {

    private String id;

    @NotNull
    @Size(min = 1, max = 50)
    private String firstName;

    @NotNull
    @Size(min = 1, max = 50)
    private String lastName;

    @NotNull
    @Email
    private String email;

    private String phoneNumber;

    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;

    private Double latitude;
    private Double longitude;

    private Instant dateOfBirth;
    private String gender;

    // Emergency contact information
    private List<EmergencyContact> emergencyContacts;

    // Medical information (basic, for emergency responders)
    private List<String> allergies;
    private List<String> medicalConditions;
    private String bloodType;
    private String medications;

    // Safety preferences
    private SafetyPreferences safetyPreferences;

    // Account information
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastActiveAt;

    private ProfileStatus status;
    private PrivacySettings privacySettings;

    private Map<String, Object> metadata;

    public enum ProfileStatus {
        ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmergencyContact {
        private String name;
        private String relationship;
        private String phoneNumber;
        private String email;
        private Boolean isPrimary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SafetyPreferences {
        private Boolean allowLocationSharing;
        private Boolean allowEmergencyContact;
        private Boolean allowMedicalInfo;
        private String preferredHospital;
        private String insuranceInfo;
        private List<String> languages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrivacySettings {
        private ProfileVisibility profileVisibility;
        private Boolean showContactInfo;
        private Boolean showLocation;
        private Boolean showMedicalInfo;

        public enum ProfileVisibility {
            PUBLIC, CONTACTS, PRIVATE
        }
    }
}