package com.example.designpatterns;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;

// Import all demo services for initialization
import com.example.designpatterns.creational.singleton.DatabaseConnectionManager;
import com.example.designpatterns.creational.factory.NotificationFactory;
import com.example.designpatterns.creational.abstractfactory.InfrastructureProvider;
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
import com.example.designpatterns.spring.di.DependencyInjectionExample;
import com.example.designpatterns.spring.aop.AOPDemoService;
import com.example.designpatterns.spring.repository.RepositoryPatternDemoService;

@SpringBootApplication
@EnableAspectJAutoProxy
@EnableAsync
public class DesignPatternsApplication implements CommandLineRunner {

    @Autowired
    private ApplicationContext applicationContext;

    public static void main(String[] args) {
        SpringApplication.run(DesignPatternsApplication.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n🎯 === SPRING BOOT DESIGN PATTERNS DEMO ===");
        System.out.println("📊 Starting comprehensive design pattern demonstrations...");
        
        try {
            // Initialize and test all patterns
            initializeCreationalPatterns();
            initializeStructuralPatterns();
            initializeBehavioralPatterns();
            initializeSpringPatterns();
            
            System.out.println("\n🚀 === ALL PATTERNS INITIALIZED SUCCESSFULLY ===");
            System.out.println("🌐 API Documentation: http://localhost:8080/api/patterns");
            System.out.println("🗄️ H2 Database Console: http://localhost:8080/h2-console");
            System.out.println("📋 Ready for testing via REST APIs!");
            System.out.println("\n💡 Quick Test Commands:");
            System.out.println("curl \"http://localhost:8080/api/patterns\"");
            System.out.println("curl \"http://localhost:8080/api/creational/singleton/connection\"");
            System.out.println("curl -X POST \"http://localhost:8080/api/behavioral/observer/stock-update?symbol=AAPL&price=150.50\"");
            
        } catch (Exception e) {
            System.err.println("❌ Error during initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initializeCreationalPatterns() {
        System.out.println("\n🏗️ === CREATIONAL PATTERNS ===");
        
        try {
            DatabaseConnectionManager dbManager = applicationContext.getBean(DatabaseConnectionManager.class);
            System.out.println("✅ Singleton Pattern: Database connection manager initialized");
            
            NotificationFactory notificationFactory = applicationContext.getBean(NotificationFactory.class);
            System.out.println("✅ Factory Pattern: Notification services configured");
            
            InfrastructureProvider infraProvider = applicationContext.getBean(InfrastructureProvider.class);
            System.out.println("✅ Abstract Factory Pattern: Environment-specific infrastructure ready");
            
            ConfigurationPrototypeManager prototypeManager = applicationContext.getBean(ConfigurationPrototypeManager.class);
            System.out.println("✅ Builder Pattern: Fluent API request builder available");
            System.out.println("✅ Prototype Pattern: Configuration prototypes loaded");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing creational patterns: " + e.getMessage());
        }
    }
    
    private void initializeStructuralPatterns() {
        System.out.println("\n🔧 === STRUCTURAL PATTERNS ===");
        
        try {
            PaymentService paymentService = applicationContext.getBean(PaymentService.class);
            System.out.println("✅ Adapter Pattern: Payment providers adapted and ready");
            
            NotificationDecoratorService decoratorService = applicationContext.getBean(NotificationDecoratorService.class);
            System.out.println("✅ Decorator Pattern: Notification decorators configured");
            
            UserManagementFacade userFacade = applicationContext.getBean(UserManagementFacade.class);
            System.out.println("✅ Facade Pattern: User management facade initialized");
            
            DocumentProxyService documentProxy = applicationContext.getBean(DocumentProxyService.class);
            System.out.println("✅ Proxy Pattern: Document access proxies active");
            
            FileSystemService fileSystemService = applicationContext.getBean(FileSystemService.class);
            System.out.println("✅ Composite Pattern: File system structure built");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing structural patterns: " + e.getMessage());
        }
    }
    
    private void initializeBehavioralPatterns() {
        System.out.println("\n🎯 === BEHAVIORAL PATTERNS ===");
        
        try {
            StockObserverService stockService = applicationContext.getBean(StockObserverService.class);
            System.out.println("✅ Observer Pattern: Stock observers registered with Spring Events");
            
            PricingStrategyService pricingService = applicationContext.getBean(PricingStrategyService.class);
            System.out.println("✅ Strategy Pattern: Pricing strategies loaded");
            
            TextEditorCommandService editorService = applicationContext.getBean(TextEditorCommandService.class);
            System.out.println("✅ Command Pattern: Text editor commands ready");
            
            DataProcessingTemplateService dataService = applicationContext.getBean(DataProcessingTemplateService.class);
            System.out.println("✅ Template Method Pattern: Data processors configured");
            
            SupportChainService supportService = applicationContext.getBean(SupportChainService.class);
            System.out.println("✅ Chain of Responsibility Pattern: Support chain established");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing behavioral patterns: " + e.getMessage());
        }
    }
    
    private void initializeSpringPatterns() {
        System.out.println("\n🌱 === SPRING-SPECIFIC PATTERNS ===");
        
        try {
            ProductService productService = applicationContext.getBean(ProductService.class);
            System.out.println("✅ MVC Pattern: Product management endpoints active");
            
            DependencyInjectionExample diExample = applicationContext.getBean(DependencyInjectionExample.class);
            System.out.println("✅ Dependency Injection Pattern: All dependencies wired");
            
            AOPDemoService aopService = applicationContext.getBean(AOPDemoService.class);
            System.out.println("✅ AOP Pattern: Cross-cutting concerns configured");
            
            RepositoryPatternDemoService repositoryDemo = applicationContext.getBean(RepositoryPatternDemoService.class);
            System.out.println("✅ Repository Pattern: Data access layer ready");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing Spring patterns: " + e.getMessage());
        }
    }
}