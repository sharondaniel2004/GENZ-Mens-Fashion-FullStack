# Java Developer Guide — Understanding GENZ File by File

This guide explains how every Java, Spring Boot, JPA, and Security concept works inside GENZ so you can confidently present it as a portfolio project.

## 1. Java Concepts Used
- **Encapsulation:** Entity fields (`Product`, `Appointment`, `Admin`) are `private` with controlled accessors (generated cleanly via Lombok `@Getter`/`@Setter`).
- **Constructor Injection:** Every controller and service uses `@RequiredArgsConstructor` with `private final` dependencies, guaranteeing immutability and easy unit testing with Mockito.
- **Enums:** `ProductCategory`, `AppointmentStatus`, `OrderEnquiryStatus`, and `NotificationStatus` prevent invalid magic strings.
- **Interfaces:** Repositories (`ProductRepository`, `AppointmentRepository`, etc.) extend `JpaRepository<Entity, Long>`, letting Spring Data generate SQL implementations at runtime.
- **Records:** `EmailNotificationService.MailResult` uses a Java 21 `record` for immutable result tuples.
- **Streams:** Used in `ProductService.splitCsv()` and `OrderEnquiryService.toResponse()` to map entities cleanly to DTOs.
- **Exception Handling:** Custom `ResourceNotFoundException` and `BadRequestException` are mapped centrally in `GlobalExceptionHandler` (`@RestControllerAdvice`).

## 2. Spring Boot Concepts Used
- **`GenzApplication.java`:** Bootstraps the Spring container, embedded Tomcat, component scanning, and Flyway.
- **DTO Pattern:** Public and admin APIs exchange `request/` and `response/` DTOs (`ProductRequest`, `ProductResponse`), never raw JPA entities.
- **Validation:** Jakarta Bean Validation annotations (`@NotBlank`, `@Email`, `@FutureOrPresent`, `@DecimalMin`) trigger automatically when `@Valid` is present on controller parameters.
- **Transactions:** `@Transactional` ensures appointment creation + customer upsert succeed atomically; `@Transactional(readOnly = true)` optimizes read queries.
- **Lombok:** Eliminates repetitive boilerplate (getters, setters, builders, SLF4J loggers) while keeping domain classes readable.

## 3. Spring Security & JWT Flow
1. Admin calls `POST /api/auth/login` with email & password.
2. `AuthenticationManager` delegates to `AdminUserDetailsService` and compares the raw password against the BCrypt hash in MySQL.
3. On success, `JwtService` issues a signed HMAC-SHA JWT containing the email, `role`, and expiration timestamp.
4. Every subsequent request to `/api/admin/**` passes through `JwtAuthenticationFilter`, which validates the `Authorization: Bearer <token>` header and populates the `SecurityContextHolder`.

## 4. End-to-End Appointment Flow
1. Customer fills `#custom-stitching` in the browser (`frontend/src/sections/customStitching.js`).
2. JavaScript generates a UUID `idempotencyKey` and sends `POST /api/appointments` via Vite's proxy to Spring Boot.
3. `AppointmentController` validates input with `@Valid`.
4. `AppointmentService` checks past dates, checks `idempotencyKey`, finds/creates the `Customer`, generates a `GNZ-APT-...` reference code, and saves the `Appointment` in MySQL as `PENDING`.
5. `EmailNotificationService` attempts SMTP delivery to `sharondaniel24@gmail.com` and records `SENT`, `SKIPPED_UNCONFIGURED`, or `FAILED` cleanly.
6. The frontend shows the reference code, honest notification status, and a prefilled WhatsApp button (`https://wa.me/918248073438?text=...`).
