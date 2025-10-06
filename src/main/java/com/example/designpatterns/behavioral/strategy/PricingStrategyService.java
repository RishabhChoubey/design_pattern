package com.example.designpatterns.behavioral.strategy;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * Strategy Pattern Implementation
 * Different pricing strategies for an e-commerce system
 */

// Strategy interface
interface PricingStrategy {
    double calculatePrice(double basePrice, int quantity, String customerType);
    String getStrategyName();
    String getDescription();
}

// Product model
@JsonIgnoreProperties(ignoreUnknown = true)
class Product {
    private String id;
    private String name;
    private double basePrice;
    private String category;
    
    public Product(String id, String name, double basePrice, String category) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.category = category;
    }
    
    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }
    public String getCategory() { return category; }
    
    @Override
    public String toString() {
        return "Product{id='" + id + "', name='" + name + "', basePrice=" + basePrice + ", category='" + category + "'}";
    }
}

// Order model
@JsonIgnoreProperties(ignoreUnknown = true)
class Order {
    private String orderId;
    private List<OrderItem> items;
    private String customerType;
    private double totalPrice;
    private String pricingStrategy;
    
    public Order(String orderId, String customerType) {
        this.orderId = orderId;
        this.customerType = customerType;
        this.items = new ArrayList<>();
    }
    
    public void addItem(Product product, int quantity) {
        items.add(new OrderItem(product, quantity));
    }
    
    // Getters and setters
    public String getOrderId() { return orderId; }
    public List<OrderItem> getItems() { return items; }
    public String getCustomerType() { return customerType; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getPricingStrategy() { return pricingStrategy; }
    public void setPricingStrategy(String pricingStrategy) { this.pricingStrategy = pricingStrategy; }
    
    @Override
    public String toString() {
        return "Order{orderId='" + orderId + "', items=" + items.size() + ", customerType='" + customerType + 
               "', totalPrice=" + totalPrice + ", strategy='" + pricingStrategy + "'}";
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class OrderItem {
    private Product product;
    private int quantity;
    private double calculatedPrice;
    
    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }
    
    // Getters and setters
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getCalculatedPrice() { return calculatedPrice; }
    public void setCalculatedPrice(double calculatedPrice) { this.calculatedPrice = calculatedPrice; }
    
    @Override
    public String toString() {
        return "OrderItem{product=" + product.getName() + ", quantity=" + quantity + ", price=" + calculatedPrice + "}";
    }
}

// Concrete Strategies
class RegularPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice, int quantity, String customerType) {
        return basePrice * quantity;
    }
    
    @Override
    public String getStrategyName() {
        return "Regular";
    }
    
    @Override
    public String getDescription() {
        return "Standard pricing - no discounts applied";
    }
}

class BulkDiscountStrategy implements PricingStrategy {
    private final Map<Integer, Double> discountTiers;
    
    public BulkDiscountStrategy() {
        discountTiers = new HashMap<>();
        discountTiers.put(10, 0.05);  // 5% for 10+ items
        discountTiers.put(25, 0.10);  // 10% for 25+ items
        discountTiers.put(50, 0.15);  // 15% for 50+ items
        discountTiers.put(100, 0.20); // 20% for 100+ items
    }
    
    @Override
    public double calculatePrice(double basePrice, int quantity, String customerType) {
        double totalPrice = basePrice * quantity;
        double discount = getDiscountForQuantity(quantity);
        double discountAmount = totalPrice * discount;
        
        System.out.println("Bulk discount applied: " + (discount * 100) + "% for " + quantity + " items");
        return totalPrice - discountAmount;
    }
    
    private double getDiscountForQuantity(int quantity) {
        return discountTiers.entrySet().stream()
                .filter(entry -> quantity >= entry.getKey())
                .mapToDouble(Map.Entry::getValue)
                .max()
                .orElse(0.0);
    }
    
    @Override
    public String getStrategyName() {
        return "Bulk Discount";
    }
    
    @Override
    public String getDescription() {
        return "Volume-based discounts: 5% (10+), 10% (25+), 15% (50+), 20% (100+)";
    }
}

class VIPCustomerStrategy implements PricingStrategy {
    private final double vipDiscountRate = 0.15; // 15% discount for VIP
    private final double regularDiscountRate = 0.05; // 5% for premium customers
    
