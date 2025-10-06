package com.example.designpatterns.behavioral.template;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Template Method Pattern Implementation
 * Data processing pipeline with different implementations
 */

// Abstract template class
abstract class DataProcessor {
    
    // Template method - defines the algorithm structure
    public final ProcessingResult processData(String inputData, Map<String, Object> parameters) {
        System.out.println("=== Starting Data Processing Pipeline ===");
        
        long startTime = System.currentTimeMillis();
        ProcessingResult result = new ProcessingResult();
        result.setProcessor(this.getClass().getSimpleName());
        result.setStartTime(LocalDateTime.now());
        
        try {
            // Step 1: Validate input (common for all)
            if (!validateInput(inputData, parameters)) {
                result.setSuccess(false);
                result.setErrorMessage("Input validation failed");
                return result;
            }
            
            // Step 2: Initialize processing (hook method)
            initializeProcessing(parameters);
            
            // Step 3: Parse data (abstract method - must be implemented)
            Object parsedData = parseData(inputData, parameters);
            result.setParsedData(parsedData);
            
            // Step 4: Transform data (abstract method - must be implemented)
            Object transformedData = transformData(parsedData, parameters);
            result.setTransformedData(transformedData);
            
            // Step 5: Validate transformed data (hook method)
            if (!validateTransformedData(transformedData, parameters)) {
                result.setSuccess(false);
                result.setErrorMessage("Transformed data validation failed");
                return result;
            }
            
            // Step 6: Store results (abstract method - must be implemented)
            String storageLocation = storeData(transformedData, parameters);
            result.setStorageLocation(storageLocation);
            
            // Step 7: Cleanup (hook method)
            cleanup(parameters);
            
            // Step 8: Generate report (common for all)
            String report = generateReport(result, parameters);
            result.setReport(report);
            
            result.setSuccess(true);
            long duration = System.currentTimeMillis() - startTime;
            result.setProcessingTimeMs(duration);
            
            System.out.println("Processing completed successfully in " + duration + "ms");
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("Processing failed: " + e.getMessage());
            System.out.println("Processing failed: " + e.getMessage());
        }
        
        result.setEndTime(LocalDateTime.now());
        return result;
    }
    
    // Common method - same for all implementations
    private boolean validateInput(String inputData, Map<String, Object> parameters) {
        System.out.println("Validating input data...");
        if (inputData == null || inputData.trim().isEmpty()) {
            System.out.println("Input validation failed: empty data");
            return false;
        }
        System.out.println("Input validation passed");
        return true;
    }
    
    // Hook methods - optional override
    protected void initializeProcessing(Map<String, Object> parameters) {
        System.out.println("Initializing processing with default settings");
    }
    
    protected boolean validateTransformedData(Object transformedData, Map<String, Object> parameters) {
        System.out.println("Validating transformed data (default validation)");
        return transformedData != null;
    }
    
    protected void cleanup(Map<String, Object> parameters) {
        System.out.println("Performing default cleanup");
    }
    
    // Common method - same for all implementations
    private String generateReport(ProcessingResult result, Map<String, Object> parameters) {
        StringBuilder report = new StringBuilder();
        report.append("=== PROCESSING REPORT ===\n");
        report.append("Processor: ").append(result.getProcessor()).append("\n");
        report.append("Start Time: ").append(result.getStartTime()).append("\n");
        report.append("End Time: ").append(result.getEndTime()).append("\n");
        report.append("Duration: ").append(result.getProcessingTimeMs()).append("ms\n");
        report.append("Status: ").append(result.isSuccess() ? "SUCCESS" : "FAILED").append("\n");
        if (!result.isSuccess()) {
            report.append("Error: ").append(result.getErrorMessage()).append("\n");
        }
        if (result.getStorageLocation() != null) {
            report.append("Storage: ").append(result.getStorageLocation()).append("\n");
        }
        report.append("========================");
        
        return report.toString();
    }
    
    // Abstract methods - must be implemented by subclasses
    protected abstract Object parseData(String inputData, Map<String, Object> parameters);
    protected abstract Object transformData(Object parsedData, Map<String, Object> parameters);
    protected abstract String storeData(Object transformedData, Map<String, Object> parameters);
    
