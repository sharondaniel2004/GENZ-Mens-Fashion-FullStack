# Database Setup (MySQL 8.x + Flyway)

Create the database once before starting Spring Boot:

```sql
CREATE DATABASE genz_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Flyway runs automatically on backend startup from `backend/src/main/resources/db/migration/`:
- `V1__initial_schema.sql` — Creates all 8 tables (`admins`, `customers`, `products`, `product_images`, `appointments`, `order_enquiries`, `order_enquiry_items`, `contact_enquiries`) with primary keys, foreign keys, unique constraints, and indexes.
- `V2__seed_dev_data.sql` — Inserts **clearly marked sample development shirts** (`is_sample = TRUE`). Replace them inside the Admin Dashboard (`http://localhost:5173/#admin`).

Hibernate is set to `spring.jpa.hibernate.ddl-auto=validate`, so Flyway is the single source of truth for schema changes.
