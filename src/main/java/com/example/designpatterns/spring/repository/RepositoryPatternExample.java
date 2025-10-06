package com.example.designpatterns.spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository Pattern Implementation with Spring Data JPA
 * Demonstrates various repository patterns and data access abstractions
 */

// Entity classes
@Entity
@Table(name = "customers")
@JsonIgnoreProperties(ignoreUnknown = true)
class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "phone_number")
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    private CustomerStatus status;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders;
    
    public enum CustomerStatus {
        ACTIVE, INACTIVE, SUSPENDED, VIP
    }
    
    // Constructors
    public Customer() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = CustomerStatus.ACTIVE;
    }
    
    public Customer(String firstName, String lastName, String email, String phoneNumber) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public CustomerStatus getStatus() { return status; }
    public void setStatus(CustomerStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", status=" + status +
                '}';
    }
}

@Entity
@Table(name = "orders")
@JsonIgnoreProperties(ignoreUnknown = true)
class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_number", unique = true, nullable = false)
    private String orderNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @Column(name = "total_amount", nullable = false)
    private Double totalAmount;
    
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    
    @Column(name = "order_date")
    private LocalDateTime orderDate;
    
    @Column(name = "shipped_date")
    private LocalDateTime shippedDate;
    
    public enum OrderStatus {
        PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    }
    
    // Constructors
    public Order() {
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
    }
    
    public Order(String orderNumber, Customer customer, Double totalAmount) {
        this();
        this.orderNumber = orderNumber;
        this.customer = customer;
        this.totalAmount = totalAmount;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    
    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    
    public LocalDateTime getShippedDate() { return shippedDate; }
    public void setShippedDate(LocalDateTime shippedDate) { this.shippedDate = shippedDate; }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", orderDate=" + orderDate +
                '}';
    }
}

// Repository interfaces - Spring Data JPA automatically implements these
@Repository
interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // Method name query - Spring automatically generates implementation
    Optional<Customer> findByEmail(String email);
    
    List<Customer> findByStatus(Customer.CustomerStatus status);
    
    List<Customer> findByFirstNameAndLastName(String firstName, String lastName);
    
    List<Customer> findByFirstNameContainingIgnoreCase(String firstName);
    
    List<Customer> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    // @Query annotation for custom JPQL
    @Query("SELECT c FROM Customer c WHERE c.status = :status AND c.createdAt >= :date")
    List<Customer> findActiveCustomersAfterDate(@Param("status") Customer.CustomerStatus status, 
                                               @Param("date") LocalDateTime date);
    
    // Native SQL query
    @Query(value = "SELECT * FROM customers WHERE phone_number LIKE ?1", nativeQuery = true)
    List<Customer> findByPhoneNumberPattern(String pattern);
    
    // Count query
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.status = ?1")
    long countByStatus(Customer.CustomerStatus status);
    
    // Update query
    @Modifying
    @Query("UPDATE Customer c SET c.status = :newStatus WHERE c.status = :oldStatus")
    int updateCustomerStatus(@Param("oldStatus") Customer.CustomerStatus oldStatus,
                           @Param("newStatus") Customer.CustomerStatus newStatus);
    
    // Complex query with joins
    @Query("SELECT c FROM Customer c JOIN c.orders o WHERE o.totalAmount > :amount")
    List<Customer> findCustomersWithOrdersAboveAmount(@Param("amount") Double amount);
    
    // Pagination and sorting
    Page<Customer> findByStatusOrderByCreatedAtDesc(Customer.CustomerStatus status, Pageable pageable);
}

@Repository
interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByCustomerId(Long customerId);
    
    List<Order> findByStatus(Order.OrderStatus status);
    
    Optional<Order> findByOrderNumber(String orderNumber);
    
    List<Order> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT o FROM Order o WHERE o.customer.email = ?1")
    List<Order> findOrdersByCustomerEmail(String email);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.customer.id = ?1 AND o.status = ?2")
    Double getTotalAmountByCustomerAndStatus(Long customerId, Order.OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.totalAmount BETWEEN ?1 AND ?2")
    List<Order> findOrdersByAmountRange(Double minAmount, Double maxAmount);
    
    // Custom query for statistics
    @Query("SELECT new map(o.status as status, COUNT(o) as count, SUM(o.totalAmount) as total) " +
           "FROM Order o GROUP BY o.status")
    List<java.util.Map<String, Object>> getOrderStatistics();
}

