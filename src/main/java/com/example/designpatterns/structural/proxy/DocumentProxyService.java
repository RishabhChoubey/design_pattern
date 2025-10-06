package com.example.designpatterns.structural.proxy;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Proxy Pattern Implementation
 * Different types of proxies: Virtual, Protection, Caching, and Logging
 */

// Subject interface
interface DocumentService {
    String loadDocument(String documentId);
    boolean saveDocument(String documentId, String content);
    boolean deleteDocument(String documentId);
    List<String> listDocuments();
}

// Real subject - expensive to create and use
class RealDocumentService implements DocumentService {
    private final Map<String, String> documents;
    
    public RealDocumentService() {
        System.out.println("RealDocumentService: Initializing expensive document service...");
        this.documents = new HashMap<>();
        // Simulate expensive initialization
        try {
            Thread.sleep(1000); // Simulate startup time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Preload some documents
        documents.put("doc1", "Content of document 1");
        documents.put("doc2", "Content of document 2");
        documents.put("doc3", "Content of document 3");
        System.out.println("RealDocumentService: Initialization completed");
    }
    
    @Override
    public String loadDocument(String documentId) {
        System.out.println("RealDocumentService: Loading document " + documentId);
        // Simulate network delay
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return documents.get(documentId);
    }
    
    @Override
    public boolean saveDocument(String documentId, String content) {
        System.out.println("RealDocumentService: Saving document " + documentId);
        documents.put(documentId, content);
        return true;
    }
    
    @Override
    public boolean deleteDocument(String documentId) {
        System.out.println("RealDocumentService: Deleting document " + documentId);
        return documents.remove(documentId) != null;
    }
    
    @Override
    public List<String> listDocuments() {
        System.out.println("RealDocumentService: Listing all documents");
        return new ArrayList<>(documents.keySet());
    }
}

// User class for access control
@JsonIgnoreProperties(ignoreUnknown = true)
class User {
    private String username;
    private String role;
    private boolean authenticated;
    
    public User(String username, String role, boolean authenticated) {
        this.username = username;
        this.role = role;
        this.authenticated = authenticated;
    }
    
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAuthenticated() { return authenticated; }
    
    @Override
    public String toString() {
        return "User{username='" + username + "', role='" + role + "', authenticated=" + authenticated + '}';
    }
}

// Virtual Proxy - delays creation of expensive object
class VirtualDocumentServiceProxy implements DocumentService {
    private RealDocumentService realService;
    
    private RealDocumentService getRealService() {
        if (realService == null) {
            System.out.println("VirtualProxy: Creating real document service...");
            realService = new RealDocumentService();
        }
        return realService;
    }
    
    @Override
    public String loadDocument(String documentId) {
        return getRealService().loadDocument(documentId);
    }
    
    @Override
    public boolean saveDocument(String documentId, String content) {
        return getRealService().saveDocument(documentId, content);
    }
    
    @Override
    public boolean deleteDocument(String documentId) {
        return getRealService().deleteDocument(documentId);
    }
    
    @Override
    public List<String> listDocuments() {
        return getRealService().listDocuments();
    }
}

// Protection Proxy - controls access based on user permissions
class ProtectionDocumentServiceProxy implements DocumentService {
    private final DocumentService realService;
    private final User currentUser;
    
    public ProtectionDocumentServiceProxy(DocumentService realService, User currentUser) {
        this.realService = realService;
        this.currentUser = currentUser;
    }
    
    @Override
    public String loadDocument(String documentId) {
        if (!currentUser.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }
        System.out.println("ProtectionProxy: Access granted for " + currentUser.getUsername() + " to load document");
        return realService.loadDocument(documentId);
    }
    
    @Override
    public boolean saveDocument(String documentId, String content) {
        if (!currentUser.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }
        if (!"ADMIN".equals(currentUser.getRole()) && !"EDITOR".equals(currentUser.getRole())) {
            throw new SecurityException("User does not have write permissions");
        }
        System.out.println("ProtectionProxy: Write access granted for " + currentUser.getUsername());
        return realService.saveDocument(documentId, content);
    }
    
    @Override
    public boolean deleteDocument(String documentId) {
        if (!currentUser.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }
        if (!"ADMIN".equals(currentUser.getRole())) {
            throw new SecurityException("Only admins can delete documents");
        }
        System.out.println("ProtectionProxy: Delete access granted for admin " + currentUser.getUsername());
        return realService.deleteDocument(documentId);
    }
    
    @Override
    public List<String> listDocuments() {
        if (!currentUser.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }
        System.out.println("ProtectionProxy: List access granted for " + currentUser.getUsername());
        return realService.listDocuments();
    }
}

// Caching Proxy - adds caching functionality
class CachingDocumentServiceProxy implements DocumentService {
    private final DocumentService realService;
    private final Map<String, String> cache;
    private final Map<String, LocalDateTime> cacheTimestamps;
    private final long cacheExpirationMinutes = 5;
    
    public CachingDocumentServiceProxy(DocumentService realService) {
        this.realService = realService;
        this.cache = new HashMap<>();
        this.cacheTimestamps = new HashMap<>();
    }
    
