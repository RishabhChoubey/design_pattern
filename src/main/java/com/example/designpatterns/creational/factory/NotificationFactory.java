package com.example.designpatterns.creational.factory;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.HashMap;

/**
 * Factory Pattern Implementation
 */

// Product interface
interface NotificationService {
    void sendNotification(String message, String recipient);
    String getType();
}

// Concrete Products
@Component("emailNotification")
class EmailNotificationService implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("EMAIL: Sending to " + recipient + " - " + message);
    }
    
    @Override
    public String getType() {
        return "EMAIL";
    }
}

@Component("smsNotification")
class SMSNotificationService implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("SMS: Sending to " + recipient + " - " + message);
    }
    
    @Override
    public String getType() {
        return "SMS";
    }
}

@Component("pushNotification")
class PushNotificationService implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("PUSH: Sending to " + recipient + " - " + message);
    }
    
    @Override
    public String getType() {
        return "PUSH";
    }
}

// Factory
@Component
public class NotificationFactory {
    private final Map<String, NotificationService> notificationServices;
    
    public NotificationFactory(Map<String, NotificationService> notificationServices) {
        this.notificationServices = notificationServices;
    }
    
    public NotificationService createNotificationService(String type) {
        return switch (type.toUpperCase()) {
            case "EMAIL" -> notificationServices.get("emailNotification");
            case "SMS" -> notificationServices.get("smsNotification");
            case "PUSH" -> notificationServices.get("pushNotification");
            default -> throw new IllegalArgumentException("Unknown notification type: " + type);
        };
    }
    
    public Map<String, NotificationService> getAllServices() {
        return new HashMap<>(notificationServices);
    }
}