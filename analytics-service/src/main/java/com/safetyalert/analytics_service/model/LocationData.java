package com.safetyalert.analytics_service.model;

import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.geo.Point;

import java.util.List;
import java.util.Map;

/**
 * Location data entity for geospatial analytics.
 * 
 * This entity represents location information for analytics data
 * with support for geospatial indexing and queries.
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
public class LocationData {

    @GeoSpatialIndexed(type = org.springframework.data.mongodb.core.index.GeoSpatialIndexType.GEO_2DSPHERE)
    private Point coordinates; // [longitude, latitude]
    
    @Indexed
    private String address;
    
    @Indexed
    private String city;
    
    @Indexed
    private String state;
    
    @Indexed
    private String country;
    
    @Indexed
    private String postalCode;
    
    private double accuracy;
    private String timezone;
    private List<String> tags;
    private String locationType; // ADDRESS, COORDINATES, REGION
    private Map<String, Object> metadata;

    // Constructors
    public LocationData() {
    }

    public LocationData(double longitude, double latitude) {
        this.coordinates = new Point(longitude, latitude);
        this.locationType = "COORDINATES";
    }

    public LocationData(String address, String city, String state, String country) {
        this.address = address;
        this.city = city;
        this.state = state;
        this.country = country;
        this.locationType = "ADDRESS";
    }

    public LocationData(double longitude, double latitude, String address, 
                       String city, String state, String country) {
        this.coordinates = new Point(longitude, latitude);
        this.address = address;
        this.city = city;
        this.state = state;
        this.country = country;
        this.locationType = "ADDRESS";
    }

    // Getters and Setters
    public Point getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Point coordinates) {
        this.coordinates = coordinates;
    }

    public void setCoordinates(double longitude, double latitude) {
        this.coordinates = new Point(longitude, latitude);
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

    public double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public double getLongitude() {
        return coordinates != null ? coordinates.getX() : 0.0;
    }

    public double getLatitude() {
        return coordinates != null ? coordinates.getY() : 0.0;
    }

    @Override
    public String toString() {
        return "LocationData{" +
                "coordinates=" + coordinates +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", country='" + country + '\'' +
                ", locationType='" + locationType + '\'' +
                '}';
    }

    /**
     * Check if this location has valid coordinates
     */
    public boolean hasValidCoordinates() {
        return coordinates != null && 
               coordinates.getX() >= -180 && coordinates.getX() <= 180 &&
               coordinates.getY() >= -90 && coordinates.getY() <= 90;
    }

    /**
     * Get a formatted address string
     */
    public String getFormattedAddress() {
        if (address != null && !address.trim().isEmpty()) {
            return address;
        }
        
        StringBuilder formatted = new StringBuilder();
        if (city != null) formatted.append(city);
        if (state != null) {
            if (formatted.length() > 0) formatted.append(", ");
            formatted.append(state);
        }
        if (country != null) {
            if (formatted.length() > 0) formatted.append(", ");
            formatted.append(country);
        }
        
        return formatted.toString().trim();
    }
}