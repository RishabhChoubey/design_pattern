package com.example.designpatterns.creational.abstractfactory;

import org.springframework.stereotype.Component;

/**
 * Abstract Factory Pattern Implementation
 */

// Abstract Products
interface Database {
    void connect();
    void disconnect();
    String getType();
}

interface Cache {
    void put(String key, String value);
    String get(String key);
    String getType();
}

// MySQL Products
class MySQLDatabase implements Database {
    @Override
    public void connect() {
        System.out.println("Connected to MySQL Database");
    }
    
    @Override
    public void disconnect() {
        System.out.println("Disconnected from MySQL Database");
    }
    
    @Override
    public String getType() {
        return "MySQL";
    }
}

class RedisCache implements Cache {
    private java.util.Map<String, String> cache = new java.util.HashMap<>();
    
    @Override
    public void put(String key, String value) {
        cache.put(key, value);
        System.out.println("Redis Cache: Stored " + key + " = " + value);
    }
    
    @Override
    public String get(String key) {
        String value = cache.get(key);
        System.out.println("Redis Cache: Retrieved " + key + " = " + value);
        return value;
    }
    
    @Override
    public String getType() {
        return "Redis";
    }
}

// PostgreSQL Products
class PostgreSQLDatabase implements Database {
    @Override
    public void connect() {
        System.out.println("Connected to PostgreSQL Database");
    }
    
    @Override
    public void disconnect() {
        System.out.println("Disconnected from PostgreSQL Database");
    }
    
    @Override
    public String getType() {
        return "PostgreSQL";
    }
}

class MemcachedCache implements Cache {
    private java.util.Map<String, String> cache = new java.util.HashMap<>();
    
    @Override
    public void put(String key, String value) {
        cache.put(key, value);
        System.out.println("Memcached Cache: Stored " + key + " = " + value);
    }
    
    @Override
    public String get(String key) {
        String value = cache.get(key);
        System.out.println("Memcached Cache: Retrieved " + key + " = " + value);
        return value;
    }
    
    @Override
    public String getType() {
        return "Memcached";
    }
}

// Abstract Factory
interface InfrastructureFactory {
    Database createDatabase();
    Cache createCache();
    String getEnvironment();
}

// Concrete Factories
@Component("developmentFactory")
class DevelopmentInfrastructureFactory implements InfrastructureFactory {
    @Override
    public Database createDatabase() {
        return new MySQLDatabase();
    }
    
    @Override
    public Cache createCache() {
        return new RedisCache();
    }
    
    @Override
    public String getEnvironment() {
        return "Development";
    }
}

@Component("productionFactory")
class ProductionInfrastructureFactory implements InfrastructureFactory {
    @Override
    public Database createDatabase() {
        return new PostgreSQLDatabase();
    }
    
    @Override
    public Cache createCache() {
        return new MemcachedCache();
    }
    
    @Override
    public String getEnvironment() {
        return "Production";
    }
}

// Factory Provider
@Component
public class InfrastructureProvider {
    private final java.util.Map<String, InfrastructureFactory> factories;
    
    public InfrastructureProvider(java.util.Map<String, InfrastructureFactory> factories) {
        this.factories = factories;
    }
    
    public InfrastructureFactory getFactory(String environment) {
        return switch (environment.toLowerCase()) {
            case "development", "dev" -> factories.get("developmentFactory");
            case "production", "prod" -> factories.get("productionFactory");
            default -> throw new IllegalArgumentException("Unknown environment: " + environment);
        };
    }
    
    public java.util.Map<String, InfrastructureFactory> getAllFactories() {
        return new java.util.HashMap<>(factories);
    }
}