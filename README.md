# Employee Management — Spring Boot + Angular

A full-stack CRUD app built to demonstrate as many Spring annotations as
possible across a realistic project layout.

```
employee-management/
├── backend/   # Spring Boot 3.3, Java 17, H2 in-memory DB
├── gateway/   # Spring Cloud Gateway (routing, CORS, rate limiting, correlation IDs)
└── frontend/  # Angular 17 (standalone components)
```

```
Angular (:4200) ──► Gateway (:8081) ──► Backend (:8080)
```

Standards applied:

- **OpenAPI 3.x** (springdoc) — spec at `/api/v3/api-docs`, Swagger UI at `/api/swagger-ui.html` (on the backend)
- **RFC 9457 Problem Details** — all errors (backend + gateway 429s) return `application/problem+json`

---

## Running it

### 1) Backend  (port 8080)

```bash
cd backend
mvn spring-boot:run
```

Then verify:

- API base:       http://localhost:8080/api/employees
- Swagger UI:     http://localhost:8080/api/swagger-ui.html
- OpenAPI spec:   http://localhost:8080/api/v3/api-docs
- H2 console:     http://localhost:8080/api/h2-console
  - JDBC URL: `jdbc:h2:mem:employeedb`
  - User: `sa`,  no password
- Actuator:       http://localhost:8080/api/actuator/health

The DB is seeded with 4 departments and 5 employees from `data.sql`.

### 2) Gateway  (port 8081)

```bash
cd gateway
mvn spring-boot:run
```

Routes `/api/**` to the backend and handles CORS, per-IP rate limiting
(50 req / 10 s, configurable via `gateway.rate-limit.*`), and `X-Request-Id`
correlation with access logging. Health: http://localhost:8081/actuator/health

### 3) Frontend  (port 4200)

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200. The frontend calls the **gateway** (`:8081`), not the backend directly.

---

## Annotation reference

Grouped by where they appear in the code so you can jump straight to a file.

### Boot / configuration

| Annotation | File | Purpose |
|---|---|---|
| `@SpringBootApplication` | `EmployeeManagementApplication.java` | Combines `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan` |
| `@EnableJpaAuditing` | same | Auto-populate `@CreatedDate` / `@LastModifiedDate` |
| `@EnableTransactionManagement` | same | Enables `@Transactional` |
| `@EnableAsync` | same | Enables `@Async` |
| `@EnableScheduling` | same | Enables `@Scheduled` |
| `@EnableCaching` | same | Enables `@Cacheable` / `@CacheEvict` |
| `@Configuration` | `config/*.java` | Class is a source of bean definitions |
| `@Bean` | `CacheAndAsyncConfig.java` | Declare a bean from a factory method |
| `@Primary` | same | Preferred bean when multiple match |
| `@Profile` | same | Conditional registration by active profile |
| `@ConfigurationProperties` | `AppProperties.java` | Strongly-typed property binding (prefix `app`) |
| `@Component` | `AppProperties.java`, `LoggingAspect.java`, `PhoneValidator (via @Constraint)` | Register as a Spring bean |

### Persistence (JPA + Spring Data)

| Annotation | File | Purpose |
|---|---|---|
| `@Entity`, `@Table`, `@Index` | `Department.java`, `Employee.java` | Mark and configure JPA entity |
| `@Id`, `@GeneratedValue` | both | Primary key + generation strategy |
| `@Column` | both | Column mapping (length, nullable, unique) |
| `@OneToMany(mappedBy=…)` | `Department` | Inverse side of bidirectional relationship |
| `@ManyToOne` + `@JoinColumn` | `Employee` | Owning side, foreign key column |
| `@Enumerated(EnumType.STRING)` | `Employee` | Persist enum name (not ordinal) |
| `@EntityListeners(AuditingEntityListener.class)` | `Employee` | Wire JPA auditing |
| `@CreatedDate`, `@LastModifiedDate` | `Employee` | Auto-populated audit timestamps |
| `@Repository` | repositories | DAO bean + DataAccessException translation |
| `@Query`, `@Param` | `EmployeeRepository.java` | JPQL / native queries with named parameters |
| `@Modifying` | same | Required for write JPQL queries |
| `@Transactional` | services, modifying repository methods | Transaction boundary |

### REST + validation