// Custom repository interface for complex operations
interface CustomerRepositoryCustom {
    List<Customer> findCustomersWithComplexCriteria(String searchTerm, Customer.CustomerStatus status, 
                                                   LocalDateTime fromDate, LocalDateTime toDate);
    
    List<java.util.Map<String, Object>> getCustomerOrderSummary();
}

// Implementation of custom repository
@Repository
class CustomerRepositoryCustomImpl implements CustomerRepositoryCustom {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public List<Customer> findCustomersWithComplexCriteria(String searchTerm, Customer.CustomerStatus status,
                                                          LocalDateTime fromDate, LocalDateTime toDate) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM Customer c WHERE 1=1");
        
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            jpql.append(" AND (LOWER(c.firstName) LIKE LOWER(:searchTerm) OR LOWER(c.lastName) LIKE LOWER(:searchTerm))");
        }
        if (status != null) {
            jpql.append(" AND c.status = :status");
        }
        if (fromDate != null) {
            jpql.append(" AND c.createdAt >= :fromDate");
        }
        if (toDate != null) {
            jpql.append(" AND c.createdAt <= :toDate");
        }
        
        TypedQuery<Customer> query = entityManager.createQuery(jpql.toString(), Customer.class);
        
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            query.setParameter("searchTerm", "%" + searchTerm + "%");
        }
        if (status != null) {
            query.setParameter("status", status);
        }
        if (fromDate != null) {
            query.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            query.setParameter("toDate", toDate);
        }
        
        return query.getResultList();
    }
    
    @Override
    public List<java.util.Map<String, Object>> getCustomerOrderSummary() {
        String sql = "SELECT c.id, c.first_name, c.last_name, c.email, " +
                    "COUNT(o.id) as order_count, COALESCE(SUM(o.total_amount), 0) as total_spent " +
                    "FROM customers c LEFT JOIN orders o ON c.id = o.customer_id " +
                    "GROUP BY c.id, c.first_name, c.last_name, c.email " +
                    "ORDER BY total_spent DESC";
        
        Query query = entityManager.createNativeQuery(sql);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        
        return results.stream()
                .map(row -> {
                    java.util.Map<String, Object> map = new java.util.HashMap<>();
                    map.put("customerId", row[0]);
                    map.put("firstName", row[1]);
                    map.put("lastName", row[2]);
                    map.put("email", row[3]);
                    map.put("orderCount", row[4]);
                    map.put("totalSpent", row[5]);
                    return map;
                })
                .collect(java.util.stream.Collectors.toList());
    }
}

// Extended repository interface that includes custom methods
interface ExtendedCustomerRepository extends CustomerRepository, CustomerRepositoryCustom {
}

// Service layer that uses repositories
@Service
@Transactional
class CustomerOrderService {
    
    private final ExtendedCustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    
    @Autowired
    public CustomerOrderService(ExtendedCustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }
    
    // Customer operations
    public Customer createCustomer(String firstName, String lastName, String email, String phoneNumber) {
        Customer customer = new Customer(firstName, lastName, email, phoneNumber);
        return customerRepository.save(customer);
    }
    
    public Optional<Customer> findCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
    
    public List<Customer> findActiveCustomers() {
        return customerRepository.findByStatus(Customer.CustomerStatus.ACTIVE);
    }
    
