package com.example.designpatterns.creational.prototype;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * Prototype Pattern Implementation
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public class ConfigurationTemplate implements Cloneable {
    private String id;
    private String name;
    private String environment;
    private Map<String, String> properties;
    private LocalDateTime createdAt;
    private LocalDateTime lastModified;
    
    public ConfigurationTemplate() {
        this.id = UUID.randomUUID().toString();
        this.properties = new HashMap<>();
        this.createdAt = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
    }
    
    // Copy constructor
    public ConfigurationTemplate(ConfigurationTemplate other) {
        this.id = UUID.randomUUID().toString(); // New ID for clone
        this.name = other.name;
        this.environment = other.environment;
        this.properties = new HashMap<>(other.properties); // Deep copy
        this.createdAt = other.createdAt;
        this.lastModified = LocalDateTime.now();
    }
    
    @Override
    public ConfigurationTemplate clone() {
        try {
            ConfigurationTemplate cloned = (ConfigurationTemplate) super.clone();
            cloned.id = UUID.randomUUID().toString(); // New ID for clone
            cloned.properties = new HashMap<>(this.properties); // Deep copy of map
            cloned.lastModified = LocalDateTime.now();
            return cloned;
        } catch (CloneNotSupportedException e) {
            return new ConfigurationTemplate(this);
        }
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { 
        this.name = name;
        this.lastModified = LocalDateTime.now();
    }
    
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { 
        this.environment = environment;
        this.lastModified = LocalDateTime.now();
    }
    
    public Map<String, String> getProperties() { return properties; }
    public void setProperties(Map<String, String> properties) { 
        this.properties = properties;
        this.lastModified = LocalDateTime.now();
    }
    
    public void addProperty(String key, String value) {
        this.properties.put(key, value);
        this.lastModified = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModified() { return lastModified; }
    
    @Override
    public String toString() {
        return "ConfigurationTemplate{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", environment='" + environment + '\'' +
                ", properties=" + properties +
                ", createdAt=" + createdAt +
                ", lastModified=" + lastModified +
                '}';
    }
}

@Component
public class ConfigurationPrototypeManager {
    private final Map<String, ConfigurationTemplate> prototypes;
    
    public ConfigurationPrototypeManager() {
        this.prototypes = new HashMap<>();
        initializePrototypes();
    }
    
    private void initializePrototypes() {
        // Development prototype
        ConfigurationTemplate devTemplate = new ConfigurationTemplate();
        devTemplate.setName("Development Template");
        devTemplate.setEnvironment("development");
        devTemplate.addProperty("database.url", "jdbc:h2:mem:devdb");
        devTemplate.addProperty("logging.level", "DEBUG");
        devTemplate.addProperty("cache.enabled", "false");
        devTemplate.addProperty("mail.enabled", "false");
        prototypes.put("development", devTemplate);
        
        // Production prototype
        ConfigurationTemplate prodTemplate = new ConfigurationTemplate();
        prodTemplate.setName("Production Template");
        prodTemplate.setEnvironment("production");
        prodTemplate.addProperty("database.url", "jdbc:postgresql://prod-db:5432/app");
        prodTemplate.addProperty("logging.level", "INFO");
        prodTemplate.addProperty("cache.enabled", "true");
        prodTemplate.addProperty("mail.enabled", "true");
        prototypes.put("production", prodTemplate);
        
        // Testing prototype
        ConfigurationTemplate testTemplate = new ConfigurationTemplate();
        testTemplate.setName("Testing Template");
        testTemplate.setEnvironment("testing");
        testTemplate.addProperty("database.url", "jdbc:h2:mem:testdb");
        testTemplate.addProperty("logging.level", "WARN");
        testTemplate.addProperty("cache.enabled", "false");
        testTemplate.addProperty("mail.enabled", "false");
        testTemplate.addProperty("test.data.enabled", "true");
        prototypes.put("testing", testTemplate);
    }
    
    public ConfigurationTemplate createConfiguration(String environment) {
        ConfigurationTemplate prototype = prototypes.get(environment.toLowerCase());
        if (prototype == null) {
            throw new IllegalArgumentException("Unknown environment: " + environment);
        }
        
        ConfigurationTemplate cloned = prototype.clone();
        System.out.println("Created new configuration from " + environment + " prototype");
        return cloned;
    }
    
    public ConfigurationTemplate createCustomConfiguration(String baseEnvironment, 
                                                         String customName, 
                                                         Map<String, String> customProperties) {
        ConfigurationTemplate base = createConfiguration(baseEnvironment);
        base.setName(customName);
        
        if (customProperties != null) {
            customProperties.forEach(base::addProperty);
        }
        
        return base;
    }
    
    public Map<String, ConfigurationTemplate> getAllPrototypes() {
        Map<String, ConfigurationTemplate> result = new HashMap<>();
        prototypes.forEach((key, value) -> result.put(key, value.clone()));
        return result;
    }
    
    public void registerPrototype(String name, ConfigurationTemplate template) {
        prototypes.put(name.toLowerCase(), template.clone());
        System.out.println("Registered new prototype: " + name);
    }
}