| Annotation | File | Purpose |
|---|---|---|
| `@RestController` | controllers | `@Controller` + `@ResponseBody` |
| `@RequestMapping` | controllers | Base path |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@PatchMapping` / `@DeleteMapping` | controllers | HTTP verb mapping |
| `@PathVariable` | controllers | Bind URI path segment |
| `@RequestParam` | controllers | Bind query string param |
| `@RequestBody` | controllers | Deserialize JSON request body |
| `@ResponseStatus` | controllers, custom exceptions | Set HTTP status |
| `@Valid` | controllers | Trigger Bean Validation on body |
| `@Validated` | `EmployeeController` | Validate `@PathVariable` / `@RequestParam` |
| `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`, `@Schema` | controllers | OpenAPI 3.x documentation (springdoc) |
| `@NotNull`, `@NotBlank`, `@Size`, `@Email`, `@Pattern`, `@Positive`, `@DecimalMin/Max`, `@PastOrPresent` | DTOs | Bean Validation constraints |
| `@Constraint(validatedBy=…)` | `ValidPhone.java` | Custom constraint annotation |

### Service / cross-cutting

| Annotation | File | Purpose |
|---|---|---|
| `@Service` | service impls | Service-layer stereotype |
| `@Cacheable` / `@CacheEvict` | `EmployeeServiceImpl` | Cache reads, invalidate on writes |
| `@Async` | `NotificationService` | Run on a different thread |
| `@Scheduled(fixedRate=…)` | same | Cron-style periodic execution |
| `@Aspect`, `@Pointcut`, `@Around` | `LoggingAspect.java` | AOP — log entry/exit/duration |

### Exception handling

| Annotation | File | Purpose |
|---|---|---|
| `@RestControllerAdvice` | `GlobalExceptionHandler.java` | Global exception handler returning JSON |
| `@ExceptionHandler` | same | Map exception types → HTTP responses |
| `@ResponseStatus` | custom exceptions | Default status if not handled elsewhere |

---

## Try the API

Requests go through the gateway (`:8081`); hitting the backend (`:8080`)
directly still works for local debugging.

```bash
# create a department
curl -X POST http://localhost:8081/api/departments \
  -H "Content-Type: application/json" \
  -d '{"name":"Finance","description":"Money matters"}'

# list employees
curl http://localhost:8081/api/employees

# create an employee (will fail validation — useful to see the global handler)
curl -X POST http://localhost:8081/api/employees \
  -H "Content-Type: application/json" \
  -d '{"firstName":"X","lastName":"Y","email":"not-an-email","salary":-5}'

# create a valid employee
curl -X POST http://localhost:8081/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName":"Frank","lastName":"Fischer",
    "email":"frank@example.com","phone":"+15551234567",
    "hireDate":"2024-05-01","salary":78000,
    "status":"ACTIVE","departmentId":1
  }'

# trigger 404 — handled by GlobalExceptionHandler
curl http://localhost:8081/api/employees/99999

# patch status
curl -X PATCH "http://localhost:8081/api/employees/1/status?status=ON_LEAVE"
```

---

## Notes & gotchas

- **Lombok on JPA entities**: I deliberately avoided `@Data` on `Employee` and `Department` and used `@Getter` + `@Setter` + `@ToString(exclude=…)` instead. `@Data` generates `toString` / `equals` / `hashCode` that recurse across bidirectional relationships → `StackOverflowError`. This is one of the most common pitfalls when mixing Lombok with JPA.
- **`@Transactional(readOnly = true)` at class level** — every method is read-only by default; per-method `@Transactional` overrides it for writes. This is a common pattern that makes "forgot to mark a method writeable" the loud failure rather than "accidentally wrote inside a read-only assumption".
- **CORS** is handled centrally at the gateway (`spring.cloud.gateway.globalcors`). The backend no longer declares `@CrossOrigin` or MVC CORS mappings — the browser only ever talks to the gateway origin.
- **Rate limiting** at the gateway is an in-memory fixed window (fine for one instance). With multiple gateway instances, switch to the built-in `RequestRateLimiter` filter backed by Redis.
- **Errors** everywhere follow RFC 9457: backend exceptions via `ProblemDetail` in `GlobalExceptionHandler`, framework errors via `spring.mvc.problemdetails.enabled=true`, and gateway 429s emit the same `application/problem+json` shape.
- **Caching** uses an in-memory `ConcurrentMapCacheManager`. For real apps, swap for Caffeine or Redis without changing the annotations.
- **H2 schema** is created by Hibernate (`ddl-auto=create-drop`). `data.sql` runs *after* schema creation thanks to `spring.jpa.defer-datasource-initialization=true`.
