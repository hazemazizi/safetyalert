package com.safetyalert.common_feign_interface.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class CommonUtils {
    
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    
    /**
     * Generate a unique correlation ID for request tracing
     */
    public static String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Get current timestamp in UTC
     */
    public static Instant getCurrentTimestamp() {
        return Instant.now();
    }
    
    /**
     * Format timestamp to ISO string
     */
    public static String formatTimestamp(Instant timestamp) {
        return LocalDateTime.ofInstant(timestamp, UTC_ZONE).format(ISO_FORMATTER);
    }
    
    /**
     * Validate email format (basic validation)
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    
    /**
     * Validate phone number format (basic validation)
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        // Remove all non-digit characters and check length
        String digitsOnly = phoneNumber.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 10 && digitsOnly.length() <= 15;
    }
    
    /**
     * Calculate distance between two coordinates in kilometers
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371; // Earth's radius in kilometers
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    /**
     * Sanitize string for safe usage (remove dangerous characters)
     */
    public static String sanitizeString(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("[<>\"'&]", "").trim();
    }
    
    /**
     * Check if string is null or empty
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Generate a simple hash for data integrity checking
     */
    public static int simpleHash(String data) {
        if (data == null) return 0;
        int hash = 7;
        for (int i = 0; i < data.length(); i++) {
            hash = hash * 31 + data.charAt(i);
        }
        return Math.abs(hash);
    }
    
    /**
     * Parse coordinates from string format "lat,lng"
     */
    public static double[] parseCoordinates(String coordinateString) {
        if (coordinateString == null || coordinateString.isEmpty()) {
            return new double[]{0, 0};
        }
        
        String[] parts = coordinateString.split(",");
        if (parts.length != 2) {
            return new double[]{0, 0};
        }
        
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lng = Double.parseDouble(parts[1].trim());
            return new double[]{lat, lng};
        } catch (NumberFormatException e) {
            return new double[]{0, 0};
        }
    }
    
    /**
     * Format coordinates as "lat,lng" string
     */
    public static String formatCoordinates(double lat, double lng) {
        return String.format("%.6f,%.6f", lat, lng);
    }
    
    /**
     * Get priority level as integer
     */
    public static int getPriorityLevel(String priority) {
        if (priority == null) return 1;
        
        switch (priority.toLowerCase()) {
            case "urgent": return 5;
            case "critical": return 4;
            case "high": return 3;
            case "medium": return 2;
            case "low": return 1;
            default: return 1;
        }
    }
    
    /**
     * Validate coordinates are within valid ranges
     */
    public static boolean isValidCoordinates(double lat, double lng) {
        return lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180;
    }
}