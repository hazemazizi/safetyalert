package com.safetyalert.common_feign_interface.enums;

public class CommonEnums {
    
    public enum Status {
        ACTIVE, INACTIVE, PENDING, SUSPENDED, DELETED
    }
    
    public enum Priority {
        LOW(1), MEDIUM(2), HIGH(3), CRITICAL(4), URGENT(5);
        
        private final int level;
        
        Priority(int level) {
            this.level = level;
        }
        
        public int getLevel() {
            return level;
        }
    }
    
    public enum AlertCategory {
        FIRE, MEDICAL, SECURITY, ENVIRONMENTAL, INFRASTRUCTURE, TRANSPORTATION, PUBLIC_HEALTH, WEATHER, OTHER
    }
    
    public enum ResponseStatus {
        PENDING, ACKNOWLEDGED, IN_PROGRESS, COMPLETED, CANCELLED, ESCALATED
    }
    
    public enum LocationType {
        ADDRESS, COORDINATES, LANDMARK, BUILDING, VEHICLE, UNKNOWN
    }
}