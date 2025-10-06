package com.example.designpatterns.spring.di;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Dependency Injection Pattern Implementation
 * Demonstrating various DI techniques in Spring
 */

// Repository interface and implementations
interface UserRepository {
    void save(User user);
    User findById(String id);
    List<User> findAll();
    void delete(String id);
    String getRepositoryType();
}

@Component("databaseUserRepository")
class DatabaseUserRepository implements UserRepository {
    private final List<User> users = new ArrayList<>();
    
    @PostConstruct
    public void init() {
        System.out.println("DatabaseUserRepository initialized");
        // Add sample data
        users.add(new User("1", "John Doe", "john@example.com"));
        users.add(new User("2", "Jane Smith", "jane@example.com"));
    }
    
    @PreDestroy
    public void cleanup() {
        System.out.println("DatabaseUserRepository cleanup");
    }
    
    @Override
    public void save(User user) {
        users.removeIf(u -> u.getId().equals(user.getId()));
        users.add(user);
        System.out.println("Saved user to database: " + user);
    }
    
    @Override
    public User findById(String id) {
        return users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }
    
    @Override
    public void delete(String id) {
        users.removeIf(u -> u.getId().equals(id));
        System.out.println("Deleted user from database: " + id);
    }
    
    @Override
    public String getRepositoryType() {
        return "Database Repository";
    }
}

@Component("fileUserRepository")
class FileUserRepository implements UserRepository {
    private final List<User> users = new ArrayList<>();
    
    @PostConstruct
    public void init() {
        System.out.println("FileUserRepository initialized");
        // Add sample data
        users.add(new User("f1", "Alice Johnson", "alice@example.com"));
        users.add(new User("f2", "Bob Wilson", "bob@example.com"));
    }
    
    @Override
    public void save(User user) {
        users.removeIf(u -> u.getId().equals(user.getId()));
        users.add(user);
        System.out.println("Saved user to file: " + user);
    }
    
    @Override
    public User findById(String id) {
        return users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }
    
    @Override
    public void delete(String id) {
        users.removeIf(u -> u.getId().equals(id));
        System.out.println("Deleted user from file: " + id);
    }
    
    @Override
    public String getRepositoryType() {
        return "File Repository";
    }
}

@Component("memoryUserRepository")
@Primary  // This will be the default choice when no qualifier is specified
class MemoryUserRepository implements UserRepository {
    private final List<User> users = new ArrayList<>();
    
    @PostConstruct
    public void init() {
        System.out.println("MemoryUserRepository initialized (Primary)");
        // Add sample data
        users.add(new User("m1", "Charlie Brown", "charlie@example.com"));
        users.add(new User("m2", "Diana Prince", "diana@example.com"));
    }
    
    @Override
    public void save(User user) {
        users.removeIf(u -> u.getId().equals(user.getId()));
        users.add(user);
        System.out.println("Saved user to memory: " + user);
    }
    
    @Override
    public User findById(String id) {
        return users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }
    
    @Override
    public void delete(String id) {
        users.removeIf(u -> u.getId().equals(id));
        System.out.println("Deleted user from memory: " + id);
    }
    
    @Override
    public String getRepositoryType() {
        return "Memory Repository (Primary)";
    }
}

// User model
@JsonIgnoreProperties(ignoreUnknown = true)
class User {
    private String id;
    private String name;
    private String email;
    private LocalDateTime createdAt;
    
    public User() {
        this.createdAt = LocalDateTime.now();
    }
    
    public User(String id, String name, String email) {
        this();
        this.id = id;
        this.name = name;
        this.email = email;
    }
    
    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    @Override
    public String toString() {
        return "User{id='" + id + "', name='" + name + "', email='" + email + "'}";
    }
}

// Service interfaces and implementations
interface NotificationService {
    void sendNotification(String message, String recipient);
    String getServiceType();
}

@Component("emailNotificationService")
class EmailNotificationService implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("📧 Sending email to " + recipient + ": " + message);
    }
    
    @Override
    public String getServiceType() {
        return "Email Notification Service";
    }
}

