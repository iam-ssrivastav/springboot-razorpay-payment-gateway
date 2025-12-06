# Razorpay Payment Gateway Demo

A full-featured Spring Boot application demonstrating Razorpay payment gateway integration with user authentication and a premium UI.

## Features

- ✅ **User Authentication** - Register, login, logout with Spring Security
- ✅ **Razorpay Integration** - Complete payment flow with signature verification
- ✅ **Premium UI** - Modern glassmorphic design with animations
- ✅ **Order Management** - Create orders, track payment status
- ✅ **User Dashboard** - View order history and purchase products
- ✅ **Secure Payments** - Signature verification for tamper-proof transactions

## Tech Stack

- **Backend**: Spring Boot 3.2, Spring Security, Spring Data JPA
- **Database**: H2 (in-memory)
- **Frontend**: Thymeleaf, CSS3 with glassmorphism
- **Payment**: Razorpay Java SDK

## Architecture

![Architecture Diagram](docs/architecture.png)

### System Components

| Layer | Components | Purpose |
|-------|------------|---------|
| **Client** | Landing, Login, Dashboard, Checkout | User interface with Razorpay.js |
| **Security** | Spring Security, BCrypt, Sessions | Authentication & Authorization |
| **Controllers** | Auth, Home, Order, Payment | REST endpoints & page rendering |
| **Services** | Auth, Order, Razorpay | Business logic & payment processing |
| **Repositories** | User, Order, Payment | Database operations |
| **External** | H2 Database, Razorpay API | Data storage & payment gateway |

## Payment Flow

```
User → Click Pay → Create Order (Backend) → Razorpay API → Order ID
                                                              ↓
User ← Success Page ← Verify Signature ← Payment Response ← Razorpay Popup
```
## Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Razorpay Test Account (sign up at [razorpay.com](https://razorpay.com))

### Setup

1. **Clone and navigate to the project**:
   ```bash
   cd razorpay-payment-demo
   ```

2. **Update Razorpay credentials** in `src/main/resources/application.yml`:
   ```yaml
   razorpay:
     key:
       id: rzp_test_YOUR_KEY_ID
       secret: YOUR_KEY_SECRET
   ```

3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Open in browser**: http://localhost:8080

## Usage Flow

1. **Register** a new account at `/register`
2. **Login** with your credentials at `/login`
3. **Browse products** on the dashboard
4. **Click "Buy Now"** on any product
5. **Complete payment** using Razorpay checkout
6. **View order history** on your dashboard

## Test Card Details (Razorpay Test Mode)

| Card Number | Expiry | CVV |
|-------------|--------|-----|
| 4111 1111 1111 1111 | Any future date | Any 3 digits |

**Test OTP**: Any 4-6 digit number

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Landing page |
| GET | `/login` | Login page |
| GET | `/register` | Registration page |
| POST | `/register` | Process registration |
| GET | `/dashboard` | User dashboard (protected) |
| GET | `/checkout` | Checkout page (protected) |
| POST | `/api/orders/create` | Create order (protected) |
| POST | `/api/payment/verify` | Verify payment (protected) |
| GET | `/payment/success` | Payment success page |
| GET | `/payment/failure` | Payment failure page |

## Project Structure

```
src/main/java/com/payment/razorpay/
├── config/
│   ├── RazorpayConfig.java      # Razorpay client configuration
│   └── SecurityConfig.java       # Spring Security configuration
├── controller/
│   ├── AuthController.java       # Login/Register endpoints
│   ├── HomeController.java       # Landing/Dashboard pages
│   ├── OrderController.java      # Order operations
│   └── PaymentController.java    # Payment verification
├── dto/
│   ├── OrderRequest.java
│   ├── OrderResponse.java
│   ├── PaymentVerificationRequest.java
│   └── RegisterRequest.java
├── entity/
│   ├── Order.java
│   ├── OrderStatus.java
│   ├── Payment.java
│   ├── Role.java
│   └── User.java
├── repository/
│   ├── OrderRepository.java
│   ├── PaymentRepository.java
│   └── UserRepository.java
├── security/
│   └── CustomUserDetailsService.java
├── service/
│   ├── AuthService.java
│   ├── OrderService.java
│   └── RazorpayService.java
└── RazorpayPaymentApplication.java
```

## H2 Database Console

Access the H2 console at: http://localhost:8080/h2-console

- **JDBC URL**: `jdbc:h2:mem:paymentdb`
- **Username**: `sa`
- **Password**: (leave empty)

## Security Features

- BCrypt password encoding
- Session-based authentication
- CSRF protection for web forms
- Role-based access control (USER, ADMIN)
- Razorpay signature verification (HMAC SHA256)

## Author

**Shivam Srivastav**

## License

MIT License
