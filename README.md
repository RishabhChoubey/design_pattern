# Spring Boot Design Patterns - Complete Implementation

A comprehensive demonstration of all major design patterns implemented in Spring Boot with complete, runnable code examples.

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Running the Application

1. **Clone and Navigate**
   ```bash
   cd spring-boot-design-patterns
   ```

2. **Build the Project**
   ```bash
   mvn clean install
   ```

3. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the Application**
   - Application: http://localhost:8080
   - H2 Database Console: http://localhost:8080/h2-console
   - API Documentation: http://localhost:8080/api/patterns

## 📋 Design Patterns Implemented

### 🏗️ Creational Patterns
Handle object creation mechanisms, trying to create objects in a manner suitable to the situation.

| Pattern | Description | Implementation | API Endpoint |
|---------|-------------|----------------|--------------|
| **Singleton** | Ensures a class has only one instance | `DatabaseConnectionManager` | `GET /api/creational/singleton/connection` |
| **Factory** | Creates objects without specifying exact classes | `NotificationFactory` | `POST /api/creational/factory/notification` |
| **Abstract Factory** | Creates families of related objects | `InfrastructureProvider` | `GET /api/creational/abstract-factory/infrastructure` |
| **Builder** | Constructs complex objects step by step | `RestAPIRequest.Builder` | `POST /api/creational/builder/api-request` |
| **Prototype** | Creates objects by cloning existing instances | `ConfigurationPrototypeManager` | `POST /api/creational/prototype/configuration` |

### 🔧 Structural Patterns
Deal with object composition and typically identify simple ways to realize relationships between entities.

| Pattern | Description | Implementation | API Endpoint |
|---------|-------------|----------------|--------------|
| **Adapter** | Allows incompatible interfaces to work together | `PaymentService` | `POST /api/structural/adapter/payment` |
| **Decorator** | Adds behavior to objects dynamically | `NotificationDecoratorService` | `POST /api/structural/decorator/notification` |
| **Facade** | Provides simplified interface to complex subsystem | `UserManagementFacade` | `POST /api/structural/facade/user` |
| **Proxy** | Provides placeholder/surrogate for another object | `DocumentProxyService` | `GET /api/structural/proxy/document/{id}` |
| **Composite** | Composes objects into tree structures | `FileSystemService` | `GET /api/structural/composite/filesystem` |

### 🎯 Behavioral Patterns
Focus on communication between objects and the assignment of responsibilities between objects.

| Pattern | Description | Implementation | API Endpoint |
|---------|-------------|----------------|--------------|
| **Observer** | Defines one-to-many dependency between objects | `StockObserverService` with Spring Events | `POST /api/behavioral/observer/stock-update` |
| **Strategy** | Defines family of algorithms, makes them interchangeable | `PricingStrategyService` | `POST /api/behavioral/strategy/pricing` |
| **Command** | Encapsulates requests as objects | `TextEditorCommandService` | `POST /api/behavioral/command/editor` |
| **Template Method** | Defines skeleton of algorithm in base class | `DataProcessingTemplateService` | `POST /api/behavioral/template-method/data-processing` |
| **Chain of Responsibility** | Passes requests along chain of handlers | `SupportChainService` | `POST /api/behavioral/chain-of-responsibility/support` |

### 🌱 Spring-Specific Patterns
Patterns specific to Spring Framework and best practices.

| Pattern | Description | Implementation | API Endpoint |
|---------|-------------|----------------|--------------|
| **MVC** | Model-View-Controller architectural pattern | `ProductService` + Controllers | `GET /api/spring-patterns/mvc/products` |
| **Dependency Injection** | Provides dependencies rather than creating them | `DependencyInjectionExample` | `GET /api/spring-patterns/dependency-injection/demo` |
| **AOP** | Aspect-Oriented Programming for cross-cutting concerns | `AOPDemoService` | `POST /api/spring-patterns/aop/banking-operation` |
| **Repository** | Encapsulates data access logic | `CustomerOrderService` | `GET /api/spring-patterns/repository/demo` |

## 🛠️ API Usage Examples

### Testing Creational Patterns

```bash
# Singleton Pattern
curl "http://localhost:8080/api/creational/singleton/connection"

# Factory Pattern
curl -X POST "http://localhost:8080/api/creational/factory/notification?type=email&message=Hello World"

# Abstract Factory Pattern
curl "http://localhost:8080/api/creational/abstract-factory/infrastructure?environment=production"

# Builder Pattern
curl -X POST "http://localhost:8080/api/creational/builder/api-request?endpoint=/api/users&method=POST&body={\"name\":\"John\"}"

# Prototype Pattern
curl -X POST "http://localhost:8080/api/creational/prototype/configuration?configType=database"
```