@Component("smsNotificationService")
class SMSNotificationService implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.println("📱 Sending SMS to " + recipient + ": " + message);
    }
    
    @Override
    public String getServiceType() {
        return "SMS Notification Service";
    }
}

// Different DI injection techniques
@Service
class UserService {
    
    // 1. Constructor Injection (Recommended)
    private final UserRepository userRepository;
    private final NotificationService primaryNotificationService;
    
    // Constructor injection with @Qualifier
    @Autowired
    public UserService(@Qualifier("databaseUserRepository") UserRepository userRepository,
                      @Qualifier("emailNotificationService") NotificationService notificationService) {
        this.userRepository = userRepository;
        this.primaryNotificationService = notificationService;
        System.out.println("UserService created with constructor injection");
    }
    
    // 2. Field Injection (using @Qualifier)
    @Autowired
    @Qualifier("smsNotificationService")
    private NotificationService secondaryNotificationService;
    
    // 3. Setter Injection
    private NotificationService backupNotificationService;
    
    @Autowired
    @Qualifier("emailNotificationService")
    public void setBackupNotificationService(NotificationService backupNotificationService) {
        this.backupNotificationService = backupNotificationService;
        System.out.println("Backup notification service set via setter injection");
    }
    
    public User createUser(String id, String name, String email) {
        User user = new User(id, name, email);
        userRepository.save(user);
        
        // Use primary notification service
        primaryNotificationService.sendNotification(
            "Welcome " + name + "! Your account has been created.", 
            email
        );
        
        return user;
    }
    
    public User getUserById(String id) {
        return userRepository.findById(id);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public void deleteUser(String id) {
        User user = userRepository.findById(id);
        if (user != null) {
            userRepository.delete(id);
            
            // Use secondary notification service
            secondaryNotificationService.sendNotification(
                "Your account has been deleted.", 
                user.getEmail()
            );
        }
    }
    
    public void sendBackupNotification(String message, String recipient) {
        backupNotificationService.sendNotification(message, recipient);
    }
    
    public String getRepositoryInfo() {
        return userRepository.getRepositoryType();
    }
    
    public String getPrimaryNotificationInfo() {
        return primaryNotificationService.getServiceType();
    }
    
    public String getSecondaryNotificationInfo() {
        return secondaryNotificationService.getServiceType();
    }
}

// Service that uses @Primary annotation
@Service
class UserManagementService {
    
    // This will inject the @Primary repository (MemoryUserRepository)
    private final UserRepository userRepository;
    
    @Autowired
    public UserManagementService(UserRepository userRepository) {
        this.userRepository = userRepository;
        System.out.println("UserManagementService created with primary repository: " + 
                         userRepository.getClass().getSimpleName());
    }
    
    public String getRepositoryType() {
        return userRepository.getRepositoryType();
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}

// Multiple repositories injection
@Service
class UserSyncService {
    
    // Inject all implementations of UserRepository
    private final List<UserRepository> allRepositories;
    
    @Autowired
    public UserSyncService(List<UserRepository> allRepositories) {
        this.allRepositories = allRepositories;
        System.out.println("UserSyncService created with " + allRepositories.size() + " repositories");
    }
    
    public void syncUser(User user) {
        System.out.println("Syncing user across all repositories: " + user);
        for (UserRepository repository : allRepositories) {
            repository.save(user);
        }
    }
    
    public List<String> getRepositoryTypes() {
        return allRepositories.stream()
                .map(UserRepository::getRepositoryType)
                .toList();
    }
    
    public int getRepositoryCount() {
        return allRepositories.size();
    }
}

// Configuration class for additional beans
@Configuration
class UserServiceConfiguration {
    
