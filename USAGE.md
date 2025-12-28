# Quick Usage Guide

## For Package Consumers

### Step 1: Configure Maven Settings

Edit `~/.m2/settings.xml`:

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>YOUR_GITHUB_TOKEN</password>
    </server>
  </servers>
</settings>
```

Get a GitHub token from: https://github.com/settings/tokens
- Needs `read:packages` scope

### Step 2: Add to Your Project

In your Spring Boot project's `pom.xml`:

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/AUTHOR_USERNAME/leo-dev-toolkit</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.lmutuku</groupId>
        <artifactId>leo-spring-boot-starter</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </dependency>

    <!-- You'll also need a database -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
</dependencies>
```

### Step 3: Create Your First Entity

**1. Entity:**
```java
@Entity
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    private String description;
}
```

**2. DTO:**
```java
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDTO extends BaseDTO {
    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    private String description;
}
```

**3. Repository:**
```java
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
```

**4. Service:**
```java
@Service
@RequiredArgsConstructor
public class ProductService extends GenericService<Product, ProductDTO, Long> {

    private final ProductRepository repository;
    private final ModelMapper mapper;

    @Override
    protected JpaRepository<Product, Long> getRepository() {
        return repository;
    }

    @Override
    protected ModelMapper getMapper() {
        return mapper;
    }

    @Override
    protected Class<Product> getEntityClass() {
        return Product.class;
    }

    @Override
    protected Class<ProductDTO> getDtoClass() {
        return ProductDTO.class;
    }

    // Optional: Add custom business logic
    @Override
    protected void beforeCreate(ProductDTO dto) {
        // Validate, transform, etc.
        if (dto.getPrice().compareTo(BigDecimal.valueOf(10000)) > 0) {
            throw new BusinessException("Price cannot exceed 10,000");
        }
    }
}
```

**5. Controller:**
```java
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController extends GenericController<ProductDTO, Long> {

    private final ProductService service;

    @Override
    protected GenericService<?, ProductDTO, Long> getService() {
        return service;
    }

    @Override
    protected String getResourceName() {
        return "Product";
    }

    // Optional: Add custom endpoints
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> search(
            @RequestParam String name) {
        // Custom search logic
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}
```

### Step 4: Configure Database

`application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/mydb
spring.datasource.username=user
spring.datasource.password=pass

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Flyway
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

### Step 5: Create Flyway Migration

`src/main/resources/db/migration/V1__create_products.sql`:

```sql
CREATE TABLE product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    version BIGINT
);
```

### Step 6: Run Your App

```bash
mvn spring-boot:run
```

Visit:
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs

### Available Endpoints

```
POST   /api/products              - Create product
GET    /api/products/{id}         - Get by ID
GET    /api/products              - Get all (paginated)
PUT    /api/products/{id}         - Update product
DELETE /api/products/{id}         - Delete product
HEAD   /api/products/{id}         - Check exists
GET    /api/products/count        - Get total count
```

### Query Parameters for GET /api/products

```
?page=0           - Page number (default: 0)
&size=20          - Page size (default: 20, max: 100)
&sort=name        - Sort field (default: id)
&direction=asc    - Sort direction: asc|desc (default: asc)
```

Example:
```
GET /api/products?page=0&size=10&sort=price&direction=desc
```

## Advanced Features

### Custom Validation

```java
@Override
protected void beforeCreate(ProductDTO dto) {
    if (repository.existsByName(dto.getName())) {
        throw new BusinessException("Product name already exists");
    }
}
```

### Custom Queries

Add to repository:

```java
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByPriceGreaterThan(BigDecimal price);

    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name%")
    List<Product> searchByName(@Param("name") String name);
}
```

Use in service:

```java
public List<ProductDTO> findExpensiveProducts(BigDecimal minPrice) {
    return repository.findByPriceGreaterThan(minPrice)
            .stream()
            .map(p -> mapper.map(p, ProductDTO.class))
            .collect(Collectors.toList());
}
```

### Spring Security Integration

Override the auditor provider:

```java
@Configuration
public class SecurityConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder
                    .getContext()
                    .getAuthentication();

            if (auth == null || !auth.isAuthenticated()) {
                return Optional.of("anonymous");
            }

            return Optional.of(auth.getName());
        };
    }
}
```

### Exception Handling

Use built-in exceptions:

```java
// 404 Not Found
throw new ResourceNotFoundException("Product", id);

// 400 Bad Request
throw new BusinessException("Invalid product data");

// 400 with multiple errors
throw new ValidationException("Validation failed", List.of(
    "Name is required",
    "Price must be positive"
));
```

### Response Examples

**Success:**
```json
{
  "success": true,
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Laptop",
    "price": 999.99,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  },
  "errors": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

**Error:**
```json
{
  "success": false,
  "message": "Product with id 999 not found",
  "data": null,
  "errors": ["Product with id 999 not found"],
  "timestamp": "2024-01-15T10:30:00"
}
```

**Validation Error:**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "errors": [
    "name: Name is required",
    "price: Price must be greater than 0"
  ],
  "timestamp": "2024-01-15T10:30:00"
}
```

## Time Savings

**Traditional Approach:**
- Setup project: 2-4 hours
- Create entity + CRUD: 8 hours per entity
- Exception handling: 2 hours
- API documentation: 1 hour
- **Total for 5 entities: ~44 hours**

**With Leo Toolkit:**
- Add dependency: 5 minutes
- Create entity + CRUD: 30 minutes per entity
- Exception handling: Included
- API documentation: Included
- **Total for 5 entities: ~3 hours**

**Savings: ~41 hours (93%)**

## Getting Help

- Check README.md for detailed documentation
- See example projects in the repository
- Review the source code for implementation details
