# ShopIT — Spring Boot Backend

Converted from Express/Node.js + MongoDB to Spring Boot 3 + Spring Data MongoDB.

## Tech Stack

| Node.js (original)        | Spring Boot (converted)              |
|---------------------------|--------------------------------------|
| Express                   | Spring Web (REST Controllers)        |
| Mongoose                  | Spring Data MongoDB + MongoTemplate  |
| passport-local            | Custom login via PasswordService     |
| passport-jwt              | JwtAuthFilter + JwtUtil              |
| express-session           | Stateless JWT (no sessions)          |
| crypto.pbkdf2 (310000 it) | PBKDF2WithHmacSHA256 (310000 it)     |
| nodemailer                | Spring Boot Mail (JavaMailSender)    |
| stripe                    | stripe-java SDK                      |
| multer                    | Spring MultipartFile                 |
| cors exposedHeaders       | CorsConfiguration.setExposedHeaders  |
| mongoose timestamps       | @CreatedDate / @LastModifiedDate     |

## Project Structure

```
src/main/java/com/shopit/
├── ShopitApplication.java
├── config/
│   ├── MongoConfig.java          # Enables auditing (@CreatedDate etc.)
│   ├── SecurityConfig.java       # JWT filter chain, CORS, stateless auth
│   └── WebConfig.java            # Static file serving (build/ directory)
├── controller/
│   ├── AuthController.java       # /auth/**
│   ├── ProductController.java    # /products/**
│   ├── CartController.java       # /cart/**
│   ├── OrderController.java      # /orders/**
│   ├── BrandController.java      # /brands/**
│   ├── CategoryController.java   # /categories/**
│   ├── UserController.java       # /users/**
│   ├── StripeController.java     # /create-payment-intent, /webhook
│   └── FileUploadController.java # /upload
├── dto/
│   ├── AuthResponse.java
│   ├── CartRequest.java
│   ├── LoginRequest.java
│   ├── PaymentIntentRequest.java
│   ├── ResetPasswordRequest.java
│   ├── SignupRequest.java
│   └── UserResponse.java
├── exception/
│   └── GlobalExceptionHandler.java
├── model/
│   ├── Brand.java
│   ├── Cart.java
│   ├── Category.java
│   ├── Order.java
│   ├── Product.java
│   └── User.java
├── repository/
│   ├── BrandRepository.java
│   ├── CartRepository.java
│   ├── CategoryRepository.java
│   ├── OrderRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
├── security/
│   ├── JwtAuthFilter.java        # Reads JWT from cookie → sets SecurityContext
│   └── JwtUtil.java              # Token generation & validation
└── service/
    ├── AuthService.java
    ├── BrandService.java
    ├── CartService.java
    ├── CategoryService.java
    ├── EmailService.java         # Nodemailer equivalent + invoiceTemplate
    ├── OrderService.java
    ├── PasswordService.java      # PBKDF2 matching Node crypto exactly
    ├── ProductService.java
    └── UserService.java
```

## Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+
- MongoDB (local or Atlas)

### 1. Configure environment variables

```bash
cp .env.example .env
# Fill in your values
```

Set them as environment variables before running, or update `application.properties` directly.

### 2. Build & run

```bash
./mvnw spring-boot:run
```

Or build a JAR:

```bash
./mvnw clean package
java -jar target/shopit-0.0.1-SNAPSHOT.jar
```

## API Endpoints

All endpoints match the original Express routes exactly.

### Auth (public — no token required)
| Method | Path                        | Description           |
|--------|-----------------------------|-----------------------|
| POST   | /auth/signup                | Register new user     |
| POST   | /auth/login                 | Login, sets JWT cookie|
| GET    | /auth/check                 | Verify current session|
| GET    | /auth/logout                | Clear JWT cookie      |
| POST   | /auth/reset-password-request| Send reset email      |
| POST   | /auth/reset-password        | Set new password      |

### Products (requires JWT cookie)
| Method | Path           | Description                                    |
|--------|----------------|------------------------------------------------|
| GET    | /products      | List all (filter/sort/paginate via query params)|
| POST   | /products      | Create product                                 |
| GET    | /products/:id  | Get product by ID                              |
| PATCH  | /products/:id  | Update product                                 |

### Cart (requires JWT cookie)
| Method | Path       | Description          |
|--------|------------|----------------------|
| GET    | /cart      | Get user's cart      |
| POST   | /cart      | Add item to cart     |
| PATCH  | /cart/:id  | Update cart item     |
| DELETE | /cart/:id  | Remove cart item     |

### Orders (requires JWT cookie)
| Method | Path         | Description                         |
|--------|--------------|-------------------------------------|
| POST   | /orders      | Create order (sends invoice email)  |
| GET    | /orders/own  | Get current user's orders           |
| GET    | /orders      | Get all orders (admin, paginated)   |
| PATCH  | /orders/:id  | Update order status                 |
| DELETE | /orders/:id  | Delete order                        |

### Brands & Categories (requires JWT cookie)
| Method | Path          | Description       |
|--------|---------------|-------------------|
| GET    | /brands       | List all brands   |
| POST   | /brands       | Create brand      |
| GET    | /categories   | List all categories|
| POST   | /categories   | Create category   |

### Users (requires JWT cookie)
| Method | Path        | Description              |
|--------|-------------|--------------------------|
| GET    | /users/own  | Get authenticated user   |
| PATCH  | /users/:id  | Update user profile      |

### Payments
| Method | Path                    | Description                     |
|--------|-------------------------|---------------------------------|
| POST   | /create-payment-intent  | Create Stripe payment intent    |
| POST   | /webhook                | Stripe webhook (raw body)       |
| POST   | /upload                 | Upload file (multipart/form-data)|

## Key Notes

### Password Compatibility
Passwords are hashed with **PBKDF2WithHmacSHA256** at **310,000 iterations** with a **32-byte key** — identical to the original Node.js `crypto.pbkdf2` call. Existing user passwords from MongoDB are fully compatible.

### JWT Cookie
The JWT is read from the `jwt` HttpOnly cookie on every request, exactly matching the original `cookieExtractor` in `common.js`.

### Gmail Setup
Use a Gmail **App Password** (not your regular password). Enable 2FA on your Google account, then generate an App Password at myaccount.google.com/apppasswords.