    @Override
    public double calculatePrice(double basePrice, int quantity, String customerType) {
        double totalPrice = basePrice * quantity;
        double discountRate = getDiscountRate(customerType);
        double discountAmount = totalPrice * discountRate;
        
        System.out.println("Customer discount applied: " + (discountRate * 100) + "% for " + customerType + " customer");
        return totalPrice - discountAmount;
    }
    
    private double getDiscountRate(String customerType) {
        return switch (customerType.toUpperCase()) {
            case "VIP" -> vipDiscountRate;
            case "PREMIUM" -> regularDiscountRate;
            default -> 0.0;
        };
    }
    
    @Override
    public String getStrategyName() {
        return "VIP Customer";
    }
    
    @Override
    public String getDescription() {
        return "Customer tier discounts: VIP (15%), Premium (5%), Regular (0%)";
    }
}

class SeasonalPromotionStrategy implements PricingStrategy {
    private final String season;
    private final List<String> promotionalCategories;
    private final double discountRate;
    
    public SeasonalPromotionStrategy(String season, List<String> categories, double discountRate) {
        this.season = season;
        this.promotionalCategories = new ArrayList<>(categories);
        this.discountRate = discountRate;
    }
    
    @Override
    public double calculatePrice(double basePrice, int quantity, String customerType) {
        double totalPrice = basePrice * quantity;
        
        // For simplicity, we'll apply discount to all items in this example
        // In real implementation, you'd check product category
        double discountAmount = totalPrice * discountRate;
        
        System.out.println("Seasonal promotion applied: " + (discountRate * 100) + "% for " + season + " season");
        return totalPrice - discountAmount;
    }
    
    @Override
    public String getStrategyName() {
        return season + " Promotion";
    }
    
    @Override
    public String getDescription() {
        return season + " seasonal discount of " + (discountRate * 100) + "% on selected categories";
    }
}

class CombinedStrategy implements PricingStrategy {
    private final List<PricingStrategy> strategies;
    
    public CombinedStrategy(List<PricingStrategy> strategies) {
        this.strategies = new ArrayList<>(strategies);
    }
    
    @Override
    public double calculatePrice(double basePrice, int quantity, String customerType) {
        double currentPrice = basePrice * quantity;
        
        System.out.println("Applying combined pricing strategies:");
        for (PricingStrategy strategy : strategies) {
            double newPrice = strategy.calculatePrice(currentPrice / quantity, quantity, customerType);
            double discount = currentPrice - newPrice;
            if (discount > 0) {
                System.out.println("  - " + strategy.getStrategyName() + ": -$" + String.format("%.2f", discount));
                currentPrice = newPrice;
            }
        }
        
        return currentPrice;
    }
    
    @Override
    public String getStrategyName() {
        return "Combined (" + strategies.size() + " strategies)";
    }
    
    @Override
    public String getDescription() {
        return "Combination of multiple pricing strategies";
    }
}

// Context class
class PricingContext {
    private PricingStrategy strategy;
    
    public PricingContext(PricingStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }
    
    public double calculateTotalPrice(Order order) {
        double totalPrice = 0.0;
        
        System.out.println("Calculating price using: " + strategy.getStrategyName());
        System.out.println("Strategy: " + strategy.getDescription());
        
        for (OrderItem item : order.getItems()) {
            double itemPrice = strategy.calculatePrice(
                item.getProduct().getBasePrice(), 
                item.getQuantity(), 
                order.getCustomerType()
            );
            item.setCalculatedPrice(itemPrice);
            totalPrice += itemPrice;
            
            System.out.println("  " + item.getProduct().getName() + 
                             " x" + item.getQuantity() + 
                             " = $" + String.format("%.2f", itemPrice));
        }
        
        order.setTotalPrice(totalPrice);
        order.setPricingStrategy(strategy.getStrategyName());
        
        return totalPrice;
    }
}

// Service to manage pricing strategies
@Component
public class PricingStrategyService {
    private final Map<String, PricingStrategy> strategies;
    
    public PricingStrategyService() {
        this.strategies = new HashMap<>();
        initializeStrategies();
    }
    
    private void initializeStrategies() {
        strategies.put("regular", new RegularPricingStrategy());
        strategies.put("bulk", new BulkDiscountStrategy());
        strategies.put("vip", new VIPCustomerStrategy());
        strategies.put("summer", new SeasonalPromotionStrategy("Summer", 
            List.of("ELECTRONICS", "CLOTHING"), 0.12));
        strategies.put("holiday", new SeasonalPromotionStrategy("Holiday", 
            List.of("TOYS", "ELECTRONICS"), 0.20));
    }
    
    public PricingStrategy getStrategy(String strategyName) {
        return strategies.get(strategyName.toLowerCase());
    }
    
    public PricingStrategy createCombinedStrategy(List<String> strategyNames) {
        List<PricingStrategy> combinedStrategies = new ArrayList<>();
        for (String name : strategyNames) {
            PricingStrategy strategy = getStrategy(name);
            if (strategy != null) {
                combinedStrategies.add(strategy);
            }
        }
        return new CombinedStrategy(combinedStrategies);
    }
    
    public Map<String, PricingStrategy> getAllStrategies() {
        return new HashMap<>(strategies);
    }
    
    public Order processOrder(String orderId, String customerType, String strategyName) {
        Order order = new Order(orderId, customerType);
        
        // Add sample products
        order.addItem(new Product("P1", "Laptop", 999.99, "ELECTRONICS"), 2);
        order.addItem(new Product("P2", "Mouse", 29.99, "ELECTRONICS"), 5);
        order.addItem(new Product("P3", "Keyboard", 79.99, "ELECTRONICS"), 3);
        
        // Apply pricing strategy
        PricingStrategy strategy = getStrategy(strategyName);
        if (strategy == null) {
            strategy = getStrategy("regular"); // Default strategy
        }
        
        PricingContext context = new PricingContext(strategy);
        double totalPrice = context.calculateTotalPrice(order);
        
        System.out.println("Order processed: " + order);
        System.out.println("Total price: $" + String.format("%.2f", totalPrice));
        
        return order;
    }
    
    public void demonstrateStrategies() {
        System.out.println("\n💰 === PRICING STRATEGY DEMONSTRATION ===");
        
        // Create a sample order
        Order sampleOrder = new Order("ORD-001", "VIP");
        sampleOrder.addItem(new Product("LAPTOP-001", "Gaming Laptop", 1299.99, "ELECTRONICS"), 15);
        sampleOrder.addItem(new Product("MOUSE-001", "Wireless Mouse", 49.99, "ELECTRONICS"), 30);
        
        System.out.println("Sample Order: Gaming Laptop x15, Wireless Mouse x30");
        System.out.println("Customer Type: VIP");
        System.out.println("\n--- Comparing Different Pricing Strategies ---");
        
        // Test different strategies
        for (Map.Entry<String, PricingStrategy> entry : strategies.entrySet()) {
            System.out.println("\n🏷️ " + entry.getKey().toUpperCase() + " STRATEGY:");
            PricingContext context = new PricingContext(entry.getValue());
            
            // Create a fresh order for each strategy
            Order testOrder = new Order("TEST-" + entry.getKey(), "VIP");
            testOrder.addItem(new Product("LAPTOP-001", "Gaming Laptop", 1299.99, "ELECTRONICS"), 15);
            testOrder.addItem(new Product("MOUSE-001", "Wireless Mouse", 49.99, "ELECTRONICS"), 30);
            
            double price = context.calculateTotalPrice(testOrder);
            System.out.println("Final Total: $" + String.format("%.2f", price));
        }
        
        // Test combined strategy
        System.out.println("\n🎯 COMBINED STRATEGY (Bulk + VIP):");
        PricingStrategy combined = createCombinedStrategy(List.of("bulk", "vip"));
        PricingContext context = new PricingContext(combined);
        
        Order combinedOrder = new Order("COMBINED-001", "VIP");
        combinedOrder.addItem(new Product("LAPTOP-001", "Gaming Laptop", 1299.99, "ELECTRONICS"), 15);
        combinedOrder.addItem(new Product("MOUSE-001", "Wireless Mouse", 49.99, "ELECTRONICS"), 30);
        
        double combinedPrice = context.calculateTotalPrice(combinedOrder);
        System.out.println("Final Total: $" + String.format("%.2f", combinedPrice));
        
        System.out.println("\n💰 === DEMONSTRATION COMPLETED ===");
    }
}