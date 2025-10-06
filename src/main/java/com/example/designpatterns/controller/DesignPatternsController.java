package com.example.designpatterns.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Import all the pattern services
import com.example.designpatterns.creational.singleton.DatabaseConnectionManager;
import com.example.designpatterns.creational.factory.NotificationFactory;
import com.example.designpatterns.creational.abstractfactory.InfrastructureProvider;
import com.example.designpatterns.creational.builder.RestAPIRequest;
import com.example.designpatterns.creational.prototype.ConfigurationPrototypeManager;

import com.example.designpatterns.structural.adapter.PaymentService;
import com.example.designpatterns.structural.decorator.NotificationDecoratorService;
import com.example.designpatterns.structural.facade.UserManagementFacade;
import com.example.designpatterns.structural.proxy.DocumentProxyService;
import com.example.designpatterns.structural.composite.FileSystemService;

import com.example.designpatterns.behavioral.observer.StockObserverService;
import com.example.designpatterns.behavioral.strategy.PricingStrategyService;
import com.example.designpatterns.behavioral.command.TextEditorCommandService;
import com.example.designpatterns.behavioral.templatemethod.DataProcessingTemplateService;
import com.example.designpatterns.behavioral.chainofresponsibility.SupportChainService;

import com.example.designpatterns.spring.mvc.ProductService;
import com.example.designpatterns.spring.mvc.Product;
import com.example.designpatterns.spring.di.DependencyInjectionExample;
import com.example.designpatterns.spring.aop.AOPDemoService;
import com.example.designpatterns.spring.repository.RepositoryPatternDemoService;

/**
 * Comprehensive REST Controllers demonstrating all design patterns
 * These controllers provide API endpoints to test and demonstrate each pattern
 */

// Creational Patterns Controller
@RestController
@RequestMapping("/api/creational")
@CrossOrigin(origins = "*")
class CreationalPatternsController {
    
    @Autowired
    private DatabaseConnectionManager dbManager;
    
    @Autowired
    private NotificationFactory notificationFactory;
    
    @Autowired
    private InfrastructureProvider infrastructureProvider;
    
    @Autowired
    private ConfigurationPrototypeManager prototypeManager;
    
