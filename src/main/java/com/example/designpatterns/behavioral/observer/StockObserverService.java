package com.example.designpatterns.behavioral.observer;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer Pattern Implementation
 * Traditional Observer Pattern + Spring Boot Event Publishing System
 * Demonstrates both approaches: custom observer and Spring's @EventListener
 */

// Spring Boot Event Classes
@JsonIgnoreProperties(ignoreUnknown = true)
class StockPriceUpdatedEvent {
    private final String symbol;
    private final double currentPrice;
    private final double previousPrice;
    private final double changeAmount;
    private final double changePercentage;
    private final LocalDateTime timestamp;
    
    public StockPriceUpdatedEvent(String symbol, double currentPrice, double previousPrice) {
        this.symbol = symbol;
        this.currentPrice = currentPrice;
        this.previousPrice = previousPrice;
        this.changeAmount = currentPrice - previousPrice;
        this.changePercentage = previousPrice != 0 ? ((currentPrice - previousPrice) / previousPrice) * 100 : 0;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters
    public String getSymbol() { return symbol; }
    public double getCurrentPrice() { return currentPrice; }
    public double getPreviousPrice() { return previousPrice; }
    public double getChangeAmount() { return changeAmount; }
    public double getChangePercentage() { return changePercentage; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "StockPriceUpdatedEvent{" +
                "symbol='" + symbol + '\'' +
                ", currentPrice=" + currentPrice +
                ", changeAmount=" + changeAmount +
                ", timestamp=" + timestamp +
                '}';
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class StockAddedEvent {
    private final String symbol;
    private final double initialPrice;
    private final LocalDateTime timestamp;
    
    public StockAddedEvent(String symbol, double initialPrice) {
        this.symbol = symbol;
        this.initialPrice = initialPrice;
        this.timestamp = LocalDateTime.now();
    }
    
    public String getSymbol() { return symbol; }
    public double getInitialPrice() { return initialPrice; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "StockAddedEvent{symbol='" + symbol + "', initialPrice=" + initialPrice + "}";
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class MarketOpenEvent {
    private final LocalDateTime timestamp;
    private final String marketName;
    
    public MarketOpenEvent(String marketName) {
        this.marketName = marketName;
        this.timestamp = LocalDateTime.now();
    }
    
    public String getMarketName() { return marketName; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "MarketOpenEvent{marketName='" + marketName + "', timestamp=" + timestamp + "}";
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class MarketCloseEvent {
    private final LocalDateTime timestamp;
    private final String marketName;
    private final int totalTransactions;
    
    public MarketCloseEvent(String marketName, int totalTransactions) {
        this.marketName = marketName;
        this.totalTransactions = totalTransactions;
        this.timestamp = LocalDateTime.now();
    }
    
    public String getMarketName() { return marketName; }
    public int getTotalTransactions() { return totalTransactions; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "MarketCloseEvent{marketName='" + marketName + "', totalTransactions=" + totalTransactions + "}";
    }
}

// Subject interface
interface Subject {
    void registerObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers();
}

// Observer interface
interface Observer {
    void update(String symbol, double price, double change, LocalDateTime timestamp);
    String getObserverType();
    String getName();
}

// Stock data model
@JsonIgnoreProperties(ignoreUnknown = true)
class StockData {
    private String symbol;
    private double currentPrice;
    private double previousPrice;
    private LocalDateTime lastUpdate;
    
    public StockData(String symbol, double initialPrice) {
        this.symbol = symbol;
        this.currentPrice = initialPrice;
        this.previousPrice = initialPrice;
        this.lastUpdate = LocalDateTime.now();
    }
    
    public void updatePrice(double newPrice) {
        this.previousPrice = this.currentPrice;
        this.currentPrice = newPrice;
        this.lastUpdate = LocalDateTime.now();
    }
    
    public double getChangeAmount() {
        return currentPrice - previousPrice;
    }
    
    public double getChangePercentage() {
        return previousPrice != 0 ? ((currentPrice - previousPrice) / previousPrice) * 100 : 0;
    }
    
    // Getters
    public String getSymbol() { return symbol; }
    public double getCurrentPrice() { return currentPrice; }
    public double getPreviousPrice() { return previousPrice; }
    public LocalDateTime getLastUpdate() { return lastUpdate; }
    
    @Override
    public String toString() {
        return "StockData{" +
                "symbol='" + symbol + '\'' +
                ", currentPrice=" + currentPrice +
                ", previousPrice=" + previousPrice +
                ", change=" + getChangeAmount() +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}

// Spring Boot Event-Driven Stock Market
@Service
class SpringStockMarket {
    private final ApplicationEventPublisher eventPublisher;
    private final List<StockData> stocks;
    private int transactionCount = 0;
    
    @Autowired
    public SpringStockMarket(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
        this.stocks = new ArrayList<>();
        
        // Initialize with some stocks
        stocks.add(new StockData("AAPL", 150.00));
        stocks.add(new StockData("GOOGL", 2800.00));
        stocks.add(new StockData("MSFT", 300.00));
        stocks.add(new StockData("TSLA", 800.00));
        
        System.out.println("SpringStockMarket initialized with Spring Event Publishing");
    }
    
    public void openMarket() {
        System.out.println("🏛️ Opening stock market...");
        eventPublisher.publishEvent(new MarketOpenEvent("NYSE"));
    }
    
    public void closeMarket() {
        System.out.println("🏛️ Closing stock market...");
        eventPublisher.publishEvent(new MarketCloseEvent("NYSE", transactionCount));
    }
    
    public void updateStockPrice(String symbol, double newPrice) {
        for (StockData stock : stocks) {
            if (stock.getSymbol().equals(symbol)) {
                double oldPrice = stock.getCurrentPrice();
                stock.updatePrice(newPrice);
                transactionCount++;
                
                System.out.println("📈 Stock price updated: " + symbol + " from $" + oldPrice + " to $" + newPrice);
                
                // Publish Spring Boot event
                StockPriceUpdatedEvent event = new StockPriceUpdatedEvent(symbol, newPrice, oldPrice);
                eventPublisher.publishEvent(event);
                break;
            }
        }
    }
    
    public void addStock(String symbol, double initialPrice) {
        stocks.add(new StockData(symbol, initialPrice));
        System.out.println("➕ Added new stock: " + symbol + " at $" + initialPrice);
        
        // Publish Spring Boot event
        eventPublisher.publishEvent(new StockAddedEvent(symbol, initialPrice));
    }
    
    public List<StockData> getAllStocks() {
        return new ArrayList<>(stocks);
    }
    
    public int getTransactionCount() {
        return transactionCount;
    }
}

// Spring Boot Event Listeners (Modern Observer Pattern)
@Component
class SpringEmailAlertListener {
    private final String email = "alerts@stockmarket.com";
    private final double alertThreshold = 5.0;
    
    @EventListener
    public void handleStockPriceUpdate(StockPriceUpdatedEvent event) {
        if (Math.abs(event.getChangeAmount()) >= alertThreshold) {
            String direction = event.getChangeAmount() > 0 ? "increased" : "decreased";
            System.out.println("📧 SPRING EMAIL ALERT to " + email + ": " +
                             event.getSymbol() + " has " + direction + " by $" + 
                             String.format("%.2f", Math.abs(event.getChangeAmount())) +
                             " to $" + String.format("%.2f", event.getCurrentPrice()));
        }
    }
    
    @EventListener
    public void handleMarketOpen(MarketOpenEvent event) {
        System.out.println("📧 EMAIL: Market " + event.getMarketName() + " opened at " + event.getTimestamp());
    }
    
    @EventListener
    public void handleMarketClose(MarketCloseEvent event) {
        System.out.println("📧 EMAIL: Market " + event.getMarketName() + " closed with " + 
                         event.getTotalTransactions() + " transactions");
    }
}

@Component
class SpringSMSAlertListener {
    private final String phoneNumber = "+1-555-SPRING";
    private final double urgentThreshold = 10.0;
    
    @EventListener
    @Async // Demonstrate async event handling
    public void handleStockPriceUpdate(StockPriceUpdatedEvent event) {
        if (Math.abs(event.getChangeAmount()) >= urgentThreshold) {
            String direction = event.getChangeAmount() > 0 ? "SURGED" : "DROPPED";
            System.out.println("📱 SPRING SMS ALERT to " + phoneNumber + ": " +
                             "URGENT! " + event.getSymbol() + " " + direction + " by $" + 
                             String.format("%.2f", Math.abs(event.getChangeAmount())) +
                             " to $" + String.format("%.2f", event.getCurrentPrice()));
        }
    }
}

@Component
class SpringPortfolioListener {
    private final List<String> trackedSymbols = List.of("AAPL", "GOOGL", "MSFT");
    private final java.util.Map<String, Double> portfolio = new java.util.concurrent.ConcurrentHashMap<>();
    
    @EventListener
    public void handleStockPriceUpdate(StockPriceUpdatedEvent event) {
        if (trackedSymbols.contains(event.getSymbol())) {
            portfolio.put(event.getSymbol(), event.getCurrentPrice());
            System.out.println("📊 SPRING PORTFOLIO UPDATE: " +
                             event.getSymbol() + " = $" + String.format("%.2f", event.getCurrentPrice()) + 
                             " (change: " + (event.getChangeAmount() >= 0 ? "+" : "") + 
                             String.format("%.2f", event.getChangeAmount()) + ")");
        }
    }
    
    @EventListener
    public void handleStockAdded(StockAddedEvent event) {
        if (trackedSymbols.contains(event.getSymbol())) {
            portfolio.put(event.getSymbol(), event.getInitialPrice());
            System.out.println("📊 PORTFOLIO: Added new stock " + event.getSymbol() + 
                             " to portfolio at $" + event.getInitialPrice());
        }
    }
    
    public java.util.Map<String, Double> getPortfolio() {
        return new java.util.HashMap<>(portfolio);
    }
}

@Component
class SpringTradingBotListener {
    private final String botName = "Spring Trading Bot";
    private final double buyThreshold = -5.0;
    private final double sellThreshold = 8.0;
    
    @EventListener
    public void handleStockPriceUpdate(StockPriceUpdatedEvent event) {
        if (event.getChangeAmount() <= buyThreshold) {
            System.out.println("🤖 SPRING TRADING BOT [" + botName + "] - BUY SIGNAL: " +
                             "Buying " + event.getSymbol() + " at $" + 
                             String.format("%.2f", event.getCurrentPrice()) + 
                             " (dropped by $" + String.format("%.2f", Math.abs(event.getChangeAmount())) + ")");
        } else if (event.getChangeAmount() >= sellThreshold) {
            System.out.println("🤖 SPRING TRADING BOT [" + botName + "] - SELL SIGNAL: " +
                             "Selling " + event.getSymbol() + " at $" + 
                             String.format("%.2f", event.getCurrentPrice()) + 
                             " (gained $" + String.format("%.2f", event.getChangeAmount()) + ")");
        }
    }
}

@Component
class SpringAuditListener {
    private final List<String> auditLog = new java.util.concurrent.CopyOnWriteArrayList<>();
    
    @EventListener
    public void handleStockPriceUpdate(StockPriceUpdatedEvent event) {
        String logEntry = String.format("%s - %s: $%.2f (change: %+.2f)", 
                                       event.getTimestamp(), 
                                       event.getSymbol(), 
                                       event.getCurrentPrice(), 
                                       event.getChangeAmount());
        auditLog.add(logEntry);
        System.out.println("📝 SPRING AUDIT LOG: " + logEntry);
    }
    
    @EventListener
    public void handleMarketOpen(MarketOpenEvent event) {
        String logEntry = event.getTimestamp() + " - Market " + event.getMarketName() + " OPENED";
        auditLog.add(logEntry);
        System.out.println("📝 AUDIT: " + logEntry);
    }
    
    @EventListener
    public void handleMarketClose(MarketCloseEvent event) {
        String logEntry = event.getTimestamp() + " - Market " + event.getMarketName() + 
                         " CLOSED (Transactions: " + event.getTotalTransactions() + ")";
        auditLog.add(logEntry);
        System.out.println("📝 AUDIT: " + logEntry);
    }
    
    @EventListener
    public void handleStockAdded(StockAddedEvent event) {
        String logEntry = event.getTimestamp() + " - NEW STOCK: " + event.getSymbol() + 
                         " added at $" + event.getInitialPrice();
        auditLog.add(logEntry);
        System.out.println("📝 AUDIT: " + logEntry);
    }
    
    public List<String> getAuditLog() {
        return new ArrayList<>(auditLog);
    }
}

@Component
class SpringComplianceListener {
    private final double suspiciousChangeThreshold = 15.0; // 15% change
    
    @EventListener
    public void handleStockPriceUpdate(StockPriceUpdatedEvent event) {
        if (Math.abs(event.getChangePercentage()) >= suspiciousChangeThreshold) {
            System.out.println("⚠️ COMPLIANCE ALERT: Suspicious activity detected for " + 
                             event.getSymbol() + " - " + String.format("%.1f", event.getChangePercentage()) + 
                             "% change in single transaction!");
        }
    }
}

// Traditional Concrete Observers (for comparison with Spring Event Listeners)

// Concrete Subject - Traditional Stock Market
class TraditionalStockMarket implements Subject {
    private final List<Observer> observers;
    private final List<StockData> stocks;
    
    public TraditionalStockMarket() {
        this.observers = new CopyOnWriteArrayList<>(); // Thread-safe
        this.stocks = new ArrayList<>();
        
        // Initialize with some stocks
        stocks.add(new StockData("AAPL", 150.00));
        stocks.add(new StockData("GOOGL", 2800.00));
        stocks.add(new StockData("MSFT", 300.00));
        stocks.add(new StockData("TSLA", 800.00));
    }
    
    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
        System.out.println("Registered traditional observer: " + observer.getName() + " (" + observer.getObserverType() + ")");
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
        System.out.println("Removed traditional observer: " + observer.getName() + " (" + observer.getObserverType() + ")");
    }
    
    @Override
    public void notifyObservers() {
        for (StockData stock : stocks) {
            for (Observer observer : observers) {
                observer.update(stock.getSymbol(), stock.getCurrentPrice(), 
                              stock.getChangeAmount(), stock.getLastUpdate());
            }
        }
    }
    
    public void updateStockPrice(String symbol, double newPrice) {
        for (StockData stock : stocks) {
            if (stock.getSymbol().equals(symbol)) {
                double oldPrice = stock.getCurrentPrice();
                stock.updatePrice(newPrice);
                System.out.println("Traditional: Stock price updated: " + symbol + " from $" + oldPrice + " to $" + newPrice);
                
                // Notify specific stock observers
                for (Observer observer : observers) {
                    observer.update(stock.getSymbol(), stock.getCurrentPrice(), 
                                  stock.getChangeAmount(), stock.getLastUpdate());
                }
                break;
            }
        }
    }
    
    public List<StockData> getAllStocks() {
        return new ArrayList<>(stocks);
    }
    
    public void addStock(String symbol, double initialPrice) {
        stocks.add(new StockData(symbol, initialPrice));
        System.out.println("Traditional: Added new stock: " + symbol + " at $" + initialPrice);
    }
}
class EmailAlertObserver implements Observer {
    private final String name;
    private final String email;
    private final double alertThreshold;
    
    public EmailAlertObserver(String name, String email, double alertThreshold) {
        this.name = name;
        this.email = email;
        this.alertThreshold = alertThreshold;
    }
    
    @Override
    public void update(String symbol, double price, double change, LocalDateTime timestamp) {
        if (Math.abs(change) >= alertThreshold) {
            String direction = change > 0 ? "increased" : "decreased";
            System.out.println("📧 EMAIL ALERT to " + email + ": " +
                             symbol + " has " + direction + " by $" + Math.abs(change) +
                             " to $" + price + " at " + timestamp);
        }
    }
    
    @Override
    public String getObserverType() {
        return "Email Alert";
    }
    
    @Override
    public String getName() {
        return name;
    }
}

class SMSAlertObserver implements Observer {
    private final String name;
    private final String phoneNumber;
    private final double urgentThreshold;
    
    public SMSAlertObserver(String name, String phoneNumber, double urgentThreshold) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.urgentThreshold = urgentThreshold;
    }
    
    @Override
    public void update(String symbol, double price, double change, LocalDateTime timestamp) {
        if (Math.abs(change) >= urgentThreshold) {
            String direction = change > 0 ? "SURGED" : "DROPPED";
            System.out.println("📱 SMS ALERT to " + phoneNumber + ": " +
                             "URGENT! " + symbol + " " + direction + " by $" + Math.abs(change) +
                             " to $" + price);
        }
    }
    
    @Override
    public String getObserverType() {
        return "SMS Alert";
    }
    
    @Override
    public String getName() {
        return name;
    }
}

class PortfolioTrackerObserver implements Observer {
    private final String name;
    private final List<String> trackedSymbols;
    private final java.util.Map<String, Double> portfolio;
    
    public PortfolioTrackerObserver(String name, List<String> trackedSymbols) {
        this.name = name;
        this.trackedSymbols = new ArrayList<>(trackedSymbols);
        this.portfolio = new java.util.HashMap<>();
    }
    
    @Override
    public void update(String symbol, double price, double change, LocalDateTime timestamp) {
        if (trackedSymbols.contains(symbol)) {
            portfolio.put(symbol, price);
            System.out.println("📊 PORTFOLIO UPDATE for " + name + ": " +
                             symbol + " = $" + price + " (change: " + 
                             (change >= 0 ? "+" : "") + change + ")");
        }
    }
    
    @Override
    public String getObserverType() {
        return "Portfolio Tracker";
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    public java.util.Map<String, Double> getPortfolio() {
        return new java.util.HashMap<>(portfolio);
    }
}

class TradingBotObserver implements Observer {
    private final String name;
    private final String strategy;
    private final double buyThreshold;
    private final double sellThreshold;
    
    public TradingBotObserver(String name, String strategy, double buyThreshold, double sellThreshold) {
        this.name = name;
        this.strategy = strategy;
        this.buyThreshold = buyThreshold;
        this.sellThreshold = sellThreshold;
    }
    
    @Override
    public void update(String symbol, double price, double change, LocalDateTime timestamp) {
        if (change <= buyThreshold) {
            System.out.println("🤖 TRADING BOT [" + name + "] - BUY SIGNAL: " +
                             "Buying " + symbol + " at $" + price + " (dropped by $" + Math.abs(change) + ")");
        } else if (change >= sellThreshold) {
            System.out.println("🤖 TRADING BOT [" + name + "] - SELL SIGNAL: " +
                             "Selling " + symbol + " at $" + price + " (gained $" + change + ")");
        }
    }
    
    @Override
    public String getObserverType() {
        return "Trading Bot";
    }
    
    @Override
    public String getName() {
        return name;
    }
}

class LoggingObserver implements Observer {
    private final String name;
    private final List<String> logEntries;
    
    public LoggingObserver(String name) {
        this.name = name;
        this.logEntries = new ArrayList<>();
    }
    
    @Override
    public void update(String symbol, double price, double change, LocalDateTime timestamp) {
        String logEntry = timestamp + " - " + symbol + ": $" + price + " (change: " + 
                         (change >= 0 ? "+" : "") + change + ")";
        logEntries.add(logEntry);
        System.out.println("📝 LOG: " + logEntry);
    }
    
    @Override
    public String getObserverType() {
        return "Logger";
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    public List<String> getLogEntries() {
        return new ArrayList<>(logEntries);
    }
}

// Service to manage both traditional and Spring Boot observer patterns
@Component
public class StockObserverService {
    private final SpringStockMarket springStockMarket;
    private TraditionalStockMarket traditionalStockMarket;
    
    @Autowired
    public StockObserverService(SpringStockMarket springStockMarket) {
        this.springStockMarket = springStockMarket;
        this.traditionalStockMarket = new TraditionalStockMarket();
    }
    
    // Spring Boot Event-Driven Methods
    public SpringStockMarket getSpringStockMarket() {
        return springStockMarket;
    }
    
    public void demonstrateSpringEventDriven() {
        System.out.println("\n🌱 === SPRING BOOT EVENT-DRIVEN OBSERVER PATTERN ===");
        
        // Open market
        springStockMarket.openMarket();
        
        // Add a new stock
        springStockMarket.addStock("NVDA", 450.00);
        
        // Simulate price changes - Spring Event Listeners will respond automatically
        System.out.println("\n📈 === SPRING EVENT-DRIVEN PRICE UPDATES ===");
        springStockMarket.updateStockPrice("AAPL", 155.50);
        springStockMarket.updateStockPrice("GOOGL", 2795.00);
        springStockMarket.updateStockPrice("MSFT", 308.75);
        springStockMarket.updateStockPrice("TSLA", 785.00);
        springStockMarket.updateStockPrice("NVDA", 465.00);
        
        System.out.println("\n📉 === MORE SPRING EVENT UPDATES ===");
        springStockMarket.updateStockPrice("AAPL", 140.25); // Significant drop
        springStockMarket.updateStockPrice("GOOGL", 2820.50);
        springStockMarket.updateStockPrice("NVDA", 480.00); // Good gain
        
        // Close market
        springStockMarket.closeMarket();
        
        System.out.println("\n🌱 === SPRING EVENT-DRIVEN DEMO COMPLETED ===");
    }
    
    // Traditional Observer Pattern Methods (for comparison)
    public TraditionalStockMarket getTraditionalStockMarket() {
        return traditionalStockMarket;
    }
    
    public Observer createEmailAlertObserver(String name, String email, double threshold) {
        return new EmailAlertObserver(name, email, threshold);
    }
    
    public Observer createSMSAlertObserver(String name, String phone, double threshold) {
        return new SMSAlertObserver(name, phone, threshold);
    }
    
    public Observer createPortfolioTracker(String name, List<String> symbols) {
        return new PortfolioTrackerObserver(name, symbols);
    }
    
    public Observer createTradingBot(String name, String strategy, double buyThreshold, double sellThreshold) {
        return new TradingBotObserver(name, strategy, buyThreshold, sellThreshold);
    }
    
    public Observer createLogger(String name) {
        return new LoggingObserver(name);
    }
    
    public void demonstrateTraditionalObserver() {
        System.out.println("\n🔗 === TRADITIONAL OBSERVER PATTERN ===");
        
        // Create and register various observers
        Observer emailAlert = createEmailAlertObserver("John Doe", "john@example.com", 5.0);
        Observer smsAlert = createSMSAlertObserver("Jane Smith", "+1-555-0123", 10.0);
        Observer portfolio = createPortfolioTracker("Tech Portfolio", List.of("AAPL", "GOOGL", "MSFT"));
        Observer tradingBot = createTradingBot("Momentum Bot", "momentum", -5.0, 8.0);
        Observer logger = createLogger("Market Logger");
        
        traditionalStockMarket.registerObserver(emailAlert);
        traditionalStockMarket.registerObserver(smsAlert);
        traditionalStockMarket.registerObserver(portfolio);
        traditionalStockMarket.registerObserver(tradingBot);
        traditionalStockMarket.registerObserver(logger);
        
        // Simulate price changes
        System.out.println("\n📈 === TRADITIONAL PRICE UPDATES ===");
        traditionalStockMarket.updateStockPrice("AAPL", 155.50);
        traditionalStockMarket.updateStockPrice("GOOGL", 2795.00);
        traditionalStockMarket.updateStockPrice("MSFT", 308.75);
        traditionalStockMarket.updateStockPrice("TSLA", 785.00);
        
        System.out.println("\n📉 === MORE TRADITIONAL UPDATES ===");
        traditionalStockMarket.updateStockPrice("AAPL", 148.25);
        traditionalStockMarket.updateStockPrice("GOOGL", 2820.50);
        
        System.out.println("\n🔗 === TRADITIONAL OBSERVER DEMO COMPLETED ===");
    }
    
    // Combined demonstration
    public void demonstrateBothApproaches() {
        System.out.println("\n🔄 === COMPARING OBSERVER PATTERN IMPLEMENTATIONS ===");
        
        System.out.println("\n1️⃣ Traditional Observer Pattern:");
        System.out.println("   - Manual observer registration");
        System.out.println("   - Direct method calls");
        System.out.println("   - Tight coupling between subject and observers");
        demonstrateTraditionalObserver();
        
        System.out.println("\n" + "=".repeat(80));
        
        System.out.println("\n2️⃣ Spring Boot Event-Driven Pattern:");
        System.out.println("   - Automatic observer registration via @EventListener");
        System.out.println("   - Loose coupling via ApplicationEventPublisher");
        System.out.println("   - Support for async processing with @Async");
        System.out.println("   - Type-safe event handling");
        demonstrateSpringEventDriven();
        
        System.out.println("\n🔄 === COMPARISON COMPLETED ===");
        System.out.println("\nSpring Boot Advantages:");
        System.out.println("✅ Automatic dependency injection");
        System.out.println("✅ Loose coupling via events");
        System.out.println("✅ Type safety");
        System.out.println("✅ Async support");
        System.out.println("✅ No manual observer management");
        System.out.println("✅ Better testability");
    }
}