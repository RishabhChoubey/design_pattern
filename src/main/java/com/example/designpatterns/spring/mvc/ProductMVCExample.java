package com.example.designpatterns.spring.mvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring MVC Pattern Implementation
 * Complete Model-View-Controller pattern with Spring Boot
 */

// Model - Entity
@Entity
@Table(name = "products")
@JsonIgnoreProperties(ignoreUnknown = true)
class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private Double price;
    
    @Column(nullable = false)
    private String category;
    
    @Column(name = "stock_quantity")
    private Integer stockQuantity;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public Product() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Product(String name, String description, Double price, String category, Integer stockQuantity) {
        this();
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
    }
    
    // JPA lifecycle callbacks
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", stockQuantity=" + stockQuantity +
                '}';
    }
}

// Data Transfer Object
@JsonIgnoreProperties(ignoreUnknown = true)
class ProductDTO {
    private String name;
    private String description;
    private Double price;
    private String category;
    private Integer stockQuantity;
    
    // Constructors
    public ProductDTO() {}
    
    public ProductDTO(String name, String description, Double price, String category, Integer stockQuantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
}

// Repository Layer
@Repository
interface ProductRepository extends org.springframework.data.jpa.repository.JpaRepository<Product, Long> {
    List<Product> findByCategory(String category);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);
    
    @Query("SELECT p FROM Product p WHERE p.stockQuantity > 0")
    List<Product> findInStockProducts();
}

// Service Layer
@Service
class ProductService {
    private final ProductRepository productRepository;
    
    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<Product> getProductsByPriceRange(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    public List<Product> getInStockProducts() {
        return productRepository.findInStockProducts();
    }
    
    public Product createProduct(ProductDTO productDTO) {
        Product product = new Product(
            productDTO.getName(),
            productDTO.getDescription(),
            productDTO.getPrice(),
            productDTO.getCategory(),
            productDTO.getStockQuantity()
        );
        return productRepository.save(product);
    }
    
    public Optional<Product> updateProduct(Long id, ProductDTO productDTO) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(productDTO.getName());
                    product.setDescription(productDTO.getDescription());
                    product.setPrice(productDTO.getPrice());
                    product.setCategory(productDTO.getCategory());
                    product.setStockQuantity(productDTO.getStockQuantity());
                    return productRepository.save(product);
                });
    }
    
    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public void initializeSampleData() {
        if (productRepository.count() == 0) {
            List<Product> sampleProducts = List.of(
                new Product("Laptop", "High-performance gaming laptop", 1299.99, "Electronics", 10),
                new Product("Smartphone", "Latest Android smartphone", 699.99, "Electronics", 25),
                new Product("Coffee Maker", "Automatic coffee brewing machine", 89.99, "Appliances", 15),
                new Product("Running Shoes", "Professional running shoes", 129.99, "Sports", 30),
                new Product("Desk Chair", "Ergonomic office chair", 249.99, "Furniture", 8),
                new Product("Headphones", "Noise-cancelling wireless headphones", 199.99, "Electronics", 20),
                new Product("Book", "Programming design patterns", 49.99, "Books", 50),
                new Product("Water Bottle", "Insulated steel water bottle", 24.99, "Sports", 100)
            );
            
            productRepository.saveAll(sampleProducts);
            System.out.println("Initialized " + sampleProducts.size() + " sample products");
        }
    }
}

// Controller Layer - REST API
@RestController
@RequestMapping("/api/products")
class ProductRestController {
    private final ProductService productService;
    
    @Autowired
    public ProductRestController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(product -> ResponseEntity.ok(product))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        List<Product> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String name) {
        List<Product> products = productService.searchProducts(name);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/price-range")
    public ResponseEntity<List<Product>> getProductsByPriceRange(
            @RequestParam Double minPrice, 
            @RequestParam Double maxPrice) {
        List<Product> products = productService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/in-stock")
    public ResponseEntity<List<Product>> getInStockProducts() {
        List<Product> products = productService.getInStockProducts();
        return ResponseEntity.ok(products);
    }
    
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDTO productDTO) {
        try {
            Product createdProduct = productService.createProduct(productDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        return productService.updateProduct(id, productDTO)
                .map(product -> ResponseEntity.ok(product))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (productService.deleteProduct(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/initialize-sample-data")
    public ResponseEntity<String> initializeSampleData() {
        productService.initializeSampleData();
        return ResponseEntity.ok("Sample data initialized successfully");
    }
}

// Traditional MVC Controller (for web pages)
@Controller
@RequestMapping("/products")
class ProductWebController {
    private final ProductService productService;
    
    @Autowired
    public ProductWebController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("title", "Product Catalog");
        return "products/list"; // Returns view name
    }
    
    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    return "products/detail";
                })
                .orElse("products/not-found");
    }
    
    @GetMapping("/create")
    public String createProductForm(Model model) {
        model.addAttribute("product", new ProductDTO());
        model.addAttribute("action", "Create");
        return "products/form";
    }
    
    @PostMapping("/create")
    public String createProduct(@ModelAttribute ProductDTO productDTO, Model model) {
        try {
            productService.createProduct(productDTO);
            return "redirect:/products";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create product: " + e.getMessage());
            model.addAttribute("product", productDTO);
            return "products/form";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        return productService.getProductById(id)
                .map(product -> {
                    ProductDTO productDTO = new ProductDTO(
                        product.getName(),
                        product.getDescription(),
                        product.getPrice(),
                        product.getCategory(),
                        product.getStockQuantity()
                    );
                    model.addAttribute("product", productDTO);
                    model.addAttribute("productId", id);
                    model.addAttribute("action", "Update");
                    return "products/form";
                })
                .orElse("products/not-found");
    }
    
    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable Long id, @ModelAttribute ProductDTO productDTO, Model model) {
        return productService.updateProduct(id, productDTO)
                .map(product -> "redirect:/products")
                .orElse("products/not-found");
    }
    
    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/products";
    }
}

// Configuration component
@org.springframework.stereotype.Component
class ProductDataInitializer {
    private final ProductService productService;
    
    @Autowired
    public ProductDataInitializer(ProductService productService) {
        this.productService = productService;
    }
    
    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    public void initializeData() {
        productService.initializeSampleData();
    }
}

// Exception Handler
@ControllerAdvice
class ProductExceptionHandler {
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body("Invalid input: " + e.getMessage());
    }
}