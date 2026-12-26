# GENZ — Full-Stack Java Fashion E-Commerce Platform

Complete Java 21 + Spring Boot 3.3.5 + MySQL 8 + Flyway backend paired with a Vite + Three.js + GSAP ScrollTrigger + Lenis frontend for **GENZ** (Men's Fashion, Original Shirts & Custom Stitching — Coimbatore, Tamil Nadu, India).

- **WhatsApp:** +91 8248073438 (`https://wa.me/918248073438`)
- **Business Email:** `sharondaniel24@gmail.com`
- **Local Frontend:** `http://localhost:5173`
- **Admin Dashboard:** `http://localhost:5173/#admin`
- **Backend API:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

---

## Technology Stack & Versions

| Layer | Technology | Version |
| :--- | :--- | :--- |
| Language | Java LTS | 21 |
| Backend Framework | Spring Boot (Web, Data JPA, Security, Validation, Mail) | 3.3.5 |
| ORM | Hibernate ORM (managed by Spring Boot) | 6.5.x |
| Database | MySQL | 8.x |
| Migrations | Flyway (`flyway-core`, `flyway-mysql`) | Managed by Boot 3.3.5 |
| JWT Auth | JJWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | 0.12.6 |
| API Docs | Springdoc OpenAPI / Swagger UI | 2.6.0 |
| Testing | JUnit 5, Mockito, Spring Boot Test, MockMvc, H2 (test) | Managed by Boot 3.3.5 |
| Frontend | Vite, ES6+ JavaScript, HTML5, CSS3 | Vite 6.0.1 |
| 3D & Animation | Three.js, GSAP + ScrollTrigger, Lenis | 0.170.0 / 3.12.5 / 1.1.18 |

---

## Quick Start on Windows 11 (VS Code)

### 1. Prerequisites
- **Java JDK 21** (`java -version`)
- **Node.js 18+** (`node -v`)
- **MySQL 8.x** running locally on port `3306`
- **VS Code** — accept the recommended extensions prompt (from `.vscode/extensions.json`):
  1. Extension Pack for Java
  2. Spring Boot Extension Pack
  3. Debugger for Java
  4. Maven for Java
  5. MySQL client extension

Maven does **not** need to be installed separately — `backend/mvnw.cmd` downloads Apache Maven 3.9.9 automatically on first run.

### 2. Create the MySQL Database
```sql
CREATE DATABASE genz_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
Flyway will automatically execute `V1__initial_schema.sql` and `V2__seed_dev_data.sql` when the backend starts.

### 3. Configure Environment Variables (PowerShell)
```powershell
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="replace-with-a-random-string-at-least-32-characters-long"
$env:GENZ_ADMIN_EMAIL="admin@genz.local"
$env:GENZ_ADMIN_PASSWORD="StrongPassword@2026"

# Optional SMTP (required only for live email delivery)
$env:MAIL_HOST="smtp.gmail.com"
$env:MAIL_PORT="587"
$env:MAIL_USERNAME="your_gmail@gmail.com"
$env:MAIL_PASSWORD="your_16_char_app_password"
```
> **Security:** Never hardcode real passwords or commit `.env`. Admin accounts are hashed with BCrypt on startup by `AdminInitializer.java`.

### 4. Start Backend & Frontend
Option A — Double-click **`start-genz.bat`**.

Option B — Two VS Code terminals:
```bash
# Terminal 1 (Backend)
cd backend
mvnw.cmd spring-boot:run

# Terminal 2 (Frontend)
cd frontend
npm install
npm run dev
```

### 5. Run Automated Tests
```bash
# Backend (JUnit 5 + Mockito + MockMvc with H2 test DB)
cd backend
mvnw.cmd test

# Frontend (Node built-in test runner)
cd frontend
npm test
```

---

## Pending External Configuration (By Design)
- **SMTP Email Delivery:** Skips cleanly with status `SKIPPED_UNCONFIGURED` until `MAIL_USERNAME` and `MAIL_PASSWORD` are set. Failed emails preserve saved MySQL records and can be retried in the Admin Dashboard.
- **Meta WhatsApp Business Webhook:** Disabled by default (`META_WHATSAPP_ENABLED=false`). Click-to-chat (`wa.me/918248073438`) works immediately without credentials. See `docs/whatsapp-meta-setup.md`.
- **Product Photography:** Sample SVG studio placeholders are included in `frontend/public/images/`. Upload real photos through `#admin` -> Products.

## Documentation Index
- `docs/architecture.md` — Layered architecture & request flow diagrams
- `docs/database-design.md` — ER diagram, tables, indexes, and Flyway migrations
- `docs/api-documentation.md` — Complete REST endpoint reference
- `docs/java-developer-guide.md` — Beginner-friendly walkthrough of Java, Spring Boot, JPA, Security & JWT concepts in GENZ
- `docs/whatsapp-meta-setup.md` — Optional Meta WhatsApp Business Platform webhook guide
- `database/README.md` — MySQL setup & seeding notes
