# GENZ REST API Documentation

Interactive Swagger UI is served at:
`http://localhost:8080/swagger-ui/index.html`

## Public Endpoints
| Method | Endpoint | Purpose |
| :--- | :--- | :--- |
| `GET` | `/api/products` | Paginated list of active products (`?search=&page=0&size=12`) |
| `GET` | `/api/products/{id}` | Single active product details |
| `GET` | `/api/products/category/{category}` | Filter active products (`CASUAL`, `OVERSIZED`, `STREETWEAR`, `FORMAL`, `PREMIUM`, `CUSTOM`) |
| `POST` | `/api/appointments` | Submit a custom stitching appointment request (prevents past dates, supports `idempotencyKey`) |
| `POST` | `/api/orders/enquiry` | Submit an order enquiry from the bag |
| `POST` | `/api/contact` | Submit a general contact enquiry |
| `GET/POST` | `/api/webhooks/whatsapp` | Optional Meta WhatsApp Business Platform webhook |

## Admin Endpoints (Requires `Authorization: Bearer <JWT>`)
| Method | Endpoint | Purpose |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Authenticate admin and return JWT |
| `GET` | `/api/admin/dashboard` | Live MySQL counts (products, appointments, order/contact enquiries) |
| `GET` | `/api/admin/products` | List all products (active + inactive) |
| `POST` | `/api/admin/products` | Create product |
| `PUT` | `/api/admin/products/{id}` | Update product |
| `DELETE` | `/api/admin/products/{id}` | Deactivate (`?hard=false`) or delete (`?hard=true`) product |
| `POST` | `/api/admin/products/{id}/images` | Upload JPEG/PNG/WebP product image |
| `GET` | `/api/admin/appointments` | Search/filter appointments (`?status=&q=`) |
| `GET` | `/api/admin/appointments/{id}` | Single appointment details |
| `PUT` | `/api/admin/appointments/{id}/status` | Update status (`PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED`) |
| `POST` | `/api/admin/appointments/{id}/resend-email` | Retry business notification email |
| `GET` | `/api/admin/orders` | List order enquiries (`?status=`) |
| `GET` | `/api/admin/orders/{id}` | Single order enquiry details |
| `PUT` | `/api/admin/orders/{id}/status` | Update enquiry status |
| `GET` | `/api/admin/contacts` | List contact enquiries |