    @Override
    public String loadDocument(String documentId) {
        // Check cache first
        if (isCacheValid(documentId)) {
            System.out.println("CachingProxy: Cache hit for document " + documentId);
            return cache.get(documentId);
        }
        
        System.out.println("CachingProxy: Cache miss for document " + documentId);
        String content = realService.loadDocument(documentId);
        
        if (content != null) {
            cache.put(documentId, content);
            cacheTimestamps.put(documentId, LocalDateTime.now());
        }
        
        return content;
    }
    
    @Override
    public boolean saveDocument(String documentId, String content) {
        boolean result = realService.saveDocument(documentId, content);
        if (result) {
            // Update cache
            cache.put(documentId, content);
            cacheTimestamps.put(documentId, LocalDateTime.now());
            System.out.println("CachingProxy: Cache updated for document " + documentId);
        }
        return result;
    }
    
    @Override
    public boolean deleteDocument(String documentId) {
        boolean result = realService.deleteDocument(documentId);
        if (result) {
            // Remove from cache
            cache.remove(documentId);
            cacheTimestamps.remove(documentId);
            System.out.println("CachingProxy: Cache cleared for document " + documentId);
        }
        return result;
    }
    
    @Override
    public List<String> listDocuments() {
        return realService.listDocuments();
    }
    
    private boolean isCacheValid(String documentId) {
        if (!cache.containsKey(documentId)) {
            return false;
        }
        
        LocalDateTime cacheTime = cacheTimestamps.get(documentId);
        return cacheTime != null && 
               cacheTime.plusMinutes(cacheExpirationMinutes).isAfter(LocalDateTime.now());
    }
}

// Logging Proxy - adds logging functionality
class LoggingDocumentServiceProxy implements DocumentService {
    private final DocumentService realService;
    private final String serviceName;
    
    public LoggingDocumentServiceProxy(DocumentService realService, String serviceName) {
        this.realService = realService;
        this.serviceName = serviceName;
    }
    
    @Override
    public String loadDocument(String documentId) {
        logMethodCall("loadDocument", documentId);
        long startTime = System.currentTimeMillis();
        
        try {
            String result = realService.loadDocument(documentId);
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("loadDocument", documentId, "SUCCESS", duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("loadDocument", documentId, "ERROR: " + e.getMessage(), duration);
            throw e;
        }
    }
    
    @Override
    public boolean saveDocument(String documentId, String content) {
        logMethodCall("saveDocument", documentId);
        long startTime = System.currentTimeMillis();
        
        try {
            boolean result = realService.saveDocument(documentId, content);
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("saveDocument", documentId, result ? "SUCCESS" : "FAILED", duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("saveDocument", documentId, "ERROR: " + e.getMessage(), duration);
            throw e;
        }
    }
    
    @Override
    public boolean deleteDocument(String documentId) {
        logMethodCall("deleteDocument", documentId);
        long startTime = System.currentTimeMillis();
        
        try {
            boolean result = realService.deleteDocument(documentId);
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("deleteDocument", documentId, result ? "SUCCESS" : "FAILED", duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("deleteDocument", documentId, "ERROR: " + e.getMessage(), duration);
            throw e;
        }
    }
    
    @Override
    public List<String> listDocuments() {
        logMethodCall("listDocuments", "N/A");
        long startTime = System.currentTimeMillis();
        
        try {
            List<String> result = realService.listDocuments();
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("listDocuments", "N/A", "SUCCESS - " + result.size() + " documents", duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logMethodResult("listDocuments", "N/A", "ERROR: " + e.getMessage(), duration);
            throw e;
        }
    }
    
    private void logMethodCall(String method, String parameter) {
        System.out.println("LoggingProxy [" + serviceName + "]: Calling " + method + "(" + parameter + ") at " + LocalDateTime.now());
    }
    
    private void logMethodResult(String method, String parameter, String result, long duration) {
        System.out.println("LoggingProxy [" + serviceName + "]: " + method + "(" + parameter + ") - " + result + " (took " + duration + "ms)");
    }
}

// Service that demonstrates different proxy types
@Component
public class DocumentProxyService {
    
    public DocumentService createVirtualProxy() {
        return new VirtualDocumentServiceProxy();
    }
    
    public DocumentService createProtectionProxy(User user) {
        DocumentService baseService = new RealDocumentService();
        return new ProtectionDocumentServiceProxy(baseService, user);
    }
    
    public DocumentService createCachingProxy() {
        DocumentService baseService = new RealDocumentService();
        return new CachingDocumentServiceProxy(baseService);
    }
    
    public DocumentService createLoggingProxy() {
        DocumentService baseService = new RealDocumentService();
        return new LoggingDocumentServiceProxy(baseService, "DocumentService");
    }
    
    public DocumentService createChainedProxy(User user) {
        // Chain multiple proxies: Logging -> Caching -> Protection -> Real Service
        DocumentService realService = new RealDocumentService();
        DocumentService protectionProxy = new ProtectionDocumentServiceProxy(realService, user);
        DocumentService cachingProxy = new CachingDocumentServiceProxy(protectionProxy);
        DocumentService loggingProxy = new LoggingDocumentServiceProxy(cachingProxy, "ChainedService");
        
        return loggingProxy;
    }
    
    public User createUser(String username, String role, boolean authenticated) {
        return new User(username, role, authenticated);
    }
}