    @GetMapping("/singleton/connection")
    public ResponseEntity<Map<String, Object>> testSingletonPattern() {
        try {
            String status = dbManager.getConnectionStatus();
            dbManager.executeQuery("SELECT COUNT(*) FROM users");
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Singleton",
                "description", "Database connection manager ensuring single instance",
                "status", status,
                "instanceId", dbManager.hashCode(),
                "message", "Same instance will be returned on every call"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/factory/notification")
    public ResponseEntity<Map<String, Object>> testFactoryPattern(
            @RequestParam String type,
            @RequestParam String message) {
        try {
            String result = notificationFactory.sendNotification(type, message);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Factory",
                "description", "Creates different notification types without exposing creation logic",
                "notificationType", type,
                "message", message,
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid notification type. Use: email, sms, push"));
        }
    }
    
    @GetMapping("/abstract-factory/infrastructure")
    public ResponseEntity<Map<String, Object>> testAbstractFactoryPattern(
            @RequestParam(defaultValue = "development") String environment) {
        try {
            Map<String, String> infrastructure = infrastructureProvider.getInfrastructureDetails(environment);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Abstract Factory",
                "description", "Creates families of related objects for different environments",
                "environment", environment,
                "infrastructure", infrastructure
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid environment. Use: development, staging, production"));
        }
    }
    
    @PostMapping("/builder/api-request")
    public ResponseEntity<Map<String, Object>> testBuilderPattern(
            @RequestParam String endpoint,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) String body) {
        try {
            RestAPIRequest.Builder builder = new RestAPIRequest.Builder(endpoint);
            
            if (method != null) builder.method(method);
            if (body != null) builder.body(body);
            
            RestAPIRequest request = builder
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer token123")
                .timeout(30000)
                .build();
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Builder",
                "description", "Constructs complex objects step by step with fluent interface",
                "request", Map.of(
                    "endpoint", request.getEndpoint(),
                    "method", request.getMethod(),
                    "headers", request.getHeaders(),
                    "body", request.getBody(),
                    "timeout", request.getTimeout()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/prototype/configuration")
    public ResponseEntity<Map<String, Object>> testPrototypePattern(
            @RequestParam String configType) {
        try {
            Object config = prototypeManager.createConfiguration(configType);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Prototype",
                "description", "Creates objects by cloning existing prototypes",
                "configType", configType,
                "config", config.toString(),
                "message", "Configuration created by cloning prototype"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid config type. Use: database, cache, messaging"));
        }
    }
}

// Structural Patterns Controller
@RestController
@RequestMapping("/api/structural")
@CrossOrigin(origins = "*")
class StructuralPatternsController {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private NotificationDecoratorService decoratorService;
    
    @Autowired
    private UserManagementFacade userFacade;
    
    @Autowired
    private DocumentProxyService documentProxy;
    
    @Autowired
    private FileSystemService fileSystemService;
    
    @PostMapping("/adapter/payment")
    public ResponseEntity<Map<String, Object>> testAdapterPattern(
            @RequestParam String provider,
            @RequestParam Double amount) {
        try {
            String result = paymentService.processPayment(provider, amount);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Adapter",
                "description", "Allows incompatible interfaces to work together",
                "provider", provider,
                "amount", amount,
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid provider. Use: stripe, paypal, square"));
        }
    }
    
    @PostMapping("/decorator/notification")
    public ResponseEntity<Map<String, Object>> testDecoratorPattern(
            @RequestParam String message,
            @RequestParam(required = false, defaultValue = "false") boolean encryption,
            @RequestParam(required = false, defaultValue = "false") boolean logging,
            @RequestParam(required = false, defaultValue = "false") boolean compression) {
        try {
            String result = decoratorService.sendDecoratedNotification(message, encryption, logging, compression);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Decorator",
                "description", "Dynamically adds behavior to objects without altering structure",
                "message", message,
                "features", Map.of(
                    "encryption", encryption,
                    "logging", logging,
                    "compression", compression
                ),
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/facade/user")
    public ResponseEntity<Map<String, Object>> testFacadePattern(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password) {
        try {
            String result = userFacade.createCompleteUserProfile(username, email, password);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Facade",
                "description", "Provides simplified interface to complex subsystem",
                "operation", "Create Complete User Profile",
                "username", username,
                "email", email,
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/proxy/document/{documentId}")
    public ResponseEntity<Map<String, Object>> testProxyPattern(
            @PathVariable String documentId,
            @RequestParam(required = false, defaultValue = "user") String role) {
        try {
            String content = documentProxy.getDocument(documentId, role);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Proxy",
                "description", "Provides placeholder/surrogate for another object to control access",
                "documentId", documentId,
                "userRole", role,
                "content", content,
                "features", "Virtual loading, Access control, Caching, Logging"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/composite/filesystem")
    public ResponseEntity<Map<String, Object>> testCompositePattern() {
        try {
            fileSystemService.demonstrateFileSystemOperations();
            String structure = fileSystemService.getFileSystemStructure();
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Composite",
                "description", "Composes objects into tree structures to represent part-whole hierarchies",
                "operation", "File system operations completed",
                "structure", structure,
                "message", "Check console for detailed file system operations"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
}

// Behavioral Patterns Controller
@RestController
@RequestMapping("/api/behavioral")
@CrossOrigin(origins = "*")
class BehavioralPatternsController {
    
    @Autowired
    private StockObserverService stockService;
    
    @Autowired
    private PricingStrategyService pricingService;
    
    @Autowired
    private TextEditorCommandService editorService;
    
    @Autowired
    private DataProcessingTemplateService dataService;
    
    @Autowired
    private SupportChainService supportService;
    
    @PostMapping("/observer/stock-update")
    public ResponseEntity<Map<String, Object>> testObserverPattern(
            @RequestParam String symbol,
            @RequestParam Double price) {
        try {
            stockService.updateStockPrice(symbol, price);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Observer",
                "description", "Defines one-to-many dependency between objects with Spring Events",
                "symbol", symbol,
                "price", price,
                "result", "Stock price updated, observers notified via Spring Events",
                "message", "Check console for observer notifications"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/strategy/pricing")
    public ResponseEntity<Map<String, Object>> testStrategyPattern(
            @RequestParam String strategy,
            @RequestParam Double basePrice,
            @RequestParam(required = false, defaultValue = "1") Integer quantity) {
        try {
            Double finalPrice = pricingService.calculatePrice(strategy, basePrice, quantity);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Strategy",
                "description", "Defines family of algorithms and makes them interchangeable",
                "strategy", strategy,
                "basePrice", basePrice,
                "quantity", quantity,
                "finalPrice", finalPrice
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid strategy. Use: regular, premium, bulk, seasonal"));
        }
    }
    
    @PostMapping("/command/editor")
    public ResponseEntity<Map<String, Object>> testCommandPattern(
            @RequestParam String action,
            @RequestParam(required = false) String text) {
        try {
            String result;
            switch (action.toLowerCase()) {
                case "write":
                    result = editorService.writeText(text != null ? text : "Sample text");
                    break;
                case "bold":
                    result = editorService.makeBold();
                    break;
                case "italic":
                    result = editorService.makeItalic();
                    break;
                case "undo":
                    result = editorService.undo();
                    break;
                case "redo":
                    result = editorService.redo();
                    break;
                case "status":
                    result = editorService.getCurrentContent();
                    break;
                default:
                    throw new IllegalArgumentException("Invalid action");
            }
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Command",
                "description", "Encapsulates requests as objects with undo/redo support",
                "action", action,
                "result", result,
                "currentContent", editorService.getCurrentContent()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid action. Use: write, bold, italic, undo, redo, status"));
        }
    }
    
    @PostMapping("/template-method/data-processing")
    public ResponseEntity<Map<String, Object>> testTemplateMethodPattern(
            @RequestParam String processorType,
            @RequestParam String data) {
        try {
            String result = dataService.processData(processorType, data);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Template Method",
                "description", "Defines skeleton of algorithm, subclasses override specific steps",
                "processorType", processorType,
                "inputData", data,
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid processor type. Use: csv, json, xml"));
        }
    }
    
    @PostMapping("/chain-of-responsibility/support")
    public ResponseEntity<Map<String, Object>> testChainOfResponsibilityPattern(
            @RequestParam String issueType,
            @RequestParam String description,
            @RequestParam(required = false, defaultValue = "medium") String priority) {
        try {
            String result = supportService.handleSupportRequest(issueType, description, priority);
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Chain of Responsibility",
                "description", "Passes requests along chain of handlers until one handles it",
                "issueType", issueType,
                "description", description,
                "priority", priority,
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid issue type. Use: technical, billing, general"));
        }
    }
}

// Spring-Specific Patterns Controller
@RestController
@RequestMapping("/api/spring-patterns")
@CrossOrigin(origins = "*")
class SpringPatternsController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private DependencyInjectionExample diExample;
    
    @Autowired
    private AOPDemoService aopService;
    
    @Autowired
    private RepositoryPatternDemoService repositoryDemo;
    
    // MVC Pattern endpoints
    @GetMapping("/mvc/products")
    public ResponseEntity<Map<String, Object>> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            
            return ResponseEntity.ok(Map.of(
                "pattern", "MVC (Model-View-Controller)",
                "description", "Separates application logic into Model, View, and Controller",
                "products", products,
                "count", products.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/mvc/products")
    public ResponseEntity<Map<String, Object>> createProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam String category) {
        try {
            Product product = productService.createProduct(name, description, price, category);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "pattern", "MVC (Model-View-Controller)",
                "description", "Product created using MVC pattern",
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/mvc/products/{id}")
    public ResponseEntity<Map<String, Object>> getProduct(@PathVariable Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            
            if (product.isPresent()) {
                return ResponseEntity.ok(Map.of(
                    "pattern", "MVC (Model-View-Controller)",
                    "description", "Product retrieved using MVC pattern",
                    "product", product.get()
                ));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    // Dependency Injection Pattern
    @GetMapping("/dependency-injection/demo")
    public ResponseEntity<Map<String, Object>> testDependencyInjection() {
        try {
            diExample.demonstrateDependencyInjection();
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Dependency Injection",
                "description", "Provides dependencies to objects rather than having them create dependencies",
                "result", "DI demonstration completed successfully",
                "message", "Check console for detailed DI examples",
                "injectionTypes", List.of("Constructor Injection", "Setter Injection", "Field Injection")
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    // AOP Pattern
    @PostMapping("/aop/banking-operation")
    public ResponseEntity<Map<String, Object>> testAOPPattern(
            @RequestParam String operation,
            @RequestParam String accountNumber,
            @RequestParam(required = false) Double amount) {
        try {
            String result;
            switch (operation.toLowerCase()) {
                case "deposit":
                    result = aopService.deposit(accountNumber, amount != null ? amount : 100.0);
                    break;
                case "withdraw":
                    result = aopService.withdraw(accountNumber, amount != null ? amount : 50.0);
                    break;
                case "balance":
                    result = aopService.checkBalance(accountNumber);
                    break;
                case "transfer":
                    result = aopService.transfer(accountNumber, "DEST123", amount != null ? amount : 75.0);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid operation");
            }
            
            return ResponseEntity.ok(Map.of(
                "pattern", "AOP (Aspect-Oriented Programming)",
                "description", "Separates cross-cutting concerns like logging, security, transactions",
                "operation", operation,
                "accountNumber", accountNumber,
                "amount", amount,
                "result", result,
                "aspects", List.of("Logging", "Performance Monitoring", "Security", "Audit Trail")
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid operation. Use: deposit, withdraw, balance, transfer"));
        }
    }
    
    // Repository Pattern
    @GetMapping("/repository/demo")
    public ResponseEntity<Map<String, Object>> testRepositoryPattern() {
        try {
            repositoryDemo.demonstrateRepositoryPattern();
            
            return ResponseEntity.ok(Map.of(
                "pattern", "Repository Pattern",
                "description", "Encapsulates data access logic and provides centralized data access",
                "result", "Repository pattern demonstration completed",
                "message", "Check console for detailed repository operations",
                "features", List.of("CRUD Operations", "Custom Queries", "Pagination", "Transactions")
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
}

// Main Demo Controller
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
class DesignPatternsDemoController {
    
    @GetMapping("/patterns")
    public ResponseEntity<Map<String, Object>> getAllPatterns() {
        return ResponseEntity.ok(Map.of(
            "title", "Spring Boot Design Patterns API",
            "description", "Complete implementation of all major design patterns",
            "version", "1.0.0",
            "patterns", Map.of(
                "creational", Map.of(
                    "description", "Deal with object creation mechanisms",
                    "patterns", List.of("Singleton", "Factory", "Abstract Factory", "Builder", "Prototype"),
                    "endpoint", "/api/creational"
                ),
                "structural", Map.of(
                    "description", "Deal with object composition and relationships",
                    "patterns", List.of("Adapter", "Decorator", "Facade", "Proxy", "Composite"),
                    "endpoint", "/api/structural"
                ),
                "behavioral", Map.of(
                    "description", "Deal with communication between objects and assignment of responsibilities",
                    "patterns", List.of("Observer", "Strategy", "Command", "Template Method", "Chain of Responsibility"),
                    "endpoint", "/api/behavioral"
                ),
                "springSpecific", Map.of(
                    "description", "Spring Framework specific patterns and best practices",
                    "patterns", List.of("MVC", "Dependency Injection", "AOP", "Repository"),
                    "endpoint", "/api/spring-patterns"
                )
            ),
            "usage", Map.of(
                "baseUrl", "http://localhost:8080/api",
                "documentation", "Each endpoint demonstrates a specific design pattern with practical examples",
                "testingTips", List.of(
                    "Use GET endpoints for simple demonstrations",
                    "Use POST endpoints to test pattern behavior with custom input",
                    "Check console output for detailed pattern execution logs",
                    "All endpoints return JSON responses with pattern information"
                )
            )
        ));
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "application", "Spring Boot Design Patterns Demo",
            "timestamp", java.time.LocalDateTime.now(),
            "availablePatterns", 17
        ));
    }
}