    // Bean definition method
    @Bean
    @Qualifier("customUserRepository")
    @Scope("prototype") // New instance each time
    public UserRepository customUserRepository() {
        return new UserRepository() {
            private final List<User> users = new ArrayList<>();
            
            @Override
            public void save(User user) {
                users.add(user);
                System.out.println("Saved to custom repository: " + user);
            }
            
            @Override
            public User findById(String id) {
                return users.stream()
                        .filter(u -> u.getId().equals(id))
                        .findFirst()
                        .orElse(null);
            }
            
            @Override
            public List<User> findAll() {
                return new ArrayList<>(users);
            }
            
            @Override
            public void delete(String id) {
                users.removeIf(u -> u.getId().equals(id));
            }
            
            @Override
            public String getRepositoryType() {
                return "Custom Bean Repository";
            }
        };
    }
    
    @Bean("advancedNotificationService")
    public NotificationService advancedNotificationService() {
        return new NotificationService() {
            @Override
            public void sendNotification(String message, String recipient) {
                System.out.println("🚀 Advanced notification to " + recipient + ": " + message);
            }
            
            @Override
            public String getServiceType() {
                return "Advanced Bean Notification Service";
            }
        };
    }
}

// Service demonstrating various injection scenarios
@Component
public class DependencyInjectionDemoService {
    
    private final UserService userService;
    private final UserManagementService userManagementService;
    private final UserSyncService userSyncService;
    
    // Inject custom bean
    @Autowired
    @Qualifier("customUserRepository")
    private UserRepository customRepository;
    
    @Autowired
    @Qualifier("advancedNotificationService")
    private NotificationService advancedNotificationService;
    
    @Autowired
    public DependencyInjectionDemoService(UserService userService,
                                        UserManagementService userManagementService,
                                        UserSyncService userSyncService) {
        this.userService = userService;
        this.userManagementService = userManagementService;
        this.userSyncService = userSyncService;
    }
    
    public void demonstrateDependencyInjection() {
        System.out.println("\n🔧 === DEPENDENCY INJECTION PATTERN DEMO ===");
        
        // Show repository types being used
        System.out.println("\n--- Repository Information ---");
        System.out.println("UserService repository: " + userService.getRepositoryInfo());
        System.out.println("UserManagementService repository: " + userManagementService.getRepositoryType());
        System.out.println("UserSyncService repositories: " + userSyncService.getRepositoryTypes());
        System.out.println("Custom repository: " + customRepository.getRepositoryType());
        
        // Show notification services
        System.out.println("\n--- Notification Services ---");
        System.out.println("Primary: " + userService.getPrimaryNotificationInfo());
        System.out.println("Secondary: " + userService.getSecondaryNotificationInfo());
        System.out.println("Advanced: " + advancedNotificationService.getServiceType());
        
        // Demonstrate different injection types
        System.out.println("\n--- Creating Users ---");
        
        // Constructor injection in action
        User user1 = userService.createUser("di1", "DI User 1", "di1@example.com");
        
        // Primary repository usage
        System.out.println("\n--- Primary Repository Users ---");
        userManagementService.getAllUsers().forEach(System.out::println);
        
        // Multiple repositories usage
        System.out.println("\n--- Syncing User ---");
        User syncUser = new User("sync1", "Sync User", "sync@example.com");
        userSyncService.syncUser(syncUser);
        
        // Custom bean usage
        System.out.println("\n--- Custom Repository ---");
        customRepository.save(new User("custom1", "Custom User", "custom@example.com"));
        System.out.println("Custom repository users: " + customRepository.findAll());
        
        // Advanced notification
        System.out.println("\n--- Advanced Notification ---");
        advancedNotificationService.sendNotification("DI Demo completed!", "admin@example.com");
        
        // Setter injection in action
        System.out.println("\n--- Backup Notification ---");
        userService.sendBackupNotification("Backup message", "backup@example.com");
        
        // Show all users from different repositories
        System.out.println("\n--- All Repository Data ---");
        System.out.println("Database Repository Users:");
        userService.getAllUsers().forEach(u -> System.out.println("  " + u));
        
        System.out.println("Memory Repository Users (Primary):");
        userManagementService.getAllUsers().forEach(u -> System.out.println("  " + u));
        
        System.out.println("\n--- Repository Count ---");
        System.out.println("Total repositories in sync service: " + userSyncService.getRepositoryCount());
        
        System.out.println("\n🔧 === DEMO COMPLETED ===");
    }
}