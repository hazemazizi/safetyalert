package com.safetyalert.common_feign_interface.feign;


import com.safetyalert.common_feign_interface.dto.ProfileDTO;
import com.safetyalert.common_feign_interface.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@FeignClient(name = "user-service", path = "/users")
public interface UserFeignClient {

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    ResponseEntity<UserDTO> getUserById(@PathVariable String id);

    /**
     * Get user profile by user ID
     */
    @GetMapping("/{id}/profile")
    ResponseEntity<ProfileDTO> getUserProfile(@PathVariable String id);

    /**
     * Get user by email
     */
    @GetMapping("/email/{email}")
    ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email);

    /**
     * Update user profile
     */
    @PutMapping("/{id}/profile")
    ResponseEntity<ProfileDTO> updateUserProfile(
            @PathVariable String id,
            @RequestBody ProfileDTO profileDTO);

    /**
     * Get emergency contacts for a user
     */
    @GetMapping("/{id}/emergency-contacts")
    ResponseEntity<List<ProfileDTO.EmergencyContact>> getEmergencyContacts(@PathVariable String id);

    /**
     * Update emergency contacts for a user
     */
    @PutMapping("/{id}/emergency-contacts")
    ResponseEntity<List<ProfileDTO.EmergencyContact>> updateEmergencyContacts(
            @PathVariable String id,
            @RequestBody List<ProfileDTO.EmergencyContact> emergencyContacts);

    /**
     * Get users near a location (for emergency response)
     */
    @GetMapping("/nearby")
    ResponseEntity<List<UserDTO>> getUsersNearby(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5.0") Double radius);

    /**
     * Validate user exists and is active
     */
    @GetMapping("/{id}/validate")
    ResponseEntity<Boolean> validateUser(@PathVariable String id);

    /**
     * Get user location for emergency response
     */
    @GetMapping("/{id}/location")
    ResponseEntity<ProfileDTO> getUserLocation(@PathVariable String id);

    /**
     * Search users by name or email
     */
    @GetMapping("/search")
    ResponseEntity<List<UserDTO>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size);

    /**
     * Get user statistics for analytics
     */
    @GetMapping("/{id}/stats")
    ResponseEntity<UserStats> getUserStats(@PathVariable String id);

    /**
     * Update user preferences
     */
    @PutMapping("/{id}/preferences")
    ResponseEntity<UserDTO.UserPreferences> updateUserPreferences(
            @PathVariable String id,
            @RequestBody UserDTO.UserPreferences preferences);

    /**
     * Get users with emergency contact roles
     */
    @GetMapping("/emergency-contacts")
    ResponseEntity<List<UserDTO>> getEmergencyContactUsers();

    /**
     * Bulk validate multiple users
     */
    @PostMapping("/validate-bulk")
    ResponseEntity<List<String>> validateUsers(@RequestBody List<String> userIds);

    /**
     * Update user status (for emergency response coordination)
     */
    @PutMapping("/{id}/status")
    ResponseEntity<UserDTO> updateUserStatus(
            @PathVariable String id,
            @RequestParam UserDTO.UserStatus status);

    /**
     * Get user count for dashboard statistics
     */
    @GetMapping("/count")
    ResponseEntity<UserCount> getUserCount();

    /**
     * User statistics for analytics service
     */
    class UserStats {
        public Integer totalAlerts;
        public Integer resolvedAlerts;
        public Integer emergencyContacts;
        public Instant lastAlertAt;
        public Integer userTypeCount;
        public Boolean isActive;
    }

    /**
     * User count for analytics
     */
    class UserCount {
        public Long totalUsers;
        public Long activeUsers;
        public Long newUsersThisMonth;
        public Long emergencyContacts;
    }
}