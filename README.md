# E-Library Service

A RESTful backend service for an e-library platform supporting browsing digital catalog items (books and journals), inspecting item details, borrowing, returning, and viewing currently borrowed items.

## Tech Stack

- **Language & Runtime**: Java 21 (LTS)
- **Framework**: Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Jakarta Bean Validation)
- **Database**: PostgreSQL 16
- **Build & Containerization**: Maven (with Maven Wrapper), Docker, Docker Compose
- **Testing**: JUnit 5, Mockito
- **API Documentation**: Springdoc OpenAPI (Swagger UI)

---

## Assumptions & Scope

To keep the implementation focused on domain modeling, transactional integrity, and clean API design within a reasonable scope:

1. **Identity & User Context**: User authentication/authorization is out of scope. Callers supply `userId` as a string identifier in borrow requests and active-borrowing queries.
2. **Catalog & Copy Model**: Digital items (`BOOK` or `JOURNAL`) have a finite number of concurrent lending licenses (`totalCopies` / `availableCopies`).
3. **Borrowing Rules**:
   - Maximum of **5** active borrowed items per user at any time.
   - A user cannot borrow multiple copies of the **same item** concurrently while an active borrow record exists.
   - Standard loan duration is **14 days** (`dueAt = borrowedAt + 14 days`).
4. **Seed Data**: On startup, `DataSeeder` idempotently populates sample books and journals if they do not already exist.

---

## Architecture & Design Decisions

### Layered Package Structure
- `controller`: HTTP endpoints, request validation (`@Valid`), pagination defaults, and HTTP status mapping.
- `service`: Core business logic and transaction boundaries (`@Transactional`), enforcing inventory checks, borrow quotas, and state transitions.
- `domain`: JPA entities (`Book`, `BorrowRecord`) and enums (`ItemType`, `BorrowStatus`) encapsulating domain invariants (`borrowOne()`, `returnOne()`, `markReturned()`).
- `repository`: Spring Data JPA interfaces with parameterized search queries.
- `dto`: Java `record` DTOs isolating external API contracts from persistence entities.
- `exception`: Centralized `@RestControllerAdvice` mapping domain/validation/concurrency errors to consistent JSON responses.

### Key Trade-Offs
- **Concurrency Control**: Borrow and return operations run inside `@Transactional` blocks, and `Book` uses JPA optimistic locking (`@Version`). Concurrent attempts to borrow the last copy fail cleanly with `409 Conflict` (`CONCURRENT_MODIFICATION`) rather than overselling inventory. For higher-scale multi-node contention, pessimistic row locking (`SELECT ... FOR UPDATE`) or conditional atomic updates can be introduced.
- **Schema Management**: `spring.jpa.hibernate.ddl-auto=update` is used for zero-friction local and Docker Compose startup. For production deployments, schema migrations should be managed via Flyway or Liquibase.
- **No Frontend UI**: Intentionally omitted to focus on backend correctness, error handling, and automated testing.

---

## Getting Started

### Option 1: Run with Docker Compose (Recommended)

1. (Optional) Copy `.env.example` to `.env` if you want to customize ports or credentials:
   ```bash
   cp .env.example .env
   ```

2. Build and start both PostgreSQL and the Spring Boot service:
   ```bash
   docker compose up --build
   ```

The API will be available at `http://localhost:8080`.

### Option 2: Run Locally with Maven

1. Start a local PostgreSQL instance (or start only the DB container):
   ```bash
   docker compose up -d postgres
   ```

2. Run tests and start the application:
   ```bash
   ./mvnw test
   ./mvnw spring-boot:run
   ```

---

## API Reference & Examples

### 🌟 Interactive API Documentation (Swagger UI)
Once the application is running, you can explore and test the APIs interactively via Swagger UI:
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

You can use the "Try it out" feature in the Swagger UI to test the endpoints without needing tools like Postman.

---

### Fallback: cURL Examples

#### 1. Browse Books & Journals
Supports optional filtering by `type` (`BOOK` or `JOURNAL`), case-insensitive `keyword` (matches title or author), and pagination (`page`, `size`, `sort`).

```bash
curl "http://localhost:8080/api/v1/books?type=BOOK&keyword=Java&page=0&size=10"
```

#### 2. Retrieve Book Details
```bash
curl "http://localhost:8080/api/v1/books/1"
```

#### 3. Borrow a Book
```bash
curl -X POST "http://localhost:8080/api/v1/borrowings" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-101",
    "bookId": 1
  }'
```

#### 4. View Currently Borrowed Books
```bash
curl "http://localhost:8080/api/v1/borrowings/active?userId=user-101"
```

#### 5. Return a Book
```bash
curl -X POST "http://localhost:8080/api/v1/borrowings/1/return"
```

### Error Responses
All errors return a consistent JSON structure:
```json
{
  "code": "BUSINESS_RULE_VIOLATION",
  "message": "User already has an active borrow record for this item.",
  "timestamp": "2026-12-01T05:00:00Z"
}
```
- `400 Bad Request`: Validation errors (`VALIDATION_ERROR`)
- `404 Not Found`: Missing book or borrow record (`NOT_FOUND`)
- `409 Conflict`: Duplicate borrow, quota exceeded, zero available copies, already returned (`BUSINESS_RULE_VIOLATION`), or concurrent modification (`CONCURRENT_MODIFICATION`)

---

## Future Improvements

- Add database migration versioning with **Flyway**.
- Add integration tests using **Testcontainers** against a real PostgreSQL instance.
- Add **Spring Security** (JWT / OAuth2) to derive `userId` from authenticated tokens instead of request payloads.
- Add health/metrics endpoints via **Spring Boot Actuator**.