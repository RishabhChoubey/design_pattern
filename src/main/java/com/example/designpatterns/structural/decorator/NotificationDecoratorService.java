package com.example.designpatterns.structural.decorator;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/**
 * Decorator Pattern Implementation
 * Adding features to notification services without modifying original classes
 */

// Base component interface
interface Notification {
    String send(String message, String recipient);
    double getCost();
    String getDetails();
}

// Base notification implementation
@JsonIgnoreProperties(ignoreUnknown = true)
class BasicNotification implements Notification {
    private final String type;
    
    public BasicNotification(String type) {
        this.type = type;
    }
    
    @Override
    public String send(String message, String recipient) {
        String result = "Basic " + type + " sent to " + recipient + ": " + message;
        System.out.println(result);
        return result;
    }
    
    @Override
    public double getCost() {
        return 0.10; // Base cost
    }
    
    @Override
    public String getDetails() {
        return "Basic " + type + " notification";
    }
}

// Base decorator class
abstract class NotificationDecorator implements Notification {
    protected final Notification notification;
    
    public NotificationDecorator(Notification notification) {
        this.notification = notification;
    }
    
    @Override
    public String send(String message, String recipient) {
        return notification.send(message, recipient);
    }
    
    @Override
    public double getCost() {
        return notification.getCost();
    }
    
    @Override
    public String getDetails() {
        return notification.getDetails();
    }
}

// Concrete decorators
class EncryptionDecorator extends NotificationDecorator {
    public EncryptionDecorator(Notification notification) {
        super(notification);
    }
    
    @Override
    public String send(String message, String recipient) {
        String encryptedMessage = encrypt(message);
        String result = super.send(encryptedMessage, recipient);
        return "Encrypted: " + result;
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.05; // Encryption cost
    }
    
    @Override
    public String getDetails() {
        return super.getDetails() + " + Encryption";
    }
    
    private String encrypt(String message) {
        // Simple encryption simulation
        return "[ENCRYPTED:" + message + "]";
    }
}

class CompressionDecorator extends NotificationDecorator {
    public CompressionDecorator(Notification notification) {
        super(notification);
    }
    
    @Override
    public String send(String message, String recipient) {
        String compressedMessage = compress(message);
        String result = super.send(compressedMessage, recipient);
        return "Compressed: " + result;
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.02; // Compression cost
    }
    
    @Override
    public String getDetails() {
        return super.getDetails() + " + Compression";
    }
    
    private String compress(String message) {
        // Simple compression simulation
        return "[COMPRESSED:" + message.length() + "bytes]";
    }
}

class PriorityDecorator extends NotificationDecorator {
    private final String priority;
    
    public PriorityDecorator(Notification notification, String priority) {
        super(notification);
        this.priority = priority;
    }
    
    @Override
    public String send(String message, String recipient) {
        String priorityMessage = "[" + priority.toUpperCase() + "] " + message;
        String result = super.send(priorityMessage, recipient);
        return "Priority " + priority + ": " + result;
    }
    
    @Override
    public double getCost() {
        double priorityCost = switch (priority.toLowerCase()) {
            case "high" -> 0.20;
            case "medium" -> 0.10;
            case "low" -> 0.05;
            default -> 0.05;
        };
        return super.getCost() + priorityCost;
    }
    
    @Override
    public String getDetails() {
        return super.getDetails() + " + Priority(" + priority + ")";
    }
}

class DeliveryConfirmationDecorator extends NotificationDecorator {
    public DeliveryConfirmationDecorator(Notification notification) {
        super(notification);
    }
    
    @Override
    public String send(String message, String recipient) {
        String result = super.send(message, recipient);
        String confirmation = generateConfirmation();
        return result + " | " + confirmation;
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.08; // Delivery confirmation cost
    }
    
    @Override
    public String getDetails() {
        return super.getDetails() + " + Delivery Confirmation";
    }
    
    private String generateConfirmation() {
        return "Delivery confirmed at " + LocalDateTime.now();
    }
}

class RetryDecorator extends NotificationDecorator {
    private final int maxRetries;
    
    public RetryDecorator(Notification notification, int maxRetries) {
        super(notification);
        this.maxRetries = maxRetries;
    }
    
    @Override
    public String send(String message, String recipient) {
        String result = super.send(message, recipient);
        return "Retry-enabled(" + maxRetries + "): " + result;
    }
    
    @Override
    public double getCost() {
        return super.getCost() + (maxRetries * 0.03);
    }
    
    @Override
    public String getDetails() {
        return super.getDetails() + " + Retry(max:" + maxRetries + ")";
    }
}

// Service to demonstrate decorator pattern
@Component
public class NotificationDecoratorService {
    
    public Notification createBasicEmailNotification() {
        return new BasicNotification("Email");
    }
    
    public Notification createBasicSMSNotification() {
        return new BasicNotification("SMS");
    }
    
    public Notification createEncryptedNotification(Notification base) {
        return new EncryptionDecorator(base);
    }
    
    public Notification createCompressedNotification(Notification base) {
        return new CompressionDecorator(base);
    }
    
    public Notification createPriorityNotification(Notification base, String priority) {
        return new PriorityDecorator(base, priority);
    }
    
    public Notification createConfirmedNotification(Notification base) {
        return new DeliveryConfirmationDecorator(base);
    }
    
    public Notification createRetryNotification(Notification base, int maxRetries) {
        return new RetryDecorator(base, maxRetries);
    }
    
    public Notification createFullyDecoratedNotification() {
        // Create a notification with all decorators
        Notification notification = new BasicNotification("Email");
        notification = new EncryptionDecorator(notification);
        notification = new CompressionDecorator(notification);
        notification = new PriorityDecorator(notification, "high");
        notification = new DeliveryConfirmationDecorator(notification);
        notification = new RetryDecorator(notification, 3);
        
        return notification;
    }
    
    public String sendNotification(Notification notification, String message, String recipient) {
        System.out.println("=== Notification Details ===");
        System.out.println("Type: " + notification.getDetails());
        System.out.println("Cost: $" + String.format("%.2f", notification.getCost()));
        System.out.println("=== Sending ===");
        
        return notification.send(message, recipient);
    }
}