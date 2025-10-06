package com.example.designpatterns.creational.singleton;

import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Singleton Pattern Implementation
 * Spring naturally supports Singleton through @Component with default scope
 */
@Component
public class DatabaseConnectionManager {
    private static final AtomicLong connectionCount = new AtomicLong(0);
    private final long instanceId;
    
    public DatabaseConnectionManager() {
        this.instanceId = connectionCount.incrementAndGet();
        System.out.println("DatabaseConnectionManager instance created with ID: " + instanceId);
    }
    
    public String getConnection() {
        return "Database connection from instance: " + instanceId;
    }
    
    public long getInstanceId() {
        return instanceId;
    }
    
    public void closeConnection() {
        System.out.println("Connection closed for instance: " + instanceId);
    }
}

/**
 * Traditional Singleton implementation (not Spring-managed)
 */
class TraditionalSingleton {
    private static volatile TraditionalSingleton instance;
    private static final Object lock = new Object();
    
    private TraditionalSingleton() {
        System.out.println("Traditional Singleton instance created");
    }
    
    public static TraditionalSingleton getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new TraditionalSingleton();
                }
            }
        }
        return instance;
    }
    
    public String getData() {
        return "Data from Traditional Singleton";
    }
}