### Testing Structural Patterns

```bash
# Adapter Pattern
curl -X POST "http://localhost:8080/api/structural/adapter/payment?provider=stripe&amount=99.99"

# Decorator Pattern
curl -X POST "http://localhost:8080/api/structural/decorator/notification?message=Secret&encryption=true&logging=true"

# Facade Pattern
curl -X POST "http://localhost:8080/api/structural/facade/user?username=john&email=john@example.com&password=secret123"

# Proxy Pattern
curl "http://localhost:8080/api/structural/proxy/document/DOC123?role=admin"

# Composite Pattern
curl "http://localhost:8080/api/structural/composite/filesystem"
```

### Testing Behavioral Patterns

```bash
# Observer Pattern (with Spring Events)
curl -X POST "http://localhost:8080/api/behavioral/observer/stock-update?symbol=AAPL&price=150.50"

# Strategy Pattern
curl -X POST "http://localhost:8080/api/behavioral/strategy/pricing?strategy=bulk&basePrice=100&quantity=10"

# Command Pattern
curl -X POST "http://localhost:8080/api/behavioral/command/editor?action=write&text=Hello World"
curl -X POST "http://localhost:8080/api/behavioral/command/editor?action=bold"
curl -X POST "http://localhost:8080/api/behavioral/command/editor?action=undo"

# Template Method Pattern
curl -X POST "http://localhost:8080/api/behavioral/template-method/data-processing?processorType=json&data={\"name\":\"test\"}"

# Chain of Responsibility Pattern
curl -X POST "http://localhost:8080/api/behavioral/chain-of-responsibility/support?issueType=technical&description=Server down&priority=high"
```

### Testing Spring-Specific Patterns

```bash
# MVC Pattern
curl "http://localhost:8080/api/spring-patterns/mvc/products"
curl -X POST "http://localhost:8080/api/spring-patterns/mvc/products?name=Laptop&description=Gaming laptop&price=1299.99&category=Electronics"

# Dependency Injection Pattern
curl "http://localhost:8080/api/spring-patterns/dependency-injection/demo"

# AOP Pattern
curl -X POST "http://localhost:8080/api/spring-patterns/aop/banking-operation?operation=deposit&accountNumber=ACC123&amount=500"

# Repository Pattern
curl "http://localhost:8080/api/spring-patterns/repository/demo"
```

## 📊 Database Access

The application uses H2 in-memory database. Access the console at: http://localhost:8080/h2-console

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## 🏗️ Project Structure

```
src/main/java/com/example/designpatterns/
├── DesignPatternsApplication.java          # Main Spring Boot application
├── creational/                             # Creational patterns
│   ├── singleton/DatabaseConnectionManager.java
│   ├── factory/NotificationFactory.java
│   ├── abstractfactory/InfrastructureProvider.java
│   ├── builder/RestAPIRequest.java
│   └── prototype/ConfigurationPrototypeManager.java
├── structural/                             # Structural patterns
│   ├── adapter/PaymentService.java
│   ├── decorator/NotificationDecoratorService.java
│   ├── facade/UserManagementFacade.java
│   ├── proxy/DocumentProxyService.java
│   └── composite/FileSystemService.java
├── behavioral/                             # Behavioral patterns
│   ├── observer/StockObserverService.java
│   ├── strategy/PricingStrategyService.java
│   ├── command/TextEditorCommandService.java
│   ├── templatemethod/DataProcessingTemplateService.java
│   └── chainofresponsibility/SupportChainService.java
├── spring/                                 # Spring-specific patterns
│   ├── mvc/ProductMVCExample.java
│   ├── di/DependencyInjectionExample.java
│   ├── aop/AOPDemoService.java
│   └── repository/RepositoryPatternExample.java
└── controller/DesignPatternsController.java # REST API controllers
```

## 🔍 Key Features

### ✅ Complete Implementation
- Every pattern includes complete, runnable code
- No code snippets or incomplete examples
- Ready to copy-paste and execute

### ✅ Spring Boot Integration
- Uses Spring Boot 3.1.0 with Java 17
- Integrates patterns with Spring's IoC container
- Demonstrates Spring-specific implementations

