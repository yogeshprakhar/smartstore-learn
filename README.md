# 🛒 SmartStore API — Master Spring Boot Reference Project

A **production-grade e-commerce REST API** built to demonstrate every major Spring Boot concept
a 2-year backend engineer must know. Each file is heavily commented to explain **why**, not just **how**.

---

## 🏗️ Project Structure

```
smartstore/
├── pom.xml                                      # Maven dependencies
└── src/
    ├── main/
    │   ├── java/com/smartstore/
    │   │   ├── SmartStoreApplication.java        # Entry point + global annotations
    │   │   │
    │   │   ├── entity/                           # JPA Entities (DB tables)
    │   │   │   ├── BaseEntity.java               ★ JPA Auditing (@CreatedDate, @LastModifiedBy)
    │   │   │   ├── User.java                     ★ @SQLDelete, @Where (soft delete), @Enumerated
    │   │   │   ├── Product.java                  ★ @Version (Optimistic Locking), @Index
    │   │   │   ├── Category.java                 ★ Self-referential @ManyToOne (parent/child)
    │   │   │   ├── Order.java                    ★ @Embedded, CascadeType.ALL, orphanRemoval
    │   │   │   ├── OrderItem.java                ★ @ManyToOne join
    │   │   │   └── ShippingAddress.java          ★ @Embeddable value object
    │   │   │
    │   │   ├── repository/                       # Spring Data JPA Repositories
    │   │   │   ├── UserRepository.java           ★ Derived queries, @Query, @Modifying
    │   │   │   ├── ProductRepository.java        ★ Pagination (Page<T>, Pageable), JOIN FETCH
    │   │   │   ├── OrderRepository.java          ★ Aggregates, date range queries
    │   │   │   ├── CategoryRepository.java       ★ Custom JPQL, LEFT JOIN FETCH
    │   │   │   └── ProductSpecification.java     ★ Specification API (dynamic WHERE clauses)
    │   │   │
    │   │   ├── dto/                              # Data Transfer Objects
    │   │   │   ├── request/                      ★ Bean Validation (@Valid, @NotBlank, @Email...)
    │   │   │   └── response/                     ★ ApiResponse<T> wrapper, PageResponse<T>
    │   │   │
    │   │   ├── mapper/                           # MapStruct (compile-time DTO mapping)
    │   │   │   ├── ProductMapper.java            ★ @Mapper, @Mapping, nested sources
    │   │   │   ├── UserMapper.java
    │   │   │   ├── OrderMapper.java              ★ expression mapping (getSubtotal())
    │   │   │   └── CategoryMapper.java
    │   │   │
    │   │   ├── service/                          # Business Logic Layer
    │   │   │   ├── AuthService.java              ★ @Transactional, BCrypt, JWT, event publishing
    │   │   │   ├── ProductService.java           ★ @Cacheable, @CacheEvict, @CachePut, dirty checking
    │   │   │   ├── OrderService.java             ★ Isolation levels, optimistic locking, SecurityContext
    │   │   │   └── CategoryService.java          ★ Business rule validation
    │   │   │
    │   │   ├── controller/                       # REST Controllers
    │   │   │   ├── AuthController.java           ★ @RestController, @RequestBody, ResponseEntity
    │   │   │   ├── ProductController.java        ★ @PathVariable, @RequestParam, @PreAuthorize
    │   │   │   ├── OrderController.java          ★ @PatchMapping, @SecurityRequirement
    │   │   │   └── CategoryController.java
    │   │   │
    │   │   ├── security/                         # Spring Security
    │   │   │   ├── JwtUtil.java                  ★ JWT generation, validation, claim extraction
    │   │   │   ├── JwtAuthenticationFilter.java  ★ OncePerRequestFilter, SecurityContextHolder
    │   │   │   └── CustomUserDetailsService.java ★ UserDetailsService implementation
    │   │   │
    │   │   ├── config/                           # Configuration Beans
    │   │   │   ├── SecurityConfig.java           ★ SecurityFilterChain, STATELESS, @EnableMethodSecurity
    │   │   │   ├── AuditConfig.java              ★ AuditorAware<String>
    │   │   │   ├── CacheConfig.java              ★ Caffeine CacheManager, TTL, max-size
    │   │   │   ├── AsyncConfig.java              ★ ThreadPoolTaskExecutor, graceful shutdown
    │   │   │   └── OpenApiConfig.java            ★ Swagger/OpenAPI with JWT auth
    │   │   │
    │   │   ├── exception/                        # Error Handling
    │   │   │   ├── GlobalExceptionHandler.java   ★ @RestControllerAdvice, @ExceptionHandler
    │   │   │   ├── ErrorResponse.java            ★ Structured error body
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── BusinessException.java
    │   │   │   ├── InsufficientStockException.java
    │   │   │   └── ResourceAlreadyExistsException.java
    │   │   │
    │   │   ├── aop/
    │   │   │   └── LoggingAspect.java            ★ @Aspect, @Around, @Before, @AfterThrowing
    │   │   │
    │   │   ├── event/
    │   │   │   ├── OrderPlacedEvent.java         ★ ApplicationEvent
    │   │   │   ├── UserRegisteredEvent.java
    │   │   │   └── EventListeners.java           ★ @TransactionalEventListener(AFTER_COMMIT) + @Async
    │   │   │
    │   │   ├── filter/
    │   │   │   └── RequestLoggingFilter.java     ★ Servlet Filter, X-Request-ID, timing
    │   │   │
    │   │   └── scheduler/
    │   │       └── OrderScheduler.java           ★ @Scheduled (cron, fixedDelay, fixedRate)
    │   │
    │   └── resources/
    │       ├── application.properties            ★ Jackson, JPA, JWT, Actuator config
    │       ├── application-dev.properties        ★ H2, ddl-auto=create-drop (dev profile)
    │       ├── application-prod.properties       ★ PostgreSQL, env vars (prod profile)
    │       └── db/migration/
    │           ├── V1__init_schema.sql           ★ Flyway: schema creation
    │           └── V2__seed_data.sql             ★ Flyway: seed data
    │
    └── test/
        ├── java/com/smartstore/
        │   ├── ProductServiceTest.java           ★ Unit test: @Mock, @InjectMocks, AssertJ
        │   └── ProductControllerIntegrationTest  ★ Integration: @SpringBootTest, MockMvc
        └── resources/
            └── application-test.properties       # H2 test config
```

