# GENZ System Architecture

```text
Customer / Admin Browser
        |
        v
Vite Frontend (HTML5 / CSS3 / ES6+ / Three.js / GSAP / Lenis)
   http://localhost:5173   (proxies /api & /uploads -> :8080)
        |
        v  REST API (JSON + Bearer JWT for /api/admin/**)
Spring Security Filter Chain (JwtAuthenticationFilter)
        |
        v
Controller Layer (validation, HTTP status codes, Swagger docs)
        |
        v
Service Layer (business rules, transactions, mail dispatch, idempotency)
        |
        v
Repository Layer (Spring Data JPA / Hibernate ORM)
        |
        v
MySQL 8.x Database (managed by Flyway migrations)
```

## Key Design Decisions
- **Zero business logic in controllers**: Controllers delegate strictly to services and exchange DTOs instead of JPA entities.
- **Idempotency keys**: Appointment and order enquiry forms generate a UUID `idempotencyKey` so retrying after a transient SMTP error never creates duplicate database rows.
- **Honest email notifications**: If SMTP is unconfigured or fails, the customer record is preserved in MySQL and `notificationStatus` records `SKIPPED_UNCONFIGURED` or `FAILED`. Admins can retry email delivery from the dashboard.
- **Stateless JWT security**: Admin endpoints require `ROLE_ADMIN`. Passwords are stored exclusively as BCrypt hashes (strength 12).