    // Additional method that can be overridden
    protected String getProcessorType() {
        return "Generic Data Processor";
    }
}

// Result class
@JsonIgnoreProperties(ignoreUnknown = true)
class ProcessingResult {
    private String processor;
    private boolean success;
    private String errorMessage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long processingTimeMs;
    private Object parsedData;
    private Object transformedData;
    private String storageLocation;
    private String report;
    
    // Getters and setters
    public String getProcessor() { return processor; }
    public void setProcessor(String processor) { this.processor = processor; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; }
    
    public Object getParsedData() { return parsedData; }
    public void setParsedData(Object parsedData) { this.parsedData = parsedData; }
    
    public Object getTransformedData() { return transformedData; }
    public void setTransformedData(Object transformedData) { this.transformedData = transformedData; }
    
    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
    
    public String getReport() { return report; }
    public void setReport(String report) { this.report = report; }
    
    @Override
    public String toString() {
        return "ProcessingResult{" +
                "processor='" + processor + '\'' +
                ", success=" + success +
                ", processingTimeMs=" + processingTimeMs +
                ", storageLocation='" + storageLocation + '\'' +
                '}';
    }
}

// Concrete implementations
class CSVDataProcessor extends DataProcessor {
    
    @Override
    protected void initializeProcessing(Map<String, Object> parameters) {
        System.out.println("Initializing CSV processor with delimiter: " + 
            parameters.getOrDefault("delimiter", ","));
    }
    
    @Override
    protected Object parseData(String inputData, Map<String, Object> parameters) {
        System.out.println("Parsing CSV data...");
        String delimiter = (String) parameters.getOrDefault("delimiter", ",");
        
        List<Map<String, String>> records = new ArrayList<>();
        String[] lines = inputData.split("\n");
        
        if (lines.length > 0) {
            String[] headers = lines[0].split(delimiter);
            
            for (int i = 1; i < lines.length; i++) {
                String[] values = lines[i].split(delimiter);
                Map<String, String> record = new HashMap<>();
                
                for (int j = 0; j < Math.min(headers.length, values.length); j++) {
                    record.put(headers[j].trim(), values[j].trim());
                }
                records.add(record);
            }
        }
        
        System.out.println("Parsed " + records.size() + " CSV records");
        return records;
    }
    
    @Override
    protected Object transformData(Object parsedData, Map<String, Object> parameters) {
        System.out.println("Transforming CSV data...");
        @SuppressWarnings("unchecked")
        List<Map<String, String>> records = (List<Map<String, String>>) parsedData;
        
        // Transform: normalize field names and values
        List<Map<String, Object>> transformedRecords = new ArrayList<>();
        
        for (Map<String, String> record : records) {
            Map<String, Object> transformedRecord = new HashMap<>();
            
            for (Map.Entry<String, String> entry : record.entrySet()) {
                String key = entry.getKey().toLowerCase().replace(" ", "_");
                String value = entry.getValue();
                
                // Try to convert numbers
                try {
                    if (value.contains(".")) {
                        transformedRecord.put(key, Double.parseDouble(value));
                    } else {
                        transformedRecord.put(key, Integer.parseInt(value));
                    }
                } catch (NumberFormatException e) {
                    transformedRecord.put(key, value.trim());
                }
            }
            
            transformedRecords.add(transformedRecord);
        }
        
        System.out.println("Transformed " + transformedRecords.size() + " records");
        return transformedRecords;
    }
    
    @Override
    protected String storeData(Object transformedData, Map<String, Object> parameters) {
        System.out.println("Storing CSV data to database...");
        String tableName = (String) parameters.getOrDefault("tableName", "csv_data");
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) transformedData;
        
        // Simulate storing to database
        String location = "database://localhost/" + tableName + "_" + System.currentTimeMillis();
        System.out.println("Stored " + records.size() + " records to " + location);
        
        return location;
    }
    
    @Override
    protected String getProcessorType() {
        return "CSV Data Processor";
    }
}

class JSONDataProcessor extends DataProcessor {
    
    @Override
    protected void initializeProcessing(Map<String, Object> parameters) {
        System.out.println("Initializing JSON processor with validation: " + 
            parameters.getOrDefault("validateSchema", false));
    }
    
