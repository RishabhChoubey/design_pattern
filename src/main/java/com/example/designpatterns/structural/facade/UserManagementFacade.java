package com.example.designpatterns.structural.facade;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/**
 * Facade Pattern Implementation
 * Simplifying complex subsystem operations with a unified interface
 */

// Complex subsystem classes
class DatabaseService {
    public boolean saveUser(String userData) {
        System.out.println("DatabaseService: Saving user data - " + userData);
        // Simulate database operation
        return userData != null && !userData.isEmpty();
    }
    
    public String getUserById(String userId) {
        System.out.println("DatabaseService: Retrieving user - " + userId);
        return "UserData for " + userId;
    }
    
    public boolean deleteUser(String userId) {
        System.out.println("DatabaseService: Deleting user - " + userId);
        return userId != null && !userId.isEmpty();
    }
}

class EmailService {
    public boolean sendWelcomeEmail(String email, String name) {
        System.out.println("EmailService: Sending welcome email to " + email + " for " + name);
        return email != null && email.contains("@");
    }
    
    public boolean sendPasswordResetEmail(String email) {
        System.out.println("EmailService: Sending password reset email to " + email);
        return email != null && email.contains("@");
    }
    
    public boolean sendAccountDeletedEmail(String email) {
        System.out.println("EmailService: Sending account deletion confirmation to " + email);
        return email != null && email.contains("@");
    }
}

class LoggingService {
    public void logUserRegistration(String userId, String email) {
        System.out.println("LoggingService: User registered - ID: " + userId + ", Email: " + email);
    }
    
    public void logUserLogin(String userId) {
        System.out.println("LoggingService: User logged in - ID: " + userId);
    }
    
    public void logUserDeletion(String userId) {
        System.out.println("LoggingService: User deleted - ID: " + userId);
    }
}

class ValidationService {
    public boolean validateEmail(String email) {
        boolean valid = email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
        System.out.println("ValidationService: Email validation - " + email + " is " + (valid ? "valid" : "invalid"));
        return valid;
    }
    
    public boolean validatePassword(String password) {
        boolean valid = password != null && password.length() >= 8;
        System.out.println("ValidationService: Password validation - " + (valid ? "valid" : "invalid"));
        return valid;
    }
    
    public boolean validateUserData(String name, String email) {
        boolean valid = name != null && !name.trim().isEmpty() && validateEmail(email);
        System.out.println("ValidationService: User data validation - " + (valid ? "valid" : "invalid"));
        return valid;
    }
}

class CacheService {
    private final java.util.Map<String, String> cache = new java.util.HashMap<>();
    
    public void cacheUser(String userId, String userData) {
        cache.put(userId, userData);
        System.out.println("CacheService: Cached user data for " + userId);
    }
    
    public String getCachedUser(String userId) {
        String data = cache.get(userId);
        System.out.println("CacheService: Retrieved cached data for " + userId + " - " + (data != null ? "found" : "not found"));
        return data;
    }
    
    public void removeCachedUser(String userId) {
        cache.remove(userId);
        System.out.println("CacheService: Removed cached data for " + userId);
    }
}

// Result classes
@JsonIgnoreProperties(ignoreUnknown = true)
class UserRegistrationResult {
    private boolean success;
    private String userId;
    private String message;
    private LocalDateTime timestamp;
    