    public Page<Customer> findCustomersPaginated(int page, int size, String sortBy) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, Sort.by(sortBy));
        return customerRepository.findAll(pageable);
    }
    
    public List<Customer> searchCustomers(String searchTerm) {
        return customerRepository.findByFirstNameContainingIgnoreCase(searchTerm);
    }
    
    // Order operations
    public Order createOrder(String orderNumber, Customer customer, Double totalAmount) {
        Order order = new Order(orderNumber, customer, totalAmount);
        return orderRepository.save(order);
    }
    
    public List<Order> findOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
    
    public Optional<Order> findOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }
    
    public List<Order> findPendingOrders() {
        return orderRepository.findByStatus(Order.OrderStatus.PENDING);
    }
    
    // Complex operations
    public List<Customer> findVIPCustomers() {
        return customerRepository.findByStatus(Customer.CustomerStatus.VIP);
    }
    
    public List<Customer> findCustomersWithLargeOrders(Double minAmount) {
        return customerRepository.findCustomersWithOrdersAboveAmount(minAmount);
    }
    
    public Double getCustomerTotalSpent(Long customerId) {
        return orderRepository.getTotalAmountByCustomerAndStatus(customerId, Order.OrderStatus.DELIVERED);
    }
    
    public List<java.util.Map<String, Object>> getOrderStatistics() {
        return orderRepository.getOrderStatistics();
    }
    
    public List<java.util.Map<String, Object>> getCustomerOrderSummary() {
        return customerRepository.getCustomerOrderSummary();
    }
    
    // Bulk operations
    @Transactional
    public int promoteActiveCustomersToVIP() {
        return customerRepository.updateCustomerStatus(Customer.CustomerStatus.ACTIVE, Customer.CustomerStatus.VIP);
    }
    
    @Transactional
    public void fulfillOrder(String orderNumber) {
        Optional<Order> orderOpt = orderRepository.findByOrderNumber(orderNumber);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(Order.OrderStatus.SHIPPED);
            order.setShippedDate(LocalDateTime.now());
            orderRepository.save(order);
        }
    }
    
    // Initialize sample data
    public void initializeSampleData() {
        if (customerRepository.count() == 0) {
            System.out.println("Initializing sample customer and order data...");
            
            // Create customers
            Customer customer1 = createCustomer("John", "Doe", "john.doe@example.com", "+1-555-0101");
            Customer customer2 = createCustomer("Jane", "Smith", "jane.smith@example.com", "+1-555-0102");
            Customer customer3 = createCustomer("Bob", "Johnson", "bob.johnson@example.com", "+1-555-0103");
            Customer customer4 = createCustomer("Alice", "Brown", "alice.brown@example.com", "+1-555-0104");
            
            customer2.setStatus(Customer.CustomerStatus.VIP);
            customer4.setStatus(Customer.CustomerStatus.INACTIVE);
            customerRepository.saveAll(List.of(customer2, customer4));
            
            // Create orders
            createOrder("ORD-001", customer1, 150.99);
            createOrder("ORD-002", customer1, 89.50);
            createOrder("ORD-003", customer2, 299.99);
            createOrder("ORD-004", customer2, 450.00);
            createOrder("ORD-005", customer3, 75.25);
            createOrder("ORD-006", customer2, 199.99);
            
            // Update some order statuses
            Optional<Order> order1 = findOrderByNumber("ORD-001");
            if (order1.isPresent()) {
                order1.get().setStatus(Order.OrderStatus.DELIVERED);
                orderRepository.save(order1.get());
            }
            
            Optional<Order> order3 = findOrderByNumber("ORD-003");
            if (order3.isPresent()) {
                order3.get().setStatus(Order.OrderStatus.SHIPPED);
                order3.get().setShippedDate(LocalDateTime.now().minusDays(1));
                orderRepository.save(order3.get());
            }
            
            System.out.println("Sample data initialized successfully");
        }
    }
}

// Demo service
@org.springframework.stereotype.Component
public class RepositoryPatternDemoService {
    
    private final CustomerOrderService customerOrderService;
    
    @Autowired
    public RepositoryPatternDemoService(CustomerOrderService customerOrderService) {
        this.customerOrderService = customerOrderService;
    }
    
