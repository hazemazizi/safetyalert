package com.safetyalert.alert_service.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Location model for geolocation data.
 * 
 * Represents geographical coordinates and location information
 * associated with safety alerts and emergencies.
 * 
 * @author MiniMax Agent
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Location {

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @JsonProperty("latitude")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @JsonProperty("longitude")
    private Double longitude;

    @JsonProperty("altitude")
    private Double altitude; // meters above sea level

    @JsonProperty("accuracy")
    private Double accuracy; // meters

    @Size(max = 200, message = "Address must not exceed 200 characters")
    @JsonProperty("address")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    @JsonProperty("city")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    @JsonProperty("state")
    private String state;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    @JsonProperty("country")
    private String country;

    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    @JsonProperty("postalCode")
    private String postalCode;

    @JsonProperty("placeId")
    private String placeId; // Google Places API ID

    @JsonProperty("nearbyLandmarks")
    private List<String> nearbyLandmarks;

    @JsonProperty("timezone")
    private String timezone;

    @JsonProperty("floor")
    private String floor;

    @JsonProperty("room")
    private String room;

    @JsonProperty("building")
    private String building;

    @JsonProperty("area")
    private String area; // neighborhood, district, etc.

    // Default constructor
    public Location() {
    }

    // Parameterized constructor
    public Location(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Location(Double latitude, Double longitude, String address) {
        this(latitude, longitude);
        this.address = address;
    }

    // Getters and Setters
    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getAltitude() {
        return altitude;
    }

    public void setAltitude(Double altitude) {
        this.altitude = altitude;
    }

    public Double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(Double accuracy) {
        this.accuracy = accuracy;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public List<String> getNearbyLandmarks() {
        return nearbyLandmarks;
    }

    public void setNearbyLandmarks(List<String> nearbyLandmarks) {
        this.nearbyLandmarks = nearbyLandmarks;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    // Utility methods
    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    public boolean hasAddress() {
        return address != null && !address.trim().isEmpty();
    }

    /**
     * Calculate distance to another location using Haversine formula.
     */
    public double distanceTo(Location other) {
        if (this.latitude == null || this.longitude == null || 
            other.getLatitude() == null || other.getLongitude() == null) {
            return Double.MAX_VALUE; // Invalid coordinates
        }
        
        final double R = 6371; // Earth's radius in kilometers
        
        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.getLatitude());
        double deltaLatRad = Math.toRadians(other.getLatitude() - this.latitude);
        double deltaLonRad = Math.toRadians(other.getLongitude() - this.longitude);
        
        double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                Math.sin(deltaLonRad / 2) * Math.sin(deltaLonRad / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c * 1000; // Return in meters
    }

    @Override
    public String toString() {
        return "Location{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                '}';
    }
}