    @Override
    protected Object parseData(String inputData, Map<String, Object> parameters) {
        System.out.println("Parsing JSON data...");
        
        // Simple JSON parsing simulation (in real app, use Jackson or Gson)
        Map<String, Object> jsonData = new HashMap<>();
        
        // Simulate parsing
        if (inputData.trim().startsWith("{") && inputData.trim().endsWith("}")) {
            jsonData.put("type", "object");
            jsonData.put("size", inputData.length());
            jsonData.put("fields", inputData.split(",").length);
            jsonData.put("rawData", inputData);
        } else if (inputData.trim().startsWith("[") && inputData.trim().endsWith("]")) {
            jsonData.put("type", "array");
            jsonData.put("size", inputData.length());
            jsonData.put("elements", inputData.split(",").length);
            jsonData.put("rawData", inputData);
        }
        
        System.out.println("Parsed JSON: " + jsonData.get("type"));
        return jsonData;
    }
    
    @Override
    protected Object transformData(Object parsedData, Map<String, Object> parameters) {
        System.out.println("Transforming JSON data...");
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonData = (Map<String, Object>) parsedData;
        
        Map<String, Object> transformedData = new HashMap<>(jsonData);
        transformedData.put("processedAt", LocalDateTime.now());
        transformedData.put("processor", "JSONDataProcessor");
        transformedData.put("transformed", true);
        
        // Add some validation flags
        boolean validateSchema = (Boolean) parameters.getOrDefault("validateSchema", false);
        if (validateSchema) {
            transformedData.put("schemaValid", true);
            transformedData.put("validationTime", LocalDateTime.now());
        }
        
        System.out.println("JSON transformation completed");
        return transformedData;
    }
    
    @Override
    protected String storeData(Object transformedData, Map<String, Object> parameters) {
        System.out.println("Storing JSON data to document store...");
        String collection = (String) parameters.getOrDefault("collection", "json_documents");
        
        // Simulate storing to document database
        String documentId = "doc_" + System.currentTimeMillis();
        String location = "mongodb://localhost/" + collection + "/" + documentId;
        
        System.out.println("Stored JSON document to " + location);
        return location;
    }
    
    @Override
    protected boolean validateTransformedData(Object transformedData, Map<String, Object> parameters) {
        System.out.println("Validating transformed JSON data...");
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) transformedData;
        
        // Custom validation for JSON
        boolean valid = data.containsKey("type") && data.containsKey("transformed");
        System.out.println("JSON validation " + (valid ? "passed" : "failed"));
        
        return valid;
    }
    
    @Override
    protected String getProcessorType() {
        return "JSON Data Processor";
    }
}

class XMLDataProcessor extends DataProcessor {
    
    @Override
    protected void initializeProcessing(Map<String, Object> parameters) {
        System.out.println("Initializing XML processor with namespace handling: " + 
            parameters.getOrDefault("handleNamespaces", true));
    }
    
    @Override
    protected Object parseData(String inputData, Map<String, Object> parameters) {
        System.out.println("Parsing XML data...");
        
        Map<String, Object> xmlData = new HashMap<>();
        
        // Simple XML parsing simulation
        if (inputData.trim().startsWith("<") && inputData.trim().endsWith(">")) {
            // Count elements (very basic)
            int elementCount = inputData.split("<").length - 1;
            xmlData.put("elementCount", elementCount);
            xmlData.put("size", inputData.length());
            xmlData.put("hasRootElement", true);
            xmlData.put("rawXml", inputData);
            
            // Extract root element name (simplified)
            int firstClose = inputData.indexOf(">");
            if (firstClose > 0) {
                String rootElement = inputData.substring(1, firstClose);
                if (rootElement.contains(" ")) {
                    rootElement = rootElement.split(" ")[0];
                }
                xmlData.put("rootElement", rootElement);
            }
        }
        
        System.out.println("Parsed XML with " + xmlData.get("elementCount") + " elements");
        return xmlData;
    }
    