    public void demonstrateRepositoryPattern() {
        System.out.println("\n📊 === REPOSITORY PATTERN WITH SPRING DATA JPA DEMO ===");
        
        // Initialize sample data
        customerOrderService.initializeSampleData();
        
        // Basic repository operations
        System.out.println("\n--- Basic Repository Operations ---");
        
        // Find all customers
        List<Customer> allCustomers = customerOrderService.findActiveCustomers();
        System.out.println("Active customers: " + allCustomers.size());
        allCustomers.forEach(c -> System.out.println("  " + c));
        
        // Find customer by email
        Optional<Customer> customer = customerOrderService.findCustomerByEmail("jane.smith@example.com");
        if (customer.isPresent()) {
            System.out.println("Found customer by email: " + customer.get());
            
            // Find orders for this customer
            List<Order> orders = customerOrderService.findOrdersByCustomer(customer.get().getId());
            System.out.println("Orders for " + customer.get().getFullName() + ": " + orders.size());
            orders.forEach(o -> System.out.println("  " + o));
        }
        
        // Pagination example
        System.out.println("\n--- Pagination Example ---");
        Page<Customer> customerPage = customerOrderService.findCustomersPaginated(0, 2, "firstName");
        System.out.println("Page 1 (2 customers): Total elements: " + customerPage.getTotalElements());
        customerPage.getContent().forEach(c -> System.out.println("  " + c));
        
        // Search functionality
        System.out.println("\n--- Search Functionality ---");
        List<Customer> searchResults = customerOrderService.searchCustomers("john");
        System.out.println("Search results for 'john': " + searchResults.size());
        searchResults.forEach(c -> System.out.println("  " + c));
        
        // Complex queries
        System.out.println("\n--- Complex Queries ---");
        List<Customer> vipCustomers = customerOrderService.findVIPCustomers();
        System.out.println("VIP customers: " + vipCustomers.size());
        vipCustomers.forEach(c -> System.out.println("  " + c));
        
        List<Customer> bigSpenders = customerOrderService.findCustomersWithLargeOrders(200.0);
        System.out.println("Customers with orders > $200: " + bigSpenders.size());
        bigSpenders.forEach(c -> System.out.println("  " + c));
        
        // Statistics and aggregations
        System.out.println("\n--- Statistics and Aggregations ---");
        List<java.util.Map<String, Object>> orderStats = customerOrderService.getOrderStatistics();
        System.out.println("Order statistics:");
        orderStats.forEach(stat -> System.out.println("  " + stat));
        
        List<java.util.Map<String, Object>> customerSummary = customerOrderService.getCustomerOrderSummary();
        System.out.println("\nCustomer order summary:");
        customerSummary.forEach(summary -> System.out.println("  " + summary));
        
        // Transaction example
        System.out.println("\n--- Transaction Example ---");
        List<Order> pendingOrders = customerOrderService.findPendingOrders();
        System.out.println("Pending orders: " + pendingOrders.size());
        
        if (!pendingOrders.isEmpty()) {
            Order firstPending = pendingOrders.get(0);
            System.out.println("Fulfilling order: " + firstPending.getOrderNumber());
            customerOrderService.fulfillOrder(firstPending.getOrderNumber());
            
            // Verify the change
            Optional<Order> updatedOrder = customerOrderService.findOrderByNumber(firstPending.getOrderNumber());
            if (updatedOrder.isPresent()) {
                System.out.println("Updated order status: " + updatedOrder.get().getStatus());
            }
        }
        
        System.out.println("\n📊 === REPOSITORY PATTERN DEMO COMPLETED ===");
        System.out.println("\nRepository Pattern Benefits Demonstrated:");
        System.out.println("✅ Separation of data access logic");
        System.out.println("✅ Automatic CRUD operations");
        System.out.println("✅ Query method generation from method names");
        System.out.println("✅ Custom JPQL and native SQL queries");
        System.out.println("✅ Pagination and sorting support");
        System.out.println("✅ Transaction management");
        System.out.println("✅ Type-safe repository interfaces");
    }
}