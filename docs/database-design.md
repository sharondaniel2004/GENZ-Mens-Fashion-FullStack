# GENZ Database Design (ER Diagram & Relationships)

```text
+------------------+       +-----------------------+
|    products      |1     *|    product_images     |
|------------------|-------|-----------------------|
| PK id            |       | PK id                 |
| UK sku           |       | FK product_id         |
|    product_name  |       |    image_url          |
|    category      |       |    is_primary         |
|    price         |       +-----------------------+
|    active        |
+------------------+
         |1
         | (referenced by snapshot)
         v*
+-----------------------+       *      1+--------------------+
|  order_enquiry_items  |---------------|  order_enquiries   |
|-----------------------|               |--------------------|
| PK id                 |               | PK id              |
| FK order_enquiry_id   |               | UK reference_code  |
| FK product_id         |               | UK idempotency_key |
|    selected_size      |               | FK customer_id     |
|    selected_colour    |               |    total_estimated |
|    quantity           |               |    status          |
|    line_total         |               +--------------------+
+-----------------------+                          |
                                                   | *
                                                   v 1
+------------------+                    +--------------------+
|     admins       |                    |     customers      |
|------------------|                    |--------------------|
| PK id            |                    | PK id              |
| UK email         |                    |    full_name       |
|    password_hash |                    |    mobile_number   |
|    role          |                    |    email           |
+------------------+                    +--------------------+
                                                   | 1
                                                   | *
+------------------+                    +--------------------+
|contact_enquiries |                    |    appointments    |
|------------------|                    |--------------------|
| PK id            |                    | PK id              |
| UK reference_code|                    | UK reference_code  |
|    full_name     |                    | UK idempotency_key |
|    subject       |                    | FK customer_id     |
|    message       |                    |    preferred_date  |
+------------------+                    |    status          |
                                        +--------------------+
```

## Relationships Explained
- `products` 1-to-many `product_images`: Each shirt can store multiple gallery images (`ON DELETE CASCADE`).
- `customers` 1-to-many `appointments`: One customer can book multiple custom stitching appointments.
- `customers` 1-to-many `order_enquiries`: One customer can submit multiple shirt order enquiries.
- `order_enquiries` 1-to-many `order_enquiry_items`: One order enquiry holds one or more selected shirts, capturing `product_name_snapshot` and `unit_price_snapshot` so future price edits never distort historical enquiries.
