package com.example.designpatterns.spring.aop;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.context.annotation.Bean;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.JoinPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.concurrent.Future;
import java.util.concurrent.Executor;

/**
 * Aspect-Oriented Programming (AOP) Pattern Implementation
 * Cross-cutting concerns like logging, security, performance monitoring
 */

// Configuration for AOP and Async
@Configuration
@EnableAspectJAutoProxy
@EnableAsync
class AopConfiguration {
    
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("AsyncDemo-");
        executor.initialize();
        return executor;
    }
}

// Model classes for demonstration
@JsonIgnoreProperties(ignoreUnknown = true)
class BankAccount {
    private String accountNumber;
    private String accountHolder;
    private double balance;
    private LocalDateTime lastTransaction;
    
    public BankAccount(String accountNumber, String accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
        this.lastTransaction = LocalDateTime.now();
    }
    
    // Getters and setters
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return accountHolder; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { 
        this.balance = balance;
        this.lastTransaction = LocalDateTime.now();
    }
    public LocalDateTime getLastTransaction() { return lastTransaction; }
    
    @Override
    public String toString() {
        return "BankAccount{" +
                "accountNumber='" + accountNumber + '\'' +
                ", accountHolder='" + accountHolder + '\'' +
                ", balance=" + balance +
                '}';
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class TransactionResult {
    private boolean success;
    private String message;
    private double newBalance;
    private LocalDateTime timestamp;
    
    public TransactionResult(boolean success, String message, double newBalance) {
        this.success = success;
        this.message = message;
        this.newBalance = newBalance;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public double getNewBalance() { return newBalance; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "TransactionResult{success=" + success + ", message='" + message + "', newBalance=" + newBalance + "}";
    }
}

// Service class with methods to be intercepted by aspects
@Service
class BankingService {
    private static final Logger logger = LoggerFactory.getLogger(BankingService.class);
    
    public TransactionResult deposit(BankAccount account, double amount) {
        logger.info("Processing deposit of {} for account {}", amount, account.getAccountNumber());
        
        if (amount <= 0) {
            return new TransactionResult(false, "Invalid deposit amount", account.getBalance());
        }
        
        double newBalance = account.getBalance() + amount;
        account.setBalance(newBalance);
        
        return new TransactionResult(true, "Deposit successful", newBalance);
    }
    
    public TransactionResult withdraw(BankAccount account, double amount) {
        logger.info("Processing withdrawal of {} for account {}", amount, account.getAccountNumber());
        
        if (amount <= 0) {
            return new TransactionResult(false, "Invalid withdrawal amount", account.getBalance());
        }
        
        if (account.getBalance() < amount) {
            return new TransactionResult(false, "Insufficient funds", account.getBalance());
        }
        
        double newBalance = account.getBalance() - amount;
        account.setBalance(newBalance);
        
        return new TransactionResult(true, "Withdrawal successful", newBalance);
    }
    
    public TransactionResult transfer(BankAccount fromAccount, BankAccount toAccount, double amount) {
        logger.info("Processing transfer of {} from {} to {}", 
                   amount, fromAccount.getAccountNumber(), toAccount.getAccountNumber());
        
        if (amount <= 0) {
            return new TransactionResult(false, "Invalid transfer amount", fromAccount.getBalance());
        }
        
        if (fromAccount.getBalance() < amount) {
            return new TransactionResult(false, "Insufficient funds for transfer", fromAccount.getBalance());
        }
        
        // Simulate potential error
        if (amount > 10000) {
            throw new RuntimeException("Transfer amount exceeds daily limit");
        }
        
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        
        return new TransactionResult(true, "Transfer successful", fromAccount.getBalance());
    }
    
    public double getBalance(BankAccount account) {
        logger.info("Checking balance for account {}", account.getAccountNumber());
        return account.getBalance();
    }
    
    @Async
    public Future<String> processLargeTransaction(BankAccount account, double amount) {
        logger.info("Processing large transaction asynchronously...");
        
        try {
            // Simulate time-consuming operation
            Thread.sleep(2000);
            
            if (amount > 0) {
                account.setBalance(account.getBalance() + amount);
                return AsyncResult.forValue("Large transaction completed: +" + amount);
            } else {
                return AsyncResult.forValue("Invalid large transaction amount");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return AsyncResult.forValue("Large transaction interrupted");
        }
    }
    
    // Method that requires special privileges
    public String getAccountStatement(BankAccount account, String userRole) {
        if (!"ADMIN".equals(userRole) && !"ACCOUNT_HOLDER".equals(userRole)) {
            throw new SecurityException("Unauthorized access to account statement");
        }
        
        return String.format("Account Statement for %s: Balance = $%.2f, Last Transaction: %s",
                           account.getAccountNumber(), account.getBalance(), account.getLastTransaction());
    }
}

// Aspect for logging
@Aspect
@Component
class LoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    
    // Pointcut for all methods in BankingService
    @Pointcut("execution(* com.example.designpatterns.spring.aop.BankingService.*(..))")
    public void bankingServiceMethods() {}
    
    // Before advice - executes before method
    @Before("bankingServiceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        logger.info("🔍 [BEFORE] Executing method: {} with arguments: {}", 
                   joinPoint.getSignature().getName(), 
                   java.util.Arrays.toString(joinPoint.getArgs()));
    }
    
    // After advice - executes after method (regardless of outcome)
    @After("bankingServiceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        logger.info("🏁 [AFTER] Completed method: {}", joinPoint.getSignature().getName());
    }
    
    // After returning advice - executes only if method returns successfully
    @AfterReturning(pointcut = "bankingServiceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        logger.info("✅ [AFTER_RETURNING] Method {} returned: {}", 
                   joinPoint.getSignature().getName(), result);
    }
    
    // After throwing advice - executes only if method throws exception
    @AfterThrowing(pointcut = "bankingServiceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        logger.error("❌ [AFTER_THROWING] Method {} threw exception: {}", 
                    joinPoint.getSignature().getName(), exception.getMessage());
    }
}

// Aspect for performance monitoring
@Aspect
@Component
class PerformanceAspect {
    private static final Logger logger = LoggerFactory.getLogger(PerformanceAspect.class);
    
    // Around advice - wraps method execution
    @Around("execution(* com.example.designpatterns.spring.aop.BankingService.*(..))")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        
        logger.info("⏱️ [PERFORMANCE] Starting performance monitoring for: {}", methodName);
        
        try {
            // Proceed with method execution
            Object result = joinPoint.proceed();
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            logger.info("⚡ [PERFORMANCE] Method {} completed in {} ms", methodName, executionTime);
            
            // Alert if method takes too long
            if (executionTime > 1000) {
                logger.warn("🐌 [PERFORMANCE] Slow method detected: {} took {} ms", methodName, executionTime);
            }
            
            return result;
            
        } catch (Throwable throwable) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            logger.error("💥 [PERFORMANCE] Method {} failed after {} ms", methodName, executionTime);
            throw throwable;
        }
    }
}

// Aspect for security
@Aspect
@Component
class SecurityAspect {
    private static final Logger logger = LoggerFactory.getLogger(SecurityAspect.class);
    
    // Pointcut for sensitive methods
    @Pointcut("execution(* com.example.designpatterns.spring.aop.BankingService.getAccountStatement(..))")
    public void sensitiveOperations() {}
    
    @Before("sensitiveOperations()")
    public void checkSecurity(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length >= 2) {
            String userRole = (String) args[1];
            logger.info("🔒 [SECURITY] Access attempt by user with role: {}", userRole);
            
            if (userRole == null || userRole.trim().isEmpty()) {
                logger.warn("⚠️ [SECURITY] Attempted access without proper role");
                throw new SecurityException("User role not specified");
            }
        }
    }
    
    @AfterReturning("sensitiveOperations()")
    public void logSecureAccess(JoinPoint joinPoint) {
        logger.info("✅ [SECURITY] Authorized access to sensitive operation: {}", 
                   joinPoint.getSignature().getName());
    }
}

// Aspect for transaction auditing
@Aspect
@Component
class AuditAspect {
    private static final Logger logger = LoggerFactory.getLogger(AuditAspect.class);
    private final java.util.List<String> auditLog = new java.util.concurrent.CopyOnWriteArrayList<>();
    
    // Pointcut for transaction methods
    @Pointcut("execution(* com.example.designpatterns.spring.aop.BankingService.deposit(..)) || " +
             "execution(* com.example.designpatterns.spring.aop.BankingService.withdraw(..)) || " +
             "execution(* com.example.designpatterns.spring.aop.BankingService.transfer(..))")
    public void transactionMethods() {}
    
    @AfterReturning(pointcut = "transactionMethods()", returning = "result")
    public void auditTransaction(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        String auditEntry = String.format("%s - %s executed with args: %s, result: %s",
                                         LocalDateTime.now(),
                                         methodName,
                                         java.util.Arrays.toString(args),
                                         result);
        
        auditLog.add(auditEntry);
        logger.info("📋 [AUDIT] {}", auditEntry);
    }
    
    public java.util.List<String> getAuditLog() {
        return new java.util.ArrayList<>(auditLog);
    }
}

// Service to demonstrate AOP
@Component
public class AOPDemoService {
    private final BankingService bankingService;
    private final AuditAspect auditAspect;
    
    public AOPDemoService(BankingService bankingService, AuditAspect auditAspect) {
        this.bankingService = bankingService;
        this.auditAspect = auditAspect;
    }
    
    public void demonstrateAOP() {
        System.out.println("\n🎯 === ASPECT-ORIENTED PROGRAMMING (AOP) DEMO ===");
        
        // Create test accounts
        BankAccount johnAccount = new BankAccount("ACC-001", "John Doe", 1000.0);
        BankAccount janeAccount = new BankAccount("ACC-002", "Jane Smith", 500.0);
        
        System.out.println("\n--- Initial Account States ---");
        System.out.println("John's Account: " + johnAccount);
        System.out.println("Jane's Account: " + janeAccount);
        
        // Demonstrate various aspects
        System.out.println("\n--- Banking Operations (with AOP) ---");
        
        // Deposit - will trigger logging, performance, and audit aspects
        System.out.println("\n1. Deposit Operation:");
        TransactionResult depositResult = bankingService.deposit(johnAccount, 250.0);
        System.out.println("Result: " + depositResult);
        
        // Withdrawal - will trigger logging, performance, and audit aspects
        System.out.println("\n2. Withdrawal Operation:");
        TransactionResult withdrawResult = bankingService.withdraw(janeAccount, 100.0);
        System.out.println("Result: " + withdrawResult);
        
        // Transfer - will trigger logging, performance, and audit aspects
        System.out.println("\n3. Transfer Operation:");
        TransactionResult transferResult = bankingService.transfer(johnAccount, janeAccount, 200.0);
        System.out.println("Result: " + transferResult);
        
        // Balance check - simpler operation
        System.out.println("\n4. Balance Check:");
        double balance = bankingService.getBalance(johnAccount);
        System.out.println("John's current balance: $" + balance);
        
        // Demonstrate security aspect
        System.out.println("\n5. Security Aspect Demo:");
        try {
            String statement = bankingService.getAccountStatement(johnAccount, "ADMIN");
            System.out.println("Admin access successful: " + statement);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
        }
        
        try {
            bankingService.getAccountStatement(johnAccount, "INVALID_ROLE");
        } catch (SecurityException e) {
            System.out.println("Expected security exception: " + e.getMessage());
        }
        
        // Demonstrate exception handling aspect
        System.out.println("\n6. Exception Handling Aspect Demo:");
        try {
            bankingService.transfer(johnAccount, janeAccount, 15000.0); // This will fail
        } catch (RuntimeException e) {
            System.out.println("Expected exception caught: " + e.getMessage());
        }
        
        // Demonstrate async operation
        System.out.println("\n7. Async Operation Demo:");
        try {
            Future<String> futureResult = bankingService.processLargeTransaction(johnAccount, 5000.0);
            System.out.println("Async operation started...");
            
            // Do other work while waiting
            System.out.println("Doing other work while async operation completes...");
            Thread.sleep(500);
            
            // Get result (this may block if not complete)
            String asyncResult = futureResult.get();
            System.out.println("Async result: " + asyncResult);
            
        } catch (Exception e) {
            System.out.println("Async operation error: " + e.getMessage());
        }
        
        // Show final account states
        System.out.println("\n--- Final Account States ---");
        System.out.println("John's Account: " + johnAccount);
        System.out.println("Jane's Account: " + janeAccount);
        
        // Show audit log
        System.out.println("\n--- Audit Log ---");
        auditAspect.getAuditLog().forEach(entry -> System.out.println("📋 " + entry));
        
        System.out.println("\n🎯 === AOP DEMO COMPLETED ===");
        System.out.println("\nAOP Benefits Demonstrated:");
        System.out.println("✅ Separation of concerns (logging, security, performance)");
        System.out.println("✅ Code reusability across different methods");
        System.out.println("✅ Non-intrusive cross-cutting functionality");
        System.out.println("✅ Centralized exception handling");
        System.out.println("✅ Automatic audit trail");
        System.out.println("✅ Performance monitoring without code changes");
    }
}