    public UserRegistrationResult(boolean success, String userId, String message) {
        this.success = success;
        this.userId = userId;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getUserId() { return userId; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "UserRegistrationResult{" +
                "success=" + success +
                ", userId='" + userId + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class UserOperationResult {
    private boolean success;
    private String data;
    private String message;
    
    public UserOperationResult(boolean success, String data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getData() { return data; }
    public String getMessage() { return message; }
    
    @Override
    public String toString() {
        return "UserOperationResult{" +
                "success=" + success +
                ", data='" + data + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}

// Facade class that simplifies complex operations
@Component
public class UserManagementFacade {
    private final DatabaseService databaseService;
    private final EmailService emailService;
    private final LoggingService loggingService;
    private final ValidationService validationService;
    private final CacheService cacheService;
    
    public UserManagementFacade() {
        this.databaseService = new DatabaseService();
        this.emailService = new EmailService();
        this.loggingService = new LoggingService();
        this.validationService = new ValidationService();
        this.cacheService = new CacheService();
    }
    
    /**
     * Simplified user registration - handles all complex operations internally
     */
    public UserRegistrationResult registerUser(String name, String email, String password) {
        System.out.println("=== Starting User Registration Process ===");
        
        // Step 1: Validate input data
        if (!validationService.validateUserData(name, email)) {
            return new UserRegistrationResult(false, null, "Invalid user data");
        }
        
        if (!validationService.validatePassword(password)) {
            return new UserRegistrationResult(false, null, "Invalid password");
        }
        
        // Step 2: Create user data
        String userId = "USER_" + System.currentTimeMillis();
        String userData = "Name: " + name + ", Email: " + email;
        
        // Step 3: Save to database
        if (!databaseService.saveUser(userData)) {
            return new UserRegistrationResult(false, null, "Failed to save user to database");
        }
        
        // Step 4: Send welcome email
        if (!emailService.sendWelcomeEmail(email, name)) {
            // Log warning but don't fail registration
            System.out.println("Warning: Failed to send welcome email");
        }
        
        // Step 5: Cache user data
        cacheService.cacheUser(userId, userData);
        
        // Step 6: Log the registration
        loggingService.logUserRegistration(userId, email);
        
        System.out.println("=== User Registration Completed Successfully ===");
        return new UserRegistrationResult(true, userId, "User registered successfully");
    }
    
    /**
     * Simplified user retrieval
     */
    public UserOperationResult getUser(String userId) {
        System.out.println("=== Retrieving User ===");
        
        // Step 1: Try cache first
        String cachedData = cacheService.getCachedUser(userId);
        if (cachedData != null) {
            return new UserOperationResult(true, cachedData, "User retrieved from cache");
        }
        
        // Step 2: Get from database
        String userData = databaseService.getUserById(userId);
        if (userData != null) {
            // Step 3: Update cache
            cacheService.cacheUser(userId, userData);
            return new UserOperationResult(true, userData, "User retrieved from database");
        }
        
        return new UserOperationResult(false, null, "User not found");
    }
    
    /**
     * Simplified user deletion
     */
    public UserOperationResult deleteUser(String userId) {
        System.out.println("=== Starting User Deletion Process ===");
        
        // Step 1: Get user data for email
        String userData = databaseService.getUserById(userId);
        if (userData == null) {
            return new UserOperationResult(false, null, "User not found");
        }
        
        // Extract email (simplified extraction)
        String email = extractEmailFromUserData(userData);
        
        // Step 2: Delete from database
        if (!databaseService.deleteUser(userId)) {
            return new UserOperationResult(false, null, "Failed to delete user from database");
        }
        
        // Step 3: Remove from cache
        cacheService.removeCachedUser(userId);
        
        // Step 4: Send deletion confirmation email
        if (email != null && !emailService.sendAccountDeletedEmail(email)) {
            System.out.println("Warning: Failed to send deletion confirmation email");
        }
        
        // Step 5: Log the deletion
        loggingService.logUserDeletion(userId);
        
        System.out.println("=== User Deletion Completed Successfully ===");
        return new UserOperationResult(true, null, "User deleted successfully");
    }
    
    /**
     * Simplified password reset
     */
    public UserOperationResult resetPassword(String email) {
        System.out.println("=== Password Reset Process ===");
        
        // Step 1: Validate email
        if (!validationService.validateEmail(email)) {
            return new UserOperationResult(false, null, "Invalid email format");
        }
        
        // Step 2: Send reset email
        if (!emailService.sendPasswordResetEmail(email)) {
            return new UserOperationResult(false, null, "Failed to send password reset email");
        }
        
        return new UserOperationResult(true, null, "Password reset email sent successfully");
    }
    
    private String extractEmailFromUserData(String userData) {
        // Simplified email extraction from user data string
        if (userData != null && userData.contains("Email: ")) {
            try {
                return userData.substring(userData.indexOf("Email: ") + 7);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}