    @Override
    protected Object transformData(Object parsedData, Map<String, Object> parameters) {
        System.out.println("Transforming XML data...");
        @SuppressWarnings("unchecked")
        Map<String, Object> xmlData = (Map<String, Object>) parsedData;
        
        Map<String, Object> transformedData = new HashMap<>(xmlData);
        transformedData.put("transformedAt", LocalDateTime.now());
        transformedData.put("processor", "XMLDataProcessor");
        
        // Handle namespaces if requested
        boolean handleNamespaces = (Boolean) parameters.getOrDefault("handleNamespaces", true);
        if (handleNamespaces) {
            transformedData.put("namespacesResolved", true);
            transformedData.put("defaultNamespace", "http://example.com/default");
        }
        
        // Add structure info
        transformedData.put("isWellFormed", true);
        transformedData.put("encoding", "UTF-8");
        
        System.out.println("XML transformation completed");
        return transformedData;
    }
    
    @Override
    protected String storeData(Object transformedData, Map<String, Object> parameters) {
        System.out.println("Storing XML data to XML database...");
        String database = (String) parameters.getOrDefault("xmlDatabase", "xml_store");
        
        // Simulate storing to XML database
        String docId = "xml_" + System.currentTimeMillis();
        String location = "xmldb://localhost/" + database + "/" + docId + ".xml";
        
        System.out.println("Stored XML document to " + location);
        return location;
    }
    
    @Override
    protected void cleanup(Map<String, Object> parameters) {
        System.out.println("Cleaning up XML processing resources...");
        System.out.println("Released XML parser and validator resources");
    }
    
    @Override
    protected String getProcessorType() {
        return "XML Data Processor";
    }
}

// Service to manage data processing
@Component
public class DataProcessingTemplateService {
    
    public DataProcessor createCSVProcessor() {
        return new CSVDataProcessor();
    }
    
    public DataProcessor createJSONProcessor() {
        return new JSONDataProcessor();
    }
    
    public DataProcessor createXMLProcessor() {
        return new XMLDataProcessor();
    }
    
    public void demonstrateTemplateMethod() {
        System.out.println("\n🔄 === TEMPLATE METHOD PATTERN DEMO ===");
        
        // Sample data
        String csvData = "Name,Age,City\nJohn,25,New York\nJane,30,Los Angeles\nBob,35,Chicago";
        String jsonData = "{\"users\": [{\"name\": \"John\", \"age\": 25}, {\"name\": \"Jane\", \"age\": 30}]}";
        String xmlData = "<users><user><name>John</name><age>25</age></user><user><name>Jane</name><age>30</age></user></users>";
        
        // Test CSV processing
        System.out.println("\n--- CSV Processing ---");
        DataProcessor csvProcessor = createCSVProcessor();
        Map<String, Object> csvParams = new HashMap<>();
        csvParams.put("delimiter", ",");
        csvParams.put("tableName", "users");
        
        ProcessingResult csvResult = csvProcessor.processData(csvData, csvParams);
        System.out.println("Result: " + csvResult);
        System.out.println(csvResult.getReport());
        
        // Test JSON processing
        System.out.println("\n--- JSON Processing ---");
        DataProcessor jsonProcessor = createJSONProcessor();
        Map<String, Object> jsonParams = new HashMap<>();
        jsonParams.put("validateSchema", true);
        jsonParams.put("collection", "user_documents");
        
        ProcessingResult jsonResult = jsonProcessor.processData(jsonData, jsonParams);
        System.out.println("Result: " + jsonResult);
        System.out.println(jsonResult.getReport());
        
        // Test XML processing
        System.out.println("\n--- XML Processing ---");
        DataProcessor xmlProcessor = createXMLProcessor();
        Map<String, Object> xmlParams = new HashMap<>();
        xmlParams.put("handleNamespaces", true);
        xmlParams.put("xmlDatabase", "user_xml_store");
        
        ProcessingResult xmlResult = xmlProcessor.processData(xmlData, xmlParams);
        System.out.println("Result: " + xmlResult);
        System.out.println(xmlResult.getReport());
        
        // Test error handling
        System.out.println("\n--- Error Handling ---");
        ProcessingResult errorResult = csvProcessor.processData("", csvParams);
        System.out.println("Error Result: " + errorResult);
        
        System.out.println("\n🔄 === DEMO COMPLETED ===");
    }
}