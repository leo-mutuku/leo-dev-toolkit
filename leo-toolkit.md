Leo Dev Toolkit - Development Instructions
Overview
Build a Spring Boot development toolkit that eliminates CRUD boilerplate and enables rapid application development.
Goal: Reduce project setup from 2 days → 1 hour, and CRUD development from 8 hours/entity → 30 minutes/entity.

Phase 1: Spring Boot Starter (Build This First)
Project Structure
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
Dependencies
xml<!-- Spring Boot 3.2.0, Java 17 -->
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- spring-boot-starter-validation
- spring-boot-autoconfigure
- springdoc-openapi-starter-webmvc-ui (2.2.0)
- modelmapper (3.1.1)
- lombok (1.18.30)

Core Classes to Build
1. BaseEntity.java
java// Provides: id, createdAt, updatedAt, createdBy, updatedBy, version
// All entities extend this
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Data
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;
    
    @LastModifiedBy
    @Column(name = "updated_by")
    private String updatedBy;
    
    @Version
    private Long version;
}
2. GenericService.java
java// Provides: create, update, findById, findAll (paginated), delete
// Template method pattern - subclasses override to customize
public abstract class GenericService<T extends BaseEntity, D extends BaseDTO, ID> {
    
    protected abstract JpaRepository<T, ID> getRepository();
    protected abstract ModelMapper getMapper();
    protected abstract Class<T> getEntityClass();
    protected abstract Class<D> getDtoClass();
    
    // Implement all CRUD methods here
    // @Transactional where needed
    // Use mapper for Entity <-> DTO conversion
}
3. GenericController.java
java// Provides: POST, PUT, GET, GET (paginated), DELETE
// All responses wrapped in ApiResponse
public abstract class GenericController<D extends BaseDTO, ID> {
    
    protected abstract GenericService<?, D, ID> getService();
    protected abstract String getResourceName();
    
    // @PostMapping, @PutMapping, @GetMapping, @DeleteMapping
    // Return ResponseEntity<ApiResponse<T>>
}
4. ApiResponse.java
java// Standard response wrapper
@Data
@Builder
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private List<String> errors;
    private LocalDateTime timestamp;
    
    // Static factory methods: success(), error()
}
5. Exception Classes
java// ResourceNotFoundException - HTTP 404
// BusinessException - HTTP 400  
// ValidationException - HTTP 400
// All extend RuntimeException
6. GlobalExceptionHandler.java
java// @RestControllerAdvice
// Catches all exceptions
// Returns ApiResponse with appropriate HTTP status
@ExceptionHandler(ResourceNotFoundException.class)
@ExceptionHandler(BusinessException.class)
@ExceptionHandler(MethodArgumentNotValidException.class)
@ExceptionHandler(Exception.class)
7. LeoAutoConfiguration.java
java// @AutoConfiguration
// @ComponentScan(basePackages = "com.lmutuku.starter")
// @EnableJpaAuditing

@Bean
public ModelMapper modelMapper() {
    return new ModelMapper();
}
```

### 8. AutoConfiguration Registration

**File:** `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
```
com.lmutuku.starter.config.LeoAutoConfiguration

How Users Will Use It
java// 1. Add dependency
<dependency>
    <groupId>com.lmutuku</groupId>
    <artifactId>leo-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>

// 2. Create Entity
@Entity
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity {
    private String name;
    private BigDecimal price;
}

// 3. Create DTO
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDTO extends BaseDTO {
    @NotBlank
    private String name;
    @NotNull
    private BigDecimal price;
}

// 4. Create Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}

// 5. Create Service (gets CRUD for free)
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

// 6. Create Controller (gets 5 endpoints for free)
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

// DONE! You now have:
// POST /api/products
// GET /api/products/{id}
// GET /api/products?page=0&size=20
// PUT /api/products/{id}
// DELETE /api/products/{id}

Testing Locally

Build the starter:

bashcd leo-spring-boot-starter
mvn clean install

Create a test project using the starter
Verify all CRUD operations work
Check Swagger UI at http://localhost:8080/swagger-ui.html


Deployment to GitHub Packages
Parent pom.xml
xml<distributionManagement>
    <repository>
        <id>github</id>
        <name>GitHub Packages</name>
        <url>https://maven.pkg.github.com/lmutuku/leo-dev-toolkit</url>
    </repository>
</distributionManagement>
Deploy
bashmvn deploy
User Setup (~/.m2/settings.xml)
xml<servers>
    <server>
        <id>github</id>
        <username>lmutuku</username>
        <password>GITHUB_TOKEN</password>
    </server>
</servers>

Success Criteria

✅ User adds one dependency
✅ User extends base classes
✅ User gets full CRUD without writing boilerplate
✅ All responses standardized (ApiResponse wrapper)
✅ Global exception handling works
✅ Swagger auto-configured
✅ Auditing (createdAt, updatedAt) automatic
✅ Time to build CRUD: 8 hours → 30 minutes


Next Phases (After Starter Works)
Phase 2: Maven Plugin (code generator from YAML)
Phase 3: Domain Generator (DDD modules from YAML)

Key Technical Decisions

JPA (Code-First) - Entities are source of truth, not database
Template Method Pattern - Subclasses override specific methods only
Auto-Configuration - Spring Boot starter pattern for zero config
Generic Types - Type-safe base classes using Java generics
ModelMapper - Automatic Entity ↔ DTO conversion


Start Here

Create project structure (directories)
Create parent pom.xml
Create leo-spring-boot-starter/pom.xml
Build all base classes (BaseEntity, GenericService, etc.)
Build exception handling
Build auto-configuration
Test with example project
Deploy to GitHub Packages

Focus: Make the starter perfect first. Everything else builds on this foundation.