### ✅ Modern Approach
- Observer pattern using Spring Events (`@EventListener`, `ApplicationEventPublisher`)
- AOP with `@Aspect` and various advice types
- Repository pattern with Spring Data JPA

### ✅ Comprehensive Testing
- REST API endpoints for every pattern
- Console output for detailed execution flow
- Interactive testing via HTTP requests

### ✅ Real-World Examples
- Banking operations (AOP)
- E-commerce scenarios (Strategy, MVC)
- File systems (Composite)
- Notification systems (Decorator, Factory)
- Stock market updates (Observer with Spring Events)

## 🎯 Pattern Benefits Demonstrated

### Creational Patterns
- **Singleton**: Thread-safe instance management
- **Factory**: Loose coupling in object creation
- **Abstract Factory**: Environment-specific configurations
- **Builder**: Fluent API for complex object construction
- **Prototype**: Efficient object cloning

### Structural Patterns
- **Adapter**: Legacy system integration
- **Decorator**: Dynamic feature addition
- **Facade**: Simplified complex operations
- **Proxy**: Access control and performance optimization
- **Composite**: Hierarchical data structures

### Behavioral Patterns
- **Observer**: Event-driven architecture with Spring
- **Strategy**: Runtime algorithm selection
- **Command**: Operation encapsulation with undo/redo
- **Template Method**: Algorithm structure reuse
- **Chain of Responsibility**: Request handling pipeline

### Spring-Specific Patterns
- **MVC**: Clean separation of concerns
- **Dependency Injection**: Loose coupling and testability
- **AOP**: Cross-cutting concerns management
- **Repository**: Data access abstraction

## 🚀 Advanced Features

### Spring Events Integration
The Observer pattern implementation includes both traditional observer pattern and Spring's modern event-driven approach:
- `@EventListener` for handling events
- `ApplicationEventPublisher` for publishing events
- `@Async` for asynchronous event processing
- Custom event types with domain-specific data

### AOP Comprehensive Coverage
The AOP implementation demonstrates:
- `@Before` advice for pre-processing
- `@After` advice for cleanup
- `@AfterReturning` advice for success handling
- `@AfterThrowing` advice for exception handling
- `@Around` advice for complete control
- Performance monitoring and security checks

### Repository Pattern Depth
The repository implementation shows:
- Basic CRUD operations
- Custom query methods
- JPQL and native SQL queries
- Pagination and sorting
- Transaction management
- Custom repository implementations

## 📝 Console Output

When running the application, you'll see detailed console output demonstrating each pattern:

```
🎯 === SPRING BOOT DESIGN PATTERNS DEMO ===
📊 Starting comprehensive design pattern demonstrations...

🏗️ === CREATIONAL PATTERNS ===
✅ Singleton Pattern: Database connection manager initialized
✅ Factory Pattern: Notification services configured
✅ Abstract Factory Pattern: Environment-specific infrastructure ready
✅ Builder Pattern: Fluent API request builder available
✅ Prototype Pattern: Configuration prototypes loaded

🔧 === STRUCTURAL PATTERNS ===
✅ Adapter Pattern: Payment providers adapted and ready
✅ Decorator Pattern: Notification decorators configured
✅ Facade Pattern: User management facade initialized
✅ Proxy Pattern: Document access proxies active
✅ Composite Pattern: File system structure built

🎯 === BEHAVIORAL PATTERNS ===
✅ Observer Pattern: Stock observers registered with Spring Events
✅ Strategy Pattern: Pricing strategies loaded
✅ Command Pattern: Text editor commands ready
✅ Template Method Pattern: Data processors configured
✅ Chain of Responsibility Pattern: Support chain established

🌱 === SPRING-SPECIFIC PATTERNS ===
✅ MVC Pattern: Product management endpoints active
✅ Dependency Injection Pattern: All dependencies wired
✅ AOP Pattern: Cross-cutting concerns configured
✅ Repository Pattern: Data access layer ready

🚀 Application ready! Visit http://localhost:8080/api/patterns for API documentation
```

## 🤝 Contributing

Feel free to contribute by:
1. Adding more design patterns
2. Improving existing implementations
3. Adding more comprehensive tests
4. Enhancing documentation

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

**Happy Coding! 🎉**

This implementation provides complete, production-ready examples of design patterns in Spring Boot that you can copy, paste, and run immediately to understand how each pattern works in practice.#   d e s i g n _ p a t t e r n  
 