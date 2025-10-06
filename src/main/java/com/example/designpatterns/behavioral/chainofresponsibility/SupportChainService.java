package com.example.designpatterns.behavioral.chainofresponsibility;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Chain of Responsibility Pattern Implementation
 * Support ticket processing system with different levels of handlers
 */

// Request model
@JsonIgnoreProperties(ignoreUnknown = true)
class SupportTicket {
    private String ticketId;
    private String title;
    private String description;
    private Priority priority;
    private Category category;
    private String customerEmail;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private String resolution;
    private String handledBy;
    private boolean resolved;
    
    public enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }
    
    public enum Category {
        TECHNICAL, BILLING, ACCOUNT, GENERAL, SECURITY
    }
    
    public SupportTicket(String ticketId, String title, String description, 
                        Priority priority, Category category, String customerEmail) {
        this.ticketId = ticketId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.customerEmail = customerEmail;
        this.createdAt = LocalDateTime.now();
        this.resolved = false;
    }
    
    // Getters and setters
    public String getTicketId() { return ticketId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public Category getCategory() { return category; }
    public String getCustomerEmail() { return customerEmail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getResolution() { return resolution; }
    public String getHandledBy() { return handledBy; }
    public boolean isResolved() { return resolved; }
    
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public void setHandledBy(String handledBy) { this.handledBy = handledBy; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
    
    @Override
    public String toString() {
        return "SupportTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", title='" + title + '\'' +
                ", priority=" + priority +
                ", category=" + category +
                ", resolved=" + resolved +
                ", handledBy='" + handledBy + '\'' +
                '}';
    }
}

// Handler interface
interface SupportHandler {
    void setNextHandler(SupportHandler nextHandler);
    SupportHandler getNextHandler();
    boolean handleTicket(SupportTicket ticket);
    String getHandlerName();
    List<SupportTicket.Category> getSupportedCategories();
    List<SupportTicket.Priority> getSupportedPriorities();
}

// Abstract base handler
abstract class AbstractSupportHandler implements SupportHandler {
    protected SupportHandler nextHandler;
    protected String handlerName;
    protected List<SupportTicket.Category> supportedCategories;
    protected List<SupportTicket.Priority> supportedPriorities;
    
    public AbstractSupportHandler(String handlerName) {
        this.handlerName = handlerName;
        this.supportedCategories = new ArrayList<>();
        this.supportedPriorities = new ArrayList<>();
    }
    
    @Override
    public void setNextHandler(SupportHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
    
    @Override
    public SupportHandler getNextHandler() {
        return nextHandler;
    }
    
    @Override
    public String getHandlerName() {
        return handlerName;
    }
    
    @Override
    public List<SupportTicket.Category> getSupportedCategories() {
        return new ArrayList<>(supportedCategories);
    }
    
    @Override
    public List<SupportTicket.Priority> getSupportedPriorities() {
        return new ArrayList<>(supportedPriorities);
    }
    
    @Override
    public boolean handleTicket(SupportTicket ticket) {
        System.out.println(handlerName + " is evaluating ticket: " + ticket.getTicketId());
        
        if (canHandle(ticket)) {
            System.out.println(handlerName + " is handling ticket: " + ticket.getTicketId());
            return processTicket(ticket);
        } else {
            System.out.println(handlerName + " cannot handle this ticket, passing to next handler");
            if (nextHandler != null) {
                return nextHandler.handleTicket(ticket);
            } else {
                System.out.println("No more handlers available. Ticket remains unresolved.");
                return false;
            }
        }
    }
    
    protected abstract boolean canHandle(SupportTicket ticket);
    protected abstract boolean processTicket(SupportTicket ticket);
}

// Concrete handlers
class Level1SupportHandler extends AbstractSupportHandler {
    
    public Level1SupportHandler() {
        super("Level 1 Support (General)");
        supportedCategories.add(SupportTicket.Category.GENERAL);
        supportedCategories.add(SupportTicket.Category.ACCOUNT);
        supportedPriorities.add(SupportTicket.Priority.LOW);
        supportedPriorities.add(SupportTicket.Priority.MEDIUM);
    }
    
    @Override
    protected boolean canHandle(SupportTicket ticket) {
        return supportedCategories.contains(ticket.getCategory()) && 
               supportedPriorities.contains(ticket.getPriority());
    }
    
    @Override
    protected boolean processTicket(SupportTicket ticket) {
        // Simulate processing time
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ticket.setHandledBy(handlerName);
        ticket.setResolution("Resolved by Level 1 Support: Basic issue addressed with standard procedures");
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolved(true);
        
        System.out.println("✅ Ticket " + ticket.getTicketId() + " resolved by " + handlerName);
        return true;
    }
}

class TechnicalSupportHandler extends AbstractSupportHandler {
    
    public TechnicalSupportHandler() {
        super("Technical Support Specialist");
        supportedCategories.add(SupportTicket.Category.TECHNICAL);
        supportedPriorities.add(SupportTicket.Priority.LOW);
        supportedPriorities.add(SupportTicket.Priority.MEDIUM);
        supportedPriorities.add(SupportTicket.Priority.HIGH);
    }
    
    @Override
    protected boolean canHandle(SupportTicket ticket) {
        return supportedCategories.contains(ticket.getCategory()) && 
               supportedPriorities.contains(ticket.getPriority()) &&
               ticket.getPriority() != SupportTicket.Priority.CRITICAL;
    }
    
    @Override
    protected boolean processTicket(SupportTicket ticket) {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ticket.setHandledBy(handlerName);
        ticket.setResolution("Resolved by Technical Support: Technical issue diagnosed and fixed");
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolved(true);
        
        System.out.println("🔧 Ticket " + ticket.getTicketId() + " resolved by " + handlerName);
        return true;
    }
}

class BillingSupportHandler extends AbstractSupportHandler {
    
    public BillingSupportHandler() {
        super("Billing Support Specialist");
        supportedCategories.add(SupportTicket.Category.BILLING);
        supportedPriorities.add(SupportTicket.Priority.LOW);
        supportedPriorities.add(SupportTicket.Priority.MEDIUM);
        supportedPriorities.add(SupportTicket.Priority.HIGH);
    }
    
    @Override
    protected boolean canHandle(SupportTicket ticket) {
        return supportedCategories.contains(ticket.getCategory()) && 
               supportedPriorities.contains(ticket.getPriority());
    }
    
    @Override
    protected boolean processTicket(SupportTicket ticket) {
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ticket.setHandledBy(handlerName);
        ticket.setResolution("Resolved by Billing Support: Billing issue investigated and corrected");
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolved(true);
        
        System.out.println("💰 Ticket " + ticket.getTicketId() + " resolved by " + handlerName);
        return true;
    }
}

class SecuritySupportHandler extends AbstractSupportHandler {
    
    public SecuritySupportHandler() {
        super("Security Support Specialist");
        supportedCategories.add(SupportTicket.Category.SECURITY);
        supportedPriorities.add(SupportTicket.Priority.MEDIUM);
        supportedPriorities.add(SupportTicket.Priority.HIGH);
        supportedPriorities.add(SupportTicket.Priority.CRITICAL);
    }
    
    @Override
    protected boolean canHandle(SupportTicket ticket) {
        return supportedCategories.contains(ticket.getCategory());
    }
    
    @Override
    protected boolean processTicket(SupportTicket ticket) {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ticket.setHandledBy(handlerName);
        ticket.setResolution("Resolved by Security Support: Security incident investigated and mitigated");
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolved(true);
        
        System.out.println("🔒 Ticket " + ticket.getTicketId() + " resolved by " + handlerName);
        return true;
    }
}

class SeniorSupportHandler extends AbstractSupportHandler {
    
    public SeniorSupportHandler() {
        super("Senior Support Engineer");
        // Can handle all categories
        supportedCategories.add(SupportTicket.Category.TECHNICAL);
        supportedCategories.add(SupportTicket.Category.BILLING);
        supportedCategories.add(SupportTicket.Category.ACCOUNT);
        supportedCategories.add(SupportTicket.Category.GENERAL);
        supportedCategories.add(SupportTicket.Category.SECURITY);
        
        // Can handle HIGH and CRITICAL priorities
        supportedPriorities.add(SupportTicket.Priority.HIGH);
        supportedPriorities.add(SupportTicket.Priority.CRITICAL);
    }
    
    @Override
    protected boolean canHandle(SupportTicket ticket) {
        return supportedPriorities.contains(ticket.getPriority()) ||
               ticket.getPriority() == SupportTicket.Priority.CRITICAL;
    }
    
    @Override
    protected boolean processTicket(SupportTicket ticket) {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ticket.setHandledBy(handlerName);
        ticket.setResolution("Resolved by Senior Support: Complex issue escalated and resolved with expert knowledge");
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolved(true);
        
        System.out.println("👨‍💼 Ticket " + ticket.getTicketId() + " resolved by " + handlerName);
        return true;
    }
}

class ManagerHandler extends AbstractSupportHandler {
    
    public ManagerHandler() {
        super("Support Manager");
        // Can handle all categories and priorities as last resort
        supportedCategories.add(SupportTicket.Category.TECHNICAL);
        supportedCategories.add(SupportTicket.Category.BILLING);
        supportedCategories.add(SupportTicket.Category.ACCOUNT);
        supportedCategories.add(SupportTicket.Category.GENERAL);
        supportedCategories.add(SupportTicket.Category.SECURITY);
        
        supportedPriorities.add(SupportTicket.Priority.LOW);
        supportedPriorities.add(SupportTicket.Priority.MEDIUM);
        supportedPriorities.add(SupportTicket.Priority.HIGH);
        supportedPriorities.add(SupportTicket.Priority.CRITICAL);
    }
    
    @Override
    protected boolean canHandle(SupportTicket ticket) {
        // Manager can handle any ticket as last resort
        return true;
    }
    
    @Override
    protected boolean processTicket(SupportTicket ticket) {
        System.out.println("⚠️ Ticket escalated to manager level");
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ticket.setHandledBy(handlerName);
        ticket.setResolution("Resolved by Support Manager: High-priority escalation handled with management intervention");
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolved(true);
        
        System.out.println("👩‍💼 Ticket " + ticket.getTicketId() + " resolved by " + handlerName);
        return true;
    }
}

// Service to manage the chain of responsibility
@Component
public class SupportChainService {
    private SupportHandler chainStart;
    
    public SupportChainService() {
        buildSupportChain();
    }
    
    private void buildSupportChain() {
        // Create handlers
        SupportHandler level1 = new Level1SupportHandler();
        SupportHandler technical = new TechnicalSupportHandler();
        SupportHandler billing = new BillingSupportHandler();
        SupportHandler security = new SecuritySupportHandler();
        SupportHandler senior = new SeniorSupportHandler();
        SupportHandler manager = new ManagerHandler();
        
        // Build the chain - order matters!
        level1.setNextHandler(technical);
        technical.setNextHandler(billing);
        billing.setNextHandler(security);
        security.setNextHandler(senior);
        senior.setNextHandler(manager);
        
        this.chainStart = level1;
    }
    
    public boolean processTicket(SupportTicket ticket) {
        System.out.println("\n🎫 Processing ticket: " + ticket.getTicketId());
        System.out.println("Title: " + ticket.getTitle());
        System.out.println("Priority: " + ticket.getPriority());
        System.out.println("Category: " + ticket.getCategory());
        System.out.println("Starting chain of responsibility...");
        
        boolean handled = chainStart.handleTicket(ticket);
        
        if (handled) {
            System.out.println("✅ Ticket successfully processed");
        } else {
            System.out.println("❌ Ticket could not be processed");
        }
        
        return handled;
    }
    
    public SupportTicket createTicket(String title, String description, 
                                    SupportTicket.Priority priority, 
                                    SupportTicket.Category category, 
                                    String customerEmail) {
        String ticketId = "TKT-" + System.currentTimeMillis();
        return new SupportTicket(ticketId, title, description, priority, category, customerEmail);
    }
    
    public void demonstrateChainOfResponsibility() {
        System.out.println("\n🔗 === CHAIN OF RESPONSIBILITY PATTERN DEMO ===");
        
        // Create various types of tickets
        List<SupportTicket> tickets = new ArrayList<>();
        
        tickets.add(createTicket("Password Reset", 
                                "Need help resetting my password", 
                                SupportTicket.Priority.LOW, 
                                SupportTicket.Category.ACCOUNT, 
                                "user1@example.com"));
        
        tickets.add(createTicket("Application Crash", 
                                "App crashes when I click the submit button", 
                                SupportTicket.Priority.HIGH, 
                                SupportTicket.Category.TECHNICAL, 
                                "user2@example.com"));
        
        tickets.add(createTicket("Billing Discrepancy", 
                                "Charged twice for the same service", 
                                SupportTicket.Priority.MEDIUM, 
                                SupportTicket.Category.BILLING, 
                                "user3@example.com"));
        
        tickets.add(createTicket("Security Breach", 
                                "Unauthorized access detected in my account", 
                                SupportTicket.Priority.CRITICAL, 
                                SupportTicket.Category.SECURITY, 
                                "user4@example.com"));
        
        tickets.add(createTicket("General Question", 
                                "How do I use the new feature?", 
                                SupportTicket.Priority.LOW, 
                                SupportTicket.Category.GENERAL, 
                                "user5@example.com"));
        
        tickets.add(createTicket("Critical System Error", 
                                "Entire system is down for our company", 
                                SupportTicket.Priority.CRITICAL, 
                                SupportTicket.Category.TECHNICAL, 
                                "admin@company.com"));
        
        // Process all tickets
        System.out.println("\n--- Processing " + tickets.size() + " support tickets ---");
        
        for (SupportTicket ticket : tickets) {
            boolean processed = processTicket(ticket);
            
            if (processed) {
                System.out.println("📊 Resolution: " + ticket.getResolution());
                System.out.println("⏱️ Resolved at: " + ticket.getResolvedAt());
            }
            
            System.out.println("" + "-".repeat(60));
        }
        
        // Show summary
        System.out.println("\n📈 === PROCESSING SUMMARY ===");
        long resolvedCount = tickets.stream().mapToLong(t -> t.isResolved() ? 1 : 0).sum();
        System.out.println("Total tickets: " + tickets.size());
        System.out.println("Resolved tickets: " + resolvedCount);
        System.out.println("Resolution rate: " + (resolvedCount * 100 / tickets.size()) + "%");
        
        // Show handler distribution
        System.out.println("\n👥 Handler Distribution:");
        tickets.stream()
                .filter(SupportTicket::isResolved)
                .collect(java.util.stream.Collectors.groupingBy(
                        SupportTicket::getHandledBy,
                        java.util.stream.Collectors.counting()))
                .forEach((handler, count) -> 
                        System.out.println("  " + handler + ": " + count + " tickets"));
        
        System.out.println("\n🔗 === DEMO COMPLETED ===");
    }
    
    public SupportHandler getChainStart() {
        return chainStart;
    }
    
    // Method to rebuild chain with different configuration
    public void rebuildChain(List<SupportHandler> handlers) {
        if (handlers.isEmpty()) {
            return;
        }
        
        this.chainStart = handlers.get(0);
        
        for (int i = 0; i < handlers.size() - 1; i++) {
            handlers.get(i).setNextHandler(handlers.get(i + 1));
        }
        
        System.out.println("Chain rebuilt with " + handlers.size() + " handlers");
    }
}