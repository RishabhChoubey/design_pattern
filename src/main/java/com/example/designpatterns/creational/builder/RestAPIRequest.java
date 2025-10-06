package com.example.designpatterns.creational.builder;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Builder Pattern Implementation
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public class RestAPIRequest {
    private String url;
    private String method;
    private String contentType;
    private String authorization;
    private String body;
    private List<String> headers;
    private int timeout;
    private boolean retryEnabled;
    private LocalDateTime timestamp;
    
    // Private constructor to force use of builder
    private RestAPIRequest() {
        this.headers = new ArrayList<>();
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters
    public String getUrl() { return url; }
    public String getMethod() { return method; }
    public String getContentType() { return contentType; }
    public String getAuthorization() { return authorization; }
    public String getBody() { return body; }
    public List<String> getHeaders() { return headers; }
    public int getTimeout() { return timeout; }
    public boolean isRetryEnabled() { return retryEnabled; }
    public LocalDateTime getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return "RestAPIRequest{" +
                "url='" + url + '\'' +
                ", method='" + method + '\'' +
                ", contentType='" + contentType + '\'' +
                ", authorization='" + authorization + '\'' +
                ", body='" + body + '\'' +
                ", headers=" + headers +
                ", timeout=" + timeout +
                ", retryEnabled=" + retryEnabled +
                ", timestamp=" + timestamp +
                '}';
    }
    
    // Builder class
    public static class Builder {
        private final RestAPIRequest request;
        
        public Builder() {
            this.request = new RestAPIRequest();
        }
        
        public Builder url(String url) {
            request.url = url;
            return this;
        }
        
        public Builder method(String method) {
            request.method = method;
            return this;
        }
        
        public Builder contentType(String contentType) {
            request.contentType = contentType;
            return this;
        }
        
        public Builder authorization(String authorization) {
            request.authorization = authorization;
            return this;
        }
        
        public Builder body(String body) {
            request.body = body;
            return this;
        }
        
        public Builder addHeader(String header) {
            request.headers.add(header);
            return this;
        }
        
        public Builder timeout(int timeout) {
            request.timeout = timeout;
            return this;
        }
        
        public Builder enableRetry(boolean retry) {
            request.retryEnabled = retry;
            return this;
        }
        
        public RestAPIRequest build() {
            // Validation
            if (request.url == null || request.url.isEmpty()) {
                throw new IllegalStateException("URL is required");
            }
            if (request.method == null || request.method.isEmpty()) {
                request.method = "GET";
            }
            if (request.contentType == null) {
                request.contentType = "application/json";
            }
            if (request.timeout <= 0) {
                request.timeout = 30000; // 30 seconds default
            }
            
            return request;
        }
    }
}

// Service to demonstrate builder usage
@Component
public class APIRequestService {
    
    public RestAPIRequest createGetRequest(String url) {
        return new RestAPIRequest.Builder()
                .url(url)
                .method("GET")
                .timeout(5000)
                .build();
    }
    
    public RestAPIRequest createPostRequest(String url, String body, String token) {
        return new RestAPIRequest.Builder()
                .url(url)
                .method("POST")
                .contentType("application/json")
                .authorization("Bearer " + token)
                .body(body)
                .addHeader("Accept: application/json")
                .addHeader("User-Agent: Spring-Boot-App")
                .timeout(10000)
                .enableRetry(true)
                .build();
    }
    
    public RestAPIRequest createCustomRequest() {
        return new RestAPIRequest.Builder()
                .url("https://api.example.com/data")
                .method("PUT")
                .contentType("application/xml")
                .authorization("Basic dXNlcjpwYXNz")
                .body("<data>sample</data>")
                .addHeader("Cache-Control: no-cache")
                .addHeader("Accept-Language: en-US")
                .timeout(15000)
                .enableRetry(false)
                .build();
    }
    
    public String executeRequest(RestAPIRequest request) {
        System.out.println("Executing API Request: " + request);
        return "Response from " + request.getUrl() + " using " + request.getMethod();
    }
}