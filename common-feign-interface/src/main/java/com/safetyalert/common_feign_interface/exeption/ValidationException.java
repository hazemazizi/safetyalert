package com.safetyalert.common_feign_interface.exeption;

public class ValidationException extends SafetyAlertException {
    
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR");
    }
    
    public ValidationException(String field, String message) {
        super(String.format("Validation failed for %s: %s", field, message), 
              "VALIDATION_ERROR");
    }
}