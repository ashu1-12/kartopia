# 🛒 Flipkart Clone — Spring Boot Backend

A full-featured eCommerce REST API backend built with Spring Boot, covering authentication, product management, cart, orders, payments, event-driven notifications, and more.

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 4.0.3 |
| Language | Java |
| Database | MySQL |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security + JWT |
| Messaging | Apache Kafka |
| Payment | Razorpay |
| Email | Spring Mail (Gmail SMTP) |
| API Docs | Springdoc OpenAPI (Swagger UI) |
| Build Tool | Maven |
| Utilities | Lombok, MapStruct |

---

## 📁 Project Structure

```
src/main/java/com/ecommerce/flipkartclone/
├── config/               # Security, JWT, CORS, Swagger config
├── controller/           # REST controllers (Auth, Product, Cart, Order, Payment, User, Category)
├── dto/                  # Request/Response DTOs
├── entity/               # JPA Entities (User, Product, Order, Cart, etc.)
├── exception/            # Global exception handling
├── kafka/                # Kafka producer config & consumer listeners
├── mapper/               # Object mappers (Product, Order, User)
├── repository/           # Spring Data JPA repositories
├── service/              # Service interfaces
└── serviceImpl/          # Service implementations
```

---

## ✅ Skills & Concepts Covered

### 1. Spring Boot Fundamentals
- Project setup with Spring Initializr
- Application properties configuration
- Layered architecture (Controller → Service → Repository)
- Bean lifecycle and dependency injection

### 2. RESTful API Design
- CRUD operations across all modules
- Proper use of HTTP methods (GET, POST, PUT, DELETE)
- DTOs to separate API contracts from entity models
- Record-based DTOs for clean, immutable request/response objects

### 3. Spring Data JPA & Hibernate
- Entity mapping with relationships (`@OneToMany`, `@ManyToOne`, `@OneToOne`)
- Custom queries in repositories
- `@Transactional` for atomic operations (e.g., order placement + stock deduction)
- `ddl-auto=update` for schema management

### 4. Spring Security + JWT Authentication
- Stateless JWT-based authentication
- Custom `JwtService` for token generation and validation
- `JwtAuthenticationFilter` for request interception
- Role-based access control (`USER`, `ADMIN`)
- `CustomUserDetailsService` for loading users from DB
- Password encoding with BCrypt
- CORS configuration for cross-origin requests

### 5. Exception Handling
- `@RestControllerAdvice` with `GlobalExceptionHandler`
- Custom exceptions: `ResourceNotFoundException`, `BadRequestException`
- Structured `ApiError` response format

### 6. Swagger / OpenAPI Documentation
- Full API documentation via Springdoc OpenAPI
- JWT Bearer token support in Swagger UI
- API metadata: title, version, contact, license, external docs

### 7. Apache Kafka (Event-Driven Architecture)
- Kafka producer in `OrderServiceImpl` and `PaymentServiceImpl`
- Kafka consumer in `KafkaConsumer` with `@KafkaListener`
- Two topics: `order-placed` and `payment-success`
- JSON serialization of event payloads
- Decoupled notification triggers via events

### 8. Payment Integration — Razorpay
- Razorpay order creation via SDK
- Payment signature verification using `Utils.verifyPaymentSignature`
- Mock payment mode for local testing
- Payment status tracking (`PENDING`, `PAID`) on orders
- Razorpay Order ID stored against app orders

### 9. Email Notifications — Spring Mail
- `JavaMailSender` with Gmail SMTP
- HTML-style plain text emails
- Order placed confirmation email
- Payment success confirmation email
- Error-safe email sending (never crashes the main flow)

### 10. Cart Management
- Cart auto-created per user
- Add, update, remove cart items
- Cart cleared on successful order placement

### 11. Order Management
- Order placement from cart
- Stock validation and deduction on order placement
- Order status tracking (`CREATED`, etc.)
- Order history per user

### 12. Category & Product Management
- Category CRUD
- Product CRUD with category association
- Stock quantity management
- Product mapper for clean response mapping

### 13. User Management
- User registration and profile update
- Role assignment
- User response DTO with sensitive field exclusion

### 14. Unit Testing
- JUnit 5 tests for core services
- `UserServiceImplTest`, `ProductServiceImplTest`, `CartServiceImplTest`, `OrderServiceImplTest`
- Mockito for mocking dependencies

---

## ⚙️ Prerequisites

- Java 17+
- MySQL 8+
- Apache Kafka (running on `localhost:9092`)
- Maven

---

## 🚀 Setup & Run

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/flipkart-clone.git
cd flipkart-clone
```

### 2. Create MySQL Database
```sql
CREATE DATABASE flipkart_clone;
```

### 3. Configure `application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/flipkart_clone?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password

jwt.secret=your_jwt_secret_key
jwt.expiration=86400000

razorpay.key.id=your_razorpay_key_id
razorpay.key.secret=your_razorpay_key_secret

spring.mail.username=your_gmail@gmail.com
spring.mail.password=your_gmail_app_password

spring.kafka.bootstrap-servers=localhost:9092
```

### 4. Start Kafka (Windows)
```cmd
# Step 1 — Generate UUID
bin\windows\kafka-storage.bat random-uuid

# Step 2 — Format storage (first time only)
bin\windows\kafka-storage.bat format -t <UUID> -c config\server.properties --standalone

# Step 3 — Start Kafka
bin\windows\kafka-server-start.bat config\server.properties
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

### 6. Access Swagger UI
```
http://localhost:8080/swagger-ui.html
```

---

## 🔌 API Endpoints Overview

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Products
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create product (Admin) |
| PUT | `/api/products/{id}` | Update product (Admin) |
| DELETE | `/api/products/{id}` | Delete product (Admin) |

### Categories
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | Get all categories |
| POST | `/api/categories` | Create category (Admin) |

### Cart
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/cart/{userId}` | Get user's cart |
| POST | `/api/cart/{userId}/add` | Add item to cart |
| DELETE | `/api/cart/{userId}/remove/{itemId}` | Remove item from cart |

### Orders
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders/{userId}/place` | Place order from cart |
| GET | `/api/orders/{userId}` | Get user's orders |
| GET | `/api/orders/{userId}/{orderId}` | Get specific order |

### Payment
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payment/create` | Create Razorpay payment order |
| POST | `/api/payment/verify` | Verify payment signature |

### Users
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/{id}` | Get user profile |
| PUT | `/api/users/{id}` | Update user profile |

---

## 🔄 Kafka Event Flow

```
User places order
      │
      ▼
OrderServiceImpl.placeOrderFromCart()
      │
      ├──► Kafka: topic "order-placed" {orderId, userId}
      │              │
      │              ▼
      │         KafkaConsumer.handleOrderPlaced()
      │              │
      │              ▼
      │         NotificationService.sendOrderPlacedEmail()
      │
      ▼
User completes payment
      │
      ▼
PaymentServiceImpl.verifyPayment()
      │
      ├──► Updates Order.paymentStatus = PAID
      │
      └──► Kafka: topic "payment-success" {orderId}
                     │
                     ▼
               KafkaConsumer.handlePaymentSuccess()
                     │
                     ▼
               NotificationService.sendPaymentSuccessEmail()
```

---

## 💳 Payment Flow

```
1. Frontend calls POST /api/payment/create  →  Returns Razorpay order ID
2. Frontend opens Razorpay checkout modal
3. User pays → Razorpay returns (razorpayOrderId, paymentId, signature)
4. Frontend calls POST /api/payment/verify
5. Backend verifies signature → Updates order to PAID
6. Kafka event fires → Payment success email sent
```

> **Note:** Currently running in mock mode for local testing. To enable real Razorpay, uncomment the original implementation in `PaymentServiceImpl.java`.

---

## 🧪 Running Tests

```bash
mvn test
```

Tests cover: `UserService`, `ProductService`, `CartService`, `OrderService`

---

## 🔐 Security Notes

- Never commit real credentials to Git
- Use environment variables or a `.env` file for secrets
- The `jwt.secret` should be a strong Base64-encoded key
- Use Gmail App Password (not your real Gmail password) for mail config

---

## 👨‍💻 Author

Built as a learning project to cover full-stack Spring Boot backend development including security, messaging, payment integration, and notification systems.