---

## 📚 Concepts Covered — Checklist

### 🌱 Spring Core
| Concept | Where | What it does |
|---|---|---|
| `@SpringBootApplication` | `SmartStoreApplication` | Auto-config + component scan |
| `@Component / @Service / @Repository` | All layers | Bean registration by stereotype |
| Constructor Injection (`@RequiredArgsConstructor`) | All services | Preferred injection style |
| `@Value` | `JwtUtil` | Inject config properties |
| `@Configuration + @Bean` | `SecurityConfig`, `CacheConfig` | Explicit bean declarations |
| `@Profile` | `application-*.properties` | Environment-specific config |

### 🗄️ Spring Data JPA
| Concept | Where | What it does |
|---|---|---|
| `@Entity / @Table / @Column` | All entities | ORM mapping |
| `@GeneratedValue(IDENTITY)` | All entities | Auto-increment PK |
| `@ManyToOne / @OneToMany` | `Order`, `Product` | Relationships |
| `@Embedded / @Embeddable` | `ShippingAddress` | Value object (no separate table) |
| `@MappedSuperclass` | `BaseEntity` | Shared auditing fields |
| `@EntityListeners(AuditingEntityListener)` | `BaseEntity` | JPA Auditing hook |
| `@CreatedDate / @LastModifiedDate` | `BaseEntity` | Auto-fill timestamps |
| `@CreatedBy / @LastModifiedBy` | `BaseEntity` | Auto-fill user |
| `@Version` | `Product` | Optimistic locking |
| `@SQLDelete + @Where` | `User`, `Product` | Soft delete |
| Derived Query Methods | `UserRepository` | `findByEmail()`, `existsByEmail()` |
| `@Query` JPQL | `UserRepository` | Custom JPQL query |
| `@Query(nativeQuery)` | `UserRepository` | Raw SQL query |
| `@Modifying` | `UserRepository` | UPDATE/DELETE queries |
| `Page<T>` + `Pageable` | `ProductRepository` | Pagination + sorting |
| JOIN FETCH | `ProductRepository` | Solve N+1 problem |
| `Specification<T>` | `ProductSpecification` | Dynamic WHERE clauses |
| Dirty Checking | `ProductService.updateProduct()` | Auto-UPDATE on managed entity |

### 🔒 Spring Security
| Concept | Where | What it does |
|---|---|---|
| `SecurityFilterChain` | `SecurityConfig` | URL-based access rules |
| `SessionCreationPolicy.STATELESS` | `SecurityConfig` | No HTTP session (JWT) |
| `@EnableMethodSecurity` | `SecurityConfig` | Activates `@PreAuthorize` |
| `@PreAuthorize("hasRole('ADMIN')")` | `ProductController` | Method-level security |
| `UserDetailsService` | `CustomUserDetailsService` | Load user from DB |
| `OncePerRequestFilter` | `JwtAuthenticationFilter` | Intercept + validate JWT |
| `SecurityContextHolder` | `OrderService` | Get current user |
| `BCryptPasswordEncoder` | `SecurityConfig` | Password hashing |
| `AuthenticationManager` | `AuthService` | Authenticate credentials |

### ⚡ Spring Cache
| Concept | Where | What it does |
|---|---|---|
| `@EnableCaching` | `SmartStoreApplication` | Activates cache |
| `CacheManager (Caffeine)` | `CacheConfig` | In-memory cache with TTL |
| `@Cacheable` | `ProductService.getProductById()` | Cache on read |
| `@CacheEvict(allEntries)` | `ProductService.createProduct()` | Invalidate on write |
| `@CachePut` | `ProductService.updateProduct()` | Update cache after write |
| `@Caching` | `ProductService.updateProduct()` | Combine multiple annotations |

### 📡 Spring MVC (REST)
| Concept | Where | What it does |
|---|---|---|
| `@RestController` | All controllers | JSON response by default |
| `@RequestMapping` | All controllers | Base URL mapping |
| `@GetMapping / @PostMapping...` | All controllers | HTTP method mapping |
| `@PathVariable` | `getProduct(Long id)` | `/products/{id}` |
| `@RequestParam(defaultValue)` | `searchProducts()` | Query params with defaults |
| `@RequestBody + @Valid` | POST/PUT endpoints | JSON body + validation |
| `ResponseEntity<T>` | All controllers | Control status codes |
| `@ExceptionHandler` | `GlobalExceptionHandler` | Catch specific exceptions |
| `@RestControllerAdvice` | `GlobalExceptionHandler` | Global error handler |

### 🔄 Transactions
| Concept | Where | What it does |
|---|---|---|
| `@Transactional(readOnly = true)` | Service class level | Read-only optimization |
| `@Transactional` | Write methods | Write transaction, auto-rollback |
| `@Transactional(isolation = REPEATABLE_READ)` | `OrderService.placeOrder()` | Prevent phantom reads |
| Optimistic Locking (`@Version`) | `Product` entity | Prevent lost updates |

### 🎯 AOP (Aspect-Oriented Programming)
| Concept | Where | What it does |
|---|---|---|
| `@Aspect` | `LoggingAspect` | Declare aspect |
| `@Pointcut` | `LoggingAspect` | Define WHERE to apply |
| `@Around` | `logExecutionTime()` | Wrap method, measure time |
| `@Before` | `logControllerEntry()` | Run before method |
| `@AfterThrowing` | `logServiceException()` | Run on exception |

### 📨 Events & Async
| Concept | Where | What it does |
|---|---|---|
| `ApplicationEvent` | `OrderPlacedEvent` | Custom event class |
| `ApplicationEventPublisher` | `AuthService`, `OrderService` | Fire events |
| `@EventListener` | `EventListeners` | Synchronous handler |
| `@TransactionalEventListener(AFTER_COMMIT)` | `EventListeners` | Fire only after TX commits |
| `@Async` | Event listeners | Run on separate thread |
| `ThreadPoolTaskExecutor` | `AsyncConfig` | Custom thread pool |

### ⏰ Scheduling
| Concept | Where | What it does |
|---|---|---|
| `@EnableScheduling` | `SmartStoreApplication` | Activate scheduler |
| `@Scheduled(fixedDelay)` | `OrderScheduler` | Run every N ms after last finish |
| `@Scheduled(cron)` | `OrderScheduler` | UNIX cron expression |

### 🗃️ Flyway (DB Migrations)
| Concept | Where | What it does |
|---|---|---|
| Versioned migrations | `V1__init_schema.sql` | Creates tables (never re-runs) |
| Seed migrations | `V2__seed_data.sql` | Insert initial data |
| Immutable history | Flyway tracking table | Detects tampering via checksum |

### 📊 Actuator
| Endpoint | URL | What it shows |
|---|---|---|
| Health check | `/actuator/health` | App + DB status |
| Metrics | `/actuator/metrics` | JVM, HTTP, cache stats |
| Info | `/actuator/info` | App version info |

---

## 🚀 Running the Project

```bash
# Clone and run (uses H2 in-memory DB by default)
./mvnw spring-boot:run

# With explicit dev profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Run tests
./mvnw test

# Build fat JAR
./mvnw clean package -DskipTests

# Run production JAR (needs PostgreSQL + env vars)
SPRING_PROFILES_ACTIVE=prod \
DATABASE_URL=jdbc:postgresql://localhost:5432/smartstore \
DATABASE_USERNAME=postgres \
DATABASE_PASSWORD=secret \
JWT_SECRET=your-base64-secret \
java -jar target/smartstore-api-1.0.0.jar
```

## 🔗 API Endpoints

| Method | URL | Auth | Description |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Public | Register new user |
| POST | `/api/v1/auth/login` | Public | Login, get JWT |
| GET | `/api/v1/products` | Public | Search products (paginated) |
| GET | `/api/v1/products/{id}` | Public | Get product by ID |
| GET | `/api/v1/products/featured` | Public | Top 10 latest products |
| POST | `/api/v1/products` | ADMIN | Create product |
| PUT | `/api/v1/products/{id}` | ADMIN | Update product |
| DELETE | `/api/v1/products/{id}` | ADMIN | Soft-delete product |
| GET | `/api/v1/categories` | Public | All categories (cached) |
| POST | `/api/v1/categories` | ADMIN | Create category |
| DELETE | `/api/v1/categories/{id}` | ADMIN | Delete category |
| POST | `/api/v1/orders` | USER | Place an order |
| GET | `/api/v1/orders` | USER | My orders (paginated) |
| GET | `/api/v1/orders/{id}` | USER | Get order detail |
| PATCH | `/api/v1/orders/{id}/cancel` | USER | Cancel order |

**Swagger UI:** http://localhost:8080/swagger-ui.html
**H2 Console:** http://localhost:8080/h2-console (dev only)
**Health:** http://localhost:8080/actuator/health

---

## 🔑 Key Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **DTO Pattern** | Request/Response DTOs | Decouple API from DB schema |
| **Repository Pattern** | `*Repository` interfaces | Abstract data access |
| **Service Layer** | `*Service` classes | Centralize business logic |
| **Soft Delete** | `User`, `Product` | Preserve data history |
| **Optimistic Locking** | `Product.version` | Handle concurrent updates |
| **Observer / Event** | `OrderPlacedEvent` | Decouple side effects |
| **Specification** | `ProductSpecification` | Dynamic query building |
| **Factory Method** | `ApiResponse.success()` | Clean response creation |
| **State Machine** | `OrderStatus` | Order lifecycle management |
| **Value Object** | `ShippingAddress` | Immutable embedded type |
