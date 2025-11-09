package com.safetyalert.common_feign_interface.exeption;

public class SafetyAlertException extends RuntimeException {
    
    private final String errorCode;
    
    public SafetyAlertException(String message) {
        super(message);
        this.errorCode = "SAFETY_ALERT_ERROR";
    }
    
    public SafetyAlertException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public SafetyAlertException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "SAFETY_ALERT_ERROR";
    }
    
    public SafetyAlertException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}