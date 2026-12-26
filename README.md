# Employee Management API (Java 17, Spring Boot 3.5.16)

## Run
1. PostgreSQL: `psql -U postgres -f database/postgresql.sql`
2. `export DB_PASSWORD=yourpassword`
3. `mvn test` then `mvn spring-boot:run`

MySQL instead: run `database/mysql.sql`, then `mvn spring-boot:run -Dspring-boot.run.profiles=mysql`.

Note: Spring Boot 3.5 no longer gets free patches (ended June 2026). Plan a move to 4.x.

## Decisions made where the two specs differed
| Topic | Choice |
|---|---|
| Database | PostgreSQL default, MySQL profile |
| RequestHelper | Removed. The service calls `EmployeeMapper` |
| Get by ID | `POST /api/employees/get-by-id`, body `{"id":1}`, returns bare `{name, number}` |
| Create and list | `/api/v1/employees`, wrapped in `{message, data}` |
| Records | None; every class is a normal class |

## Structure and responsibilities (under src/main/java/com/example/employee)
| Package | Responsibility and why it exists |
|---|---|
| controller | HTTP mapping, `@Valid`, one service call. Thin so HTTP concerns stay apart from rules |
| service, service.impl | Business rules, transactions, orchestration. Reusable from any entry point |
| repository | Database access through Spring Data JPA |
| entity | Table mapping. Never returned to clients, so schema changes do not break the API and the id stays private |
| requestModel / responseModel | The public contract, separate so clients cannot set server-owned fields |
| dto | Data passed between layers, independent of HTTP and JPA. `ErrorDto` is the error body |
| mapper | Request to DTO, DTO to entity, entity to DTO. Conversion lives in one place |
| responseHelper | DTO to response model and success wrapper |
| validation | Annotations (rules declared) and validators (rules executed) |
| exception | Business exceptions and the global handler |
| constant | Error codes, statuses and messages |
| configuration | Correlation ID filter |

## Request flow
**Create:** filter sets correlation ID → Jackson builds `EmployeeRequest` → `@Valid` runs validators → controller → service → mapper (request → DTO) → duplicate check → mapper (DTO → entity) → `save` → database generates id → mapper (entity → DTO) → response helper → 201.

**List:** controller → service → `findAll(Sort.by("id"))` → entity → DTO → response → 200.

**By ID:** validate `EmployeeIdRequest` → controller → service → `findById` → map and return 200, or throw `EmployeeNotFoundException` → handler → 404.

## Concepts
- **`@Constraint`** links an annotation to the validator class that enforces it.
- **`ConstraintValidator<A, T>`**: `initialize()` reads the annotation's attributes; `isValid()` checks each value and must be thread-safe, since instances can be reused.
- **`@Valid`**: while resolving the `@RequestBody` argument, Spring runs Hibernate Validator. Failures raise `MethodArgumentNotValidException` before the controller method runs.
- **`@RestControllerAdvice`**: Spring passes exceptions from controllers and argument resolution to the most specific `@ExceptionHandler`. Errors thrown in servlet filters do not reach it.
- **Error codes**: the `ErrorCode` enum ties code, message and status together, so they cannot drift apart.
- **IDENTITY**: Hibernate omits `id` from the INSERT; the database assigns it and Hibernate reads it back. This also disables JDBC insert batching.
- **Hibernate and the database**: it turns repository calls into SQL through JDBC and picks the dialect from the connection. `ddl-auto=validate` checks the schema at startup.
- **ErrorDto extras**: `path` shows which endpoint failed; `correlationId` (also the `X-Correlation-Id` header) matches a client report to log lines.
- **exceptionMessage** is a safe technical summary. Raw exception text and stack traces stay in the logs.

## Error codes
| Code | Meaning | HTTP |
|---|---|---|
| EMP-4000 | Several fields invalid | 400 |
| EMP-4001 / 4002 / 4003 | Name / number / ID invalid | 400 |
| EMP-4004 | Not found | 404 |
| EMP-4005 | Invalid request | 400 (also 404, 405, 415 for wrong URL, method, type) |
| EMP-4009 | Duplicate contact number (added rule) | 409 |
| EMP-5001 / 5002 | Unexpected / database error | 500 |

## Postman examples
Set the header `Content-Type: application/json`. Base URL `http://localhost:8080`.

**Create:** `POST /api/v1/employees`
```json
{"name": "Mayur Badhe", "number": "9876543210"}
```
201:
```json
{"message": "Employee created successfully", "data": {"name": "Mayur Badhe", "number": "9876543210"}}
```
**List:** `GET /api/v1/employees` → 200:
```json
{"message": "Employees fetched successfully", "data": [{"name": "Mayur Badhe", "number": "9876543210"}]}
```
**By ID:** `POST /api/employees/get-by-id` with `{"id": 1}` → 200:
```json
{"name": "Mayur Badhe", "number": "9876543210"}
```
**Invalid create:** `{"name": "M4yur", "number": "123"}` → 400:
```json
{"timestamp": "2026-12-25T10:30:00+05:30", "status": 400, "errorCode": "EMP-4000",
 "errorMessage": "Validation failed",
 "exceptionMessage": "Request validation failed for one or more fields",
 "path": "/api/v1/employees", "correlationId": "abc-123",
 "fieldErrors": {"name": "Employee name must contain only alphabets and spaces",
                 "number": "Employee number must contain exactly 10 digits"}}
```
**Not found:** `{"id": 999}` → 404:
```json
{"timestamp": "2026-12-25T10:31:00+05:30", "status": 404, "errorCode": "EMP-4004",
 "errorMessage": "Employee not found", "exceptionMessage": "No employee exists with id 999",
 "path": "/api/employees/get-by-id", "correlationId": "abc-124"}
```

## Before real production use
Add authentication (anyone can currently read every phone number), pagination on the list, and Flyway for schema changes.
