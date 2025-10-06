package com.example.designpatterns.structural.adapter;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Adapter Pattern Implementation
 * Converting legacy payment system to work with new payment interface
 */

// Target interface that clients expect
interface PaymentProcessor {
    PaymentResult processPayment(String amount, String currency, String cardNumber);
}

@JsonIgnoreProperties(ignoreUnknown = true)
class PaymentResult {
    private boolean success;
    private String transactionId;
    private String message;
    private String gateway;
    
    public PaymentResult(boolean success, String transactionId, String message, String gateway) {
        this.success = success;
        this.transactionId = transactionId;
        this.message = message;
        this.gateway = gateway;
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getTransactionId() { return transactionId; }
    public String getMessage() { return message; }
    public String getGateway() { return gateway; }
    
    @Override
    public String toString() {
        return "PaymentResult{" +
                "success=" + success +
                ", transactionId='" + transactionId + '\'' +
                ", message='" + message + '\'' +
                ", gateway='" + gateway + '\'' +
                '}';
    }
}

// Legacy payment system (cannot be modified)
class LegacyPayPalSystem {
    public String makePayment(double amount, String card) {
        if (amount > 0 && card != null && card.length() >= 16) {
            return "PAYPAL_SUCCESS:TXN_" + System.currentTimeMillis();
        }
        return "PAYPAL_ERROR:INVALID_PAYMENT";
    }
    
    public boolean verifyCard(String cardNumber) {
        return cardNumber != null && cardNumber.length() >= 16;
    }
}

class LegacyStripeSystem {
    public boolean charge(String cardNum, String amt, String curr) {
        try {
            double amount = Double.parseDouble(amt);
            return amount > 0 && cardNum != null && cardNum.length() >= 16;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public String getLastTransactionId() {
        return "STRIPE_" + System.currentTimeMillis();
    }
}

// Adapters to make legacy systems work with new interface
@Component("paypalAdapter")
class PayPalAdapter implements PaymentProcessor {
    private final LegacyPayPalSystem payPalSystem;
    
    public PayPalAdapter() {
        this.payPalSystem = new LegacyPayPalSystem();
    }
    
    @Override
    public PaymentResult processPayment(String amount, String currency, String cardNumber) {
        try {
            double amt = Double.parseDouble(amount);
            String result = payPalSystem.makePayment(amt, cardNumber);
            
            if (result.startsWith("PAYPAL_SUCCESS")) {
                String txnId = result.split(":")[1];
                return new PaymentResult(true, txnId, 
                    "Payment processed successfully via PayPal", "PayPal");
            } else {
                return new PaymentResult(false, null, 
                    "Payment failed: " + result, "PayPal");
            }
        } catch (NumberFormatException e) {
            return new PaymentResult(false, null, 
                "Invalid amount format", "PayPal");
        }
    }
}

@Component("stripeAdapter")
class StripeAdapter implements PaymentProcessor {
    private final LegacyStripeSystem stripeSystem;
    
    public StripeAdapter() {
        this.stripeSystem = new LegacyStripeSystem();
    }
    
    @Override
    public PaymentResult processPayment(String amount, String currency, String cardNumber) {
        boolean success = stripeSystem.charge(cardNumber, amount, currency);
        
        if (success) {
            String txnId = stripeSystem.getLastTransactionId();
            return new PaymentResult(true, txnId, 
                "Payment processed successfully via Stripe", "Stripe");
        } else {
            return new PaymentResult(false, null, 
                "Payment failed - invalid card or amount", "Stripe");
        }
    }
}

// Modern payment system (already implements the interface)
@Component("modernPaymentProcessor")
class ModernPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult processPayment(String amount, String currency, String cardNumber) {
        try {
            double amt = Double.parseDouble(amount);
            if (amt > 0 && cardNumber != null && cardNumber.length() >= 16) {
                String txnId = "MODERN_" + System.currentTimeMillis();
                return new PaymentResult(true, txnId, 
                    "Payment processed via Modern Gateway", "Modern");
            } else {
                return new PaymentResult(false, null, 
                    "Invalid payment details", "Modern");
            }
        } catch (NumberFormatException e) {
            return new PaymentResult(false, null, 
                "Invalid amount format", "Modern");
        }
    }
}

// Service that uses different payment processors
@Component
public class PaymentService {
    private final java.util.Map<String, PaymentProcessor> processors;
    
    public PaymentService(java.util.Map<String, PaymentProcessor> processors) {
        this.processors = processors;
    }
    
    public PaymentResult processPayment(String gateway, String amount, String currency, String cardNumber) {
        PaymentProcessor processor = getProcessor(gateway);
        if (processor == null) {
            return new PaymentResult(false, null, 
                "Unsupported payment gateway: " + gateway, gateway);
        }
        
        System.out.println("Processing payment via " + gateway + " adapter/processor");
        return processor.processPayment(amount, currency, cardNumber);
    }
    
    private PaymentProcessor getProcessor(String gateway) {
        return switch (gateway.toLowerCase()) {
            case "paypal" -> processors.get("paypalAdapter");
            case "stripe" -> processors.get("stripeAdapter");
            case "modern" -> processors.get("modernPaymentProcessor");
            default -> null;
        };
    }
    
    public java.util.Map<String, PaymentProcessor> getAllProcessors() {
        return new java.util.HashMap<>(processors);
    }
}