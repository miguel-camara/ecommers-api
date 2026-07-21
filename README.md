# E-Commerce Backend

Spring Boot REST API for an e-commerce platform with JWT authentication.

## Tech Stack

- **Spring Boot 3.4** — application framework
- **Spring Security** — authentication & authorization
- **Spring Data JPA** — persistence
- **JWT (jjwt 0.12)** — stateless authentication
- **H2** — development database (in-memory)
- **PostgreSQL** — production database
- **Lombok** — boilerplate reduction
- **Maven** — build tool

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+

### Run (Development)

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. H2 console is available at `/h2-console`.

### Run (Production)

Set environment variables and activate the `prod` profile:

```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/ecommerce
export DATABASE_USER=user
export DATABASE_PASSWORD=pass
mvn spring-boot:run -Dspring.profiles.active=prod
```

## API Endpoints

### Authentication

| Method | Endpoint             | Description        | Auth Required |
| ------ | -------------------- | ------------------ | ------------- |
| POST   | `/api/auth/register` | Create a new user  | No            |
| POST   | `/api/auth/login`    | Authenticate & get JWT | No        |

**Register request body:**

```json
{
  "email": "user@example.com",
  "password": "123456",
  "fullName": "John Doe"
}
```

**Login request body:**

```json
{
  "email": "user@example.com",
  "password": "123456"
}
```

**Response (both):**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "user@example.com",
  "fullName": "John Doe",
  "role": "USER"
}
```

### Products

| Method | Endpoint                         | Description              | Auth Required    |
| ------ | -------------------------------- | ------------------------ | ---------------- |
| GET    | `/api/products`                  | List all products        | No               |
| GET    | `/api/products/{id}`             | Get product by ID        | No               |
| GET    | `/api/products/category/{cat}`   | Filter by category       | No               |
| GET    | `/api/products/search?name=...`  | Search by name           | No               |
| POST   | `/api/products`                  | Create product           | Admin            |
| PUT    | `/api/products/{id}`             | Update product           | Admin            |
| DELETE | `/api/products/{id}`             | Delete product           | Admin            |

**Product request body (POST/PUT):**

```json
{
  "name": "Wireless Mouse",
  "description": "Ergonomic wireless mouse",
  "price": 29.99,
  "stock": 100,
  "category": "Electronics",
  "imageUrl": "https://example.com/mouse.jpg"
}
```

### Authentication Header

For protected endpoints, include the JWT token:

```
Authorization: Bearer <token>
```

## Project Structure

```
src/main/java/com/ecommerce/backend/
├── BackendApplication.java        — Entry point
├── config/
│   ├── SecurityConfig.java        — Security rules & filter chain
│   ├── JwtService.java            — Token creation & validation
│   └── JwtAuthFilter.java         — JWT request filter
├── controller/
│   ├── AuthController.java        — Login & register endpoints
│   ├── ProductController.java     — Product CRUD endpoints
│   └── GlobalExceptionHandler.java
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   └── AuthResponse.java
├── model/
│   ├── User.java                  — User entity (implements UserDetails)
│   ├── Role.java                  — USER / ADMIN enum
│   └── Product.java               — Product entity
├── repository/
│   ├── UserRepository.java
│   └── ProductRepository.java
└── service/
    ├── AuthService.java
    ├── ProductService.java
    └── UserDetailsServiceImpl.java
```

## Default Roles

- `USER` — default role assigned on registration
- `ADMIN` — must be set manually in the database
