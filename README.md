# E-Library Service

A RESTful backend service for an e-library platform supporting browsing digital catalog items (books and journals), inspecting item details, borrowing, returning, and viewing currently borrowed items.

## Tech Stack

- **Language & Runtime**: Java 21 (LTS)
- **Framework**: Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Jakarta Bean Validation)
- **Database**: PostgreSQL 16
- **Build & Containerization**: Maven (with Maven Wrapper), Docker, Docker Compose
- **Testing**: JUnit 5, Mockito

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