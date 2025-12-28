# Leo Dev Toolkit

A Spring Boot development toolkit that eliminates CRUD boilerplate and enables rapid application development.

**Goal:** Reduce project setup from 2 days → 1 hour, and CRUD development from 8 hours/entity → 30 minutes/entity.

## Features

- **Zero Configuration**: Spring Boot auto-configuration - just add the dependency
- **Generic CRUD**: Full CRUD operations out of the box
- **Standardized Responses**: All API responses wrapped in `ApiResponse`
- **Global Exception Handling**: Consistent error handling across all endpoints
- **Automatic Auditing**: Tracks created/updated timestamps and users
- **Swagger Integration**: Auto-configured API documentation
- **Flyway Support**: Database migration support included
- **Optimistic Locking**: Built-in version control for concurrent updates

## Quick Start

### 1. Build and Install the Starter

```bash
cd leo-spring-boot-starter
mvn clean install
```

### 2. Add Dependency to Your Project

```xml
<dependency>
    <groupId>com.lmutuku</groupId>
    <artifactId>leo-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 3. Create Your Entity

```java
@Entity
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity {
    private String name;
    private BigDecimal price;
}
```

### 4. Create Your DTO

```java
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDTO extends BaseDTO {
    @NotBlank
    private String name;

    @NotNull
    private BigDecimal price;
}
```

### 5. Create Repository

```java
public interface ProductRepository extends JpaRepository<Product, Long> {
}
```

### 6. Create Service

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
}
```

### 7. Create Controller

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
}
```

### Done! You now have these endpoints:

- `POST /api/products` - Create product
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products?page=0&size=20&sort=id&direction=asc` - Get all products (paginated)
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `GET /api/products/count` - Get total count
- `HEAD /api/products/{id}` - Check if exists

## API Response Format

All endpoints return a standardized response:

```json
{
  "success": true,
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Laptop",
    "price": 999.99,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00",
    "createdBy": "system",
    "updatedBy": "system"
  },
  "errors": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

## Advanced Features

### Custom Validation

Override lifecycle hooks in your service:

```java
@Override
protected void beforeCreate(ProductDTO dto) {
    if (dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
        throw new BusinessException("Price must be greater than zero");
    }
}
```

### Custom Auditor (Spring Security Integration)

Override the `auditorProvider` bean:

```java
@Bean
public AuditorAware<String> auditorProvider() {
    return () -> {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Optional.ofNullable(auth)
                .map(Authentication::getName)
                .or(() -> Optional.of("system"));
    };
}
```

### Disable Swagger

Add to `application.properties`:

```properties
springdoc.swagger-ui.enabled=false
```

## Configuration

Default settings work out of the box. Optional configuration:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/mydb
spring.datasource.username=user
spring.datasource.password=pass

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true

# Flyway
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

## Project Structure

```
leo-dev-toolkit/
├── pom.xml (parent)
└── leo-spring-boot-starter/
    ├── pom.xml
    └── src/main/
        ├── java/com/lmutuku/starter/
        │   ├── base/
        │   │   ├── BaseEntity.java
        │   │   ├── BaseDTO.java
        │   │   ├── GenericService.java
        │   │   └── GenericController.java
        │   ├── response/
        │   │   ├── ApiResponse.java
        │   │   └── PageResponse.java
        │   ├── exception/
        │   │   ├── BusinessException.java
        │   │   ├── ResourceNotFoundException.java
        │   │   ├── ValidationException.java
        │   │   └── GlobalExceptionHandler.java
        │   └── config/
        │       ├── LeoAutoConfiguration.java
        │       └── SwaggerConfiguration.java
        └── resources/
            └── META-INF/spring/
                └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- ModelMapper 3.1.1
- Flyway
- SpringDoc OpenAPI 2.2.0
- Lombok 1.18.30

## Deployment to GitHub Packages

```bash
mvn deploy
```

Users need to configure `~/.m2/settings.xml`:

```xml
<servers>
    <server>
        <id>github</id>
        <username>lmutuku</username>
        <password>GITHUB_TOKEN</password>
    </server>
</servers>
```

## Next Steps

- **Phase 2**: Maven plugin for code generation from YAML
- **Phase 3**: Domain generator for DDD modules

## License

MIT License
