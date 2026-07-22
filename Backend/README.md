# 🛒 Full Stack E-Commerce Application

> A complete, production-style Full Stack E-Commerce web application built with **React 18 + TypeScript + Vite** on the frontend and **Spring Boot 3 (Java 23)** on the backend, backed by **MySQL**. The platform supports customer-facing shopping flows (browse, cart, wishlist, checkout, orders, payments, reviews, wallet, coupons) as well as a full admin panel for catalog and order management.

![Java](https://img.shields.io/badge/Java-23-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen)
![React](https://img.shields.io/badge/React-18.3.1-blue)
![TypeScript](https://img.shields.io/badge/TypeScript-5.5.3-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Key Features](#key-features)
3. [Technology Stack](#technology-stack)
4. [System Architecture](#system-architecture)
5. [Project Structure](#project-structure)
6. [Database Design](#database-design)
7. [Authentication & Security](#authentication--security)
8. [REST API Documentation](#rest-api-documentation)
9. [End-to-End Workflows](#end-to-end-workflows)
10. [Setup & Installation](#setup--installation)
11. [Environment Configuration](#environment-configuration)
12. [Deployment Guide](#deployment-guide)
13. [Testing](#testing)
14. [Error Handling & Conventions](#error-handling--conventions)
15. [Screenshots](#screenshots)
16. [Roadmap](#roadmap)
17. [Contributing](#contributing)
18. [License](#license)

---

## Project Overview

This repository contains a modern, full-stack e-commerce platform split into two independently deployable applications that communicate over a REST API:

- **`Frontend/`** — A **React 18 + TypeScript** single-page application, bundled with **Vite**, styled using **Tailwind CSS**, and communicating with the backend via **Axios**. It provides the storefront (product browsing, cart, wishlist, checkout, order tracking) as well as an admin dashboard for catalog and order operations.
- **`Backend/`** — A **Spring Boot 3 (Java 23)** REST API that exposes secured endpoints for authentication, catalog management, cart/wishlist operations, checkout, payments, coupons, reviews, wallet, and address management. It uses **Spring Data JPA / Hibernate** for persistence against a **MySQL** database, **Spring Security + JWT** for stateless authentication, **MapStruct** for entity↔DTO mapping, **Lombok** to reduce boilerplate, and **SpringDoc OpenAPI** for auto-generated Swagger documentation.

The two applications are decoupled — the frontend never talks to the database directly. Every piece of data displayed in the UI (products, prices, stock, cart contents, order history, wallet balance, etc.) originates from a backend REST call, and every mutation (adding to cart, placing an order, applying a coupon) is persisted through the backend's service and repository layers into MySQL.

This README documents the tech stack, architecture, database model, security design, every REST endpoint, and the full end-to-end request lifecycle for each major feature, so that a new contributor (or your future self) can clone the repo and be productive within minutes.

---

## Key Features

### 👤 Customer-Facing
| Feature | Description |
|---|---|
| **Registration & Login** | Email/password registration with hashed passwords (BCrypt) and JWT-based login. |
| **Product Browsing** | Paginated product listing, category filtering, keyword search, sorting by price/rating. |
| **Product Details** | Full product detail page with images, description, price, stock, and reviews. |
| **Shopping Cart** | Add/update/remove items, quantity adjustment, live subtotal calculation. |
| **Wishlist** | Save products for later; move wishlist items into the cart. |
| **Checkout** | Address selection, coupon application, order summary, and payment initiation. |
| **Coupons & Discounts** | Apply promo codes at checkout with backend-side validation of eligibility and expiry. |
| **Orders** | Order history, order status tracking, order detail view with line items. |
| **Payments** | Payment processing hook (e.g., gateway integration point) tied to order confirmation. |
| **Reviews & Ratings** | Submit and view star ratings and written reviews per product. |
| **Wallet** | View wallet balance, credit/debit transaction history (e.g., refunds, cashback). |
| **Address Book** | Add, edit, delete, and set a default shipping address. |

### 🛠️ Admin
| Feature | Description |
|---|---|
| **Product CRUD** | Create, update, delete, and list products, including image upload. |
| **Category CRUD** | Manage the category hierarchy used for navigation and filtering. |
| **Order Management** | View all orders, update order/shipment status. |
| **User Management** | View registered users, manage roles/status. |
| **Image Upload** | Upload and serve product images via a dedicated upload endpoint. |

---

## Technology Stack

### Frontend

| Technology | Version | Purpose |
|---|---|---|
| **React** | 18.3.1 | Core UI library — component-based rendering, hooks, concurrent features. |
| **TypeScript** | 5.5.3 | Static typing across components, services, and API contracts. |
| **Vite** | 5.4.2 | Dev server + build tool — fast HMR and optimized production bundles. |
| **Axios** | 1.18.1 | HTTP client for all REST calls to the Spring Boot backend, including interceptors for JWT attachment and error handling. |
| **React Router DOM** | 6.30.4 | Client-side routing for public, protected (customer), and admin routes. |
| **Tailwind CSS** | 3.4.1 | Utility-first CSS framework for styling and responsive layout. |

**Supporting frontend concepts used throughout the app:**
- **Context API** (`context/`) — global state such as the authenticated user, cart contents, and theme.
- **Custom hooks** (`hooks/`) — reusable logic (e.g., `useAuth`, `useCart`, `useFetch`) that wrap Axios calls and context updates.
- **Service layer** (`services/`) — one file per domain (e.g., `productService.ts`, `authService.ts`) that centralizes Axios calls, keeping components free of raw HTTP logic.
- **Protected routes** (`routes/`) — route guards that check JWT validity/role before rendering customer or admin pages.

### Backend

| Technology | Version | Purpose |
|---|---|---|
| **Java** | 23 | Core language runtime. |
| **Spring Boot** | 3.4.2 | Application framework — auto-configuration, embedded Tomcat server, dependency injection. |
| **Maven** | 3.9+ | Build tool and dependency management. |
| **Spring Web (MVC)** | Included with Spring Boot | REST controller layer, request/response handling. |
| **Spring Security** | Included with Spring Boot | Authentication/authorization, JWT filter chain, role-based access control. |
| **Spring Data JPA** | Included with Spring Boot | Repository abstraction over Hibernate for CRUD and query methods. |
| **Hibernate** | Included with Spring Boot | ORM — maps Java entities to MySQL tables. |
| **JWT (jjwt)** | 0.12.6 | Signing, parsing, and validating JSON Web Tokens for stateless auth. |
| **Lombok** | 1.18.40 | Compile-time annotation processor to remove boilerplate getters/setters/constructors. |
| **MapStruct** | 1.6.3 | Compile-time generated mappers between JPA entities and DTOs. |
| **SpringDoc OpenAPI** | 2.8.5 | Auto-generates the OpenAPI 3 spec and Swagger UI from controller annotations. |

**Database:** MySQL 8.x (via `spring-boot-starter-data-jpa` + MySQL JDBC driver)

**Layered backend architecture:**
```
Controller  →  Service  →  Repository  →  Hibernate  →  MySQL
     ↑              ↓
   DTO/Mapper   Entity (JPA)
```

---

## System Architecture

The application follows a classic **three-tier, client-server architecture** with a clean separation of concerns on the backend (Controller → Service → Repository) and a layered service/context structure on the frontend.

```text
┌──────────────────────────────┐
│        React Frontend        │
│  (Components / Pages / UI)   │
│              │                │
│         Service Layer        │
│      (Axios HTTP client)     │
└──────────────┬────────────────┘
               │  HTTPS / JSON (REST)
               │  Authorization: Bearer <JWT>
               ▼
┌──────────────────────────────┐
│      Spring Boot Backend      │
│                                │
│  ┌──────────────────────────┐ │
│  │   Security Filter Chain  │ │  ← validates JWT on every request
│  └────────────┬─────────────┘ │
│               ▼                │
│  ┌──────────────────────────┐ │
│  │       Controller          │ │  ← @RestController, request mapping,
│  │  (REST endpoint handlers) │ │    validation, DTO in/out
│  └────────────┬─────────────┘ │
│               ▼                │
│  ┌──────────────────────────┐ │
│  │         Service            │ │  ← business logic, transactions,
│  │  (business rules, txns)   │ │    orchestration across repositories
│  └────────────┬─────────────┘ │
│               ▼                │
│  ┌──────────────────────────┐ │
│  │       Repository          │ │  ← Spring Data JPA interfaces
│  │   (Spring Data JPA)       │ │
│  └────────────┬─────────────┘ │
│               ▼                │
│  ┌──────────────────────────┐ │
│  │        Hibernate           │ │  ← ORM, entity ↔ table mapping
│  └────────────┬─────────────┘ │
└───────────────┼────────────────┘
                ▼
        ┌───────────────┐
        │     MySQL      │
        │   (Database)   │
        └───────────────┘
```

**Design principles applied:**
- **Statelessness** — the backend does not hold server-side session state; every request is authenticated independently via the JWT in the `Authorization` header, which makes the API horizontally scalable.
- **DTO isolation** — controllers never expose JPA entities directly; **MapStruct**-generated mappers convert entities to DTOs (and vice versa) so the persistence model can evolve without breaking the API contract.
- **Single-responsibility layers** — controllers only handle HTTP concerns (routing, status codes, validation errors); services own business logic and transaction boundaries (`@Transactional`); repositories only handle persistence.
- **Config-driven behavior** — datasource credentials, JWT secret, CORS origins, and file-upload paths are all externalized to `application.properties` / environment variables, never hardcoded.

---

## Project Structure

### Backend (`Backend/`)

```text
Backend/
├── src/main/java/.../
│   ├── controller/        # REST endpoints (AuthController, ProductController, ...)
│   ├── service/            # Business logic, one interface + impl per domain
│   ├── repository/         # Spring Data JPA repositories
│   ├── entity/             # JPA entities (User, Product, Category, Cart, Order, ...)
│   ├── dto/                # Request/response DTOs (ProductDto, OrderRequest, ...)
│   ├── mapper/              # MapStruct interfaces (EntityMapper)
│   ├── security/            # JWT filter, JWT util, SecurityConfig, UserDetailsService
│   ├── config/              # CORS config, OpenAPI config, file-upload config
│   ├── exception/           # Custom exceptions + @ControllerAdvice global handler
│   └── Application.java     # Spring Boot entry point (@SpringBootApplication)
├── src/main/resources/
│   ├── application.properties
│   └── static/uploads/      # Uploaded product images (or external volume in prod)
├── src/test/java/...        # Unit & integration tests
└── pom.xml
```

### Frontend (`Frontend/`)

```text
Frontend/
├── src/
│   ├── components/          # Reusable UI pieces (ProductCard, Navbar, CartItem, ...)
│   ├── pages/                # Route-level views (Home, ProductDetails, Cart, Checkout,
│   │                          #   Login, Register, Orders, AdminDashboard, ...)
│   ├── services/             # Axios API modules (authService, productService, ...)
│   ├── context/              # AuthContext, CartContext (global state via Context API)
│   ├── routes/                # Route definitions + ProtectedRoute / AdminRoute guards
│   ├── hooks/                  # Custom hooks (useAuth, useCart, useDebounce, ...)
│   ├── utils/                  # Formatters, validators, constants
│   ├── App.tsx
│   └── main.tsx
├── index.html
├── vite.config.ts
├── tailwind.config.js
├── tsconfig.json
└── package.json
```

---

## Database Design

The relational schema is generated by Hibernate from the JPA entities and centers on the following core tables. Relationships are inferred from standard e-commerce domain modeling and the feature set described above:

| Table | Purpose | Key Relationships |
|---|---|---|
| `users` | Registered accounts, hashed password, role (`CUSTOMER` / `ADMIN`). | 1—N with `orders`, `addresses`, `reviews`, `wallet_transactions`. |
| `categories` | Product categories, potentially self-referencing for subcategories. | 1—N with `products`. |
| `products` | Name, description, price, stock, image URL(s), category reference. | N—1 with `categories`; 1—N with `reviews`, `cart_items`, `order_items`. |
| `carts` / `cart_items` | One active cart per user, containing product + quantity line items. | 1—1 `users`↔`carts`; 1—N `carts`↔`cart_items`. |
| `wishlists` | Saved products per user. | N—M `users`↔`products`. |
| `orders` / `order_items` | Placed orders with status, totals, and line-item snapshot of product/price. | 1—N `users`↔`orders`; 1—N `orders`↔`order_items`. |
| `addresses` | Shipping/billing addresses per user, with a default flag. | N—1 with `users`. |
| `coupons` | Promo codes, discount type/value, validity window, usage limits. | Referenced by `orders` when applied. |
| `payments` | Payment attempt/result tied to an order (status, method, transaction ref). | 1—1 with `orders`. |
| `reviews` | Star rating + text, tied to a user and a product. | N—1 with `users` and `products`. |
| `wallet_transactions` | Credit/debit ledger entries affecting a user's wallet balance. | N—1 with `users`. |

> **Note:** Exact column names/types live in the `entity/` package of the backend and are the authoritative source of truth. Hibernate's `ddl-auto` setting (in `application.properties`) controls whether the schema is auto-created/updated on startup — check this before running against a production database.

---

## Authentication & Security

- **Password storage:** passwords are hashed using **BCrypt** (`PasswordEncoder` bean) before being persisted — plaintext passwords are never stored.
- **Token issuance:** on successful `/api/auth/login`, the backend issues a **JWT** signed with the secret configured in `jwt.secret`, embedding the user's identity and role as claims, with an expiry.
- **Token validation:** a custom `JwtAuthenticationFilter` runs once per request, extracts the `Authorization: Bearer <token>` header, validates the signature/expiry, and populates the Spring Security context so downstream `@PreAuthorize`/role checks work.
- **Authorization:** endpoints are protected by role (`ROLE_CUSTOMER`, `ROLE_ADMIN`) via `SecurityConfig`, so, for example, product creation (`POST /api/products`) is restricted to admins while product listing (`GET /api/products`) is public.
- **CORS:** the backend explicitly whitelists the frontend origin (configured via `config/`) so the Vite dev server (and the deployed frontend domain) can call the API from the browser.
- **Stateless sessions:** `SessionCreationPolicy.STATELESS` is used — no server-side session is created; the JWT is the sole proof of identity on each request.
- **Logout:** `/api/auth/logout` is primarily a client-side concern (discarding the token); if the backend implements token blacklisting/refresh tokens, that logic lives in `AuthService`.

**Typical request header for a protected call:**
```http
GET /api/orders HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## REST API Documentation

> Base URL (local): `http://localhost:8080`
> Interactive Swagger UI: **`http://localhost:8080/swagger-ui/index.html`**
> Raw OpenAPI spec: `http://localhost:8080/v3/api-docs`

All endpoints below accept/return `application/json` unless noted otherwise. 🔒 = requires a valid JWT. 🛠️ = requires `ADMIN` role.

### 1. Authentication — `/api/auth`

| Method | Endpoint | Description | Request Body | Success Response |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | Register a new customer account. | `{ "name", "email", "password" }` | `201 Created` — created user summary |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT. | `{ "email", "password" }` | `200 OK` — `{ "token", "user": {...} }` |
| `POST` | `/api/auth/logout` | 🔒 Invalidate/discard the current session token. | — | `200 OK` |

**Example — Login request/response:**
```json
// POST /api/auth/login
{
  "email": "jane.doe@example.com",
  "password": "SecurePass123"
}
```
```json
// 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "user": {
    "id": 12,
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "role": "CUSTOMER"
  }
}
```

### 2. Products — `/api/products`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/products` | List products (supports pagination/sorting query params). | Public |
| `GET` | `/api/products/{id}` | Get a single product by ID. | Public |
| `GET` | `/api/products/search?keyword=` | Keyword search across name/description. | Public |
| `GET` | `/api/products/category/{id}` | List products under a given category. | Public |
| `POST` | `/api/products` | Create a new product. | 🔒🛠️ Admin |
| `PUT` | `/api/products/{id}` | Update an existing product. | 🔒🛠️ Admin |
| `DELETE` | `/api/products/{id}` | Delete a product. | 🔒🛠️ Admin |

**Example — Create product (admin):**
```json
// POST /api/products
{
  "name": "Wireless Mouse",
  "description": "Ergonomic 2.4GHz wireless mouse",
  "price": 799.00,
  "stock": 150,
  "categoryId": 3,
  "imageUrl": "/uploads/wireless-mouse.png"
}
```

### 3. Categories — `/api/categories`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/categories` | List all categories. | Public |
| `GET` | `/api/categories/{id}` | Get a single category. | Public |
| `POST` | `/api/categories` | Create a category. | 🔒🛠️ Admin |
| `PUT` | `/api/categories/{id}` | Update a category. | 🔒🛠️ Admin |
| `DELETE` | `/api/categories/{id}` | Delete a category. | 🔒🛠️ Admin |

### 4. Cart — `/api/carts`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/carts` | Get the current user's cart with line items and subtotal. | 🔒 |
| `POST` | `/api/carts` | Add a product to the cart (or increment quantity). | 🔒 |
| `PUT` | `/api/carts/{itemId}` | Update quantity of a cart line item. | 🔒 |
| `DELETE` | `/api/carts/{itemId}` | Remove an item from the cart. | 🔒 |

### 5. Wishlist — `/api/wishlists`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/wishlists` | Get the current user's wishlist. | 🔒 |
| `POST` | `/api/wishlists` | Add a product to the wishlist. | 🔒 |
| `DELETE` | `/api/wishlists/{productId}` | Remove a product from the wishlist. | 🔒 |

### 6. Orders — `/api/orders`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/orders` | List the current user's orders (admin sees all). | 🔒 |
| `GET` | `/api/orders/{id}` | Get a single order with line items and status. | 🔒 |
| `POST` | `/api/orders` | Place a new order from the current cart. | 🔒 |
| `PUT` | `/api/orders/{id}` | Update order status (e.g., shipped, delivered). | 🔒🛠️ Admin |
| `DELETE` | `/api/orders/{id}` | Cancel an order. | 🔒 |

### 7. Payments — `/api/payments`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/api/payments` | Initiate/confirm payment for an order. | 🔒 |

**Example:**
```json
// POST /api/payments
{
  "orderId": 501,
  "amount": 2499.00,
  "method": "CARD"
}
```

### 8. Coupons — `/api/coupons`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/api/coupons/apply` | Validate and apply a coupon code to the cart/order total. | 🔒 |

### 9. Reviews — `/api/reviews`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/reviews/product/{productId}` | List reviews for a product. | Public |
| `POST` | `/api/reviews` | Submit a review/rating. | 🔒 |
| `PUT` | `/api/reviews/{id}` | Edit an existing review. | 🔒 |
| `DELETE` | `/api/reviews/{id}` | Delete a review. | 🔒 |

### 10. Addresses — `/api/addresses`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/addresses` | List saved addresses for the current user. | 🔒 |
| `POST` | `/api/addresses` | Add a new address. | 🔒 |
| `PUT` | `/api/addresses/{id}` | Update an address. | 🔒 |
| `DELETE` | `/api/addresses/{id}` | Delete an address. | 🔒 |

### 11. Wallet — `/api/wallet`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/wallet` | Get wallet balance and transaction history. | 🔒 |
| `POST` | `/api/wallet` | Credit/debit the wallet (e.g., refund, top-up). | 🔒 |

### 12. Upload — `/api/upload`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/api/upload` | Upload an image file (`multipart/form-data`), returns a servable URL. | 🔒🛠️ Admin |

---

## End-to-End Workflows

This section traces exactly how data flows from a UI action through the frontend service layer, across the network, through each backend layer, into MySQL, and back.

### 🔐 Authentication Flow
```
User submits Login form (React)
   → authService.login() [Axios POST /api/auth/login]
      → AuthController.login()
         → AuthService.authenticate()
            → UserRepository.findByEmail()  (MySQL lookup)
            → PasswordEncoder.matches()      (BCrypt verification)
            → JwtUtil.generateToken()        (sign JWT)
      ← 200 OK { token, user }
   → AuthContext stores token (e.g., localStorage) + user info
   → Axios interceptor attaches "Authorization: Bearer <token>" to all future requests
   → ProtectedRoute allows navigation to customer/admin pages based on role
```

### 🛍️ Product Browsing Flow
```
Home/Products page mounts (React)
   → productService.getProducts({ page, category, search })
      → ProductController.getProducts()
         → ProductService.list()
            → ProductRepository.findAll(Pageable)   (MySQL query with paging)
            → ProductMapper (Entity → ProductDto)
      ← 200 OK [ ProductDto... ]
   → Components render ProductCard grid
User clicks a product
   → productService.getProductById(id) → ProductController.getById() → ... → MySQL
   ← Product detail rendered with images, price, stock, and reviews (separate call to /api/reviews/product/{id})
```

### 🛒 Cart Flow
```
User clicks "Add to Cart"
   → cartService.addItem(productId, qty)  [Axios POST /api/carts]
      → CartController.addItem()
         → CartService.addOrUpdateItem()
            → CartRepository / CartItemRepository  (find-or-create cart, upsert item)
            → ProductRepository (stock/price check)
      ← 200 OK { cart with updated items + subtotal }
   → CartContext updates global cart state
   → Cart icon/badge re-renders with new item count across the app
```

### 💳 Checkout & Payment Flow
```
User proceeds to Checkout
   → addressService.getAddresses() → user selects/adds a shipping address
   → couponService.apply(code) [POST /api/coupons/apply]
      → CouponController → CouponService validates code, expiry, min-order value
      ← discount amount applied to order summary (client-side recalculation confirmed by backend)
   → User confirms order
      → orderService.placeOrder({ addressId, couponCode, cartId })
         → OrderController.createOrder()
            → OrderService.createOrder()
               → CartRepository (read current cart)
               → OrderRepository.save()        (persist order header)
               → OrderItemRepository.saveAll()  (snapshot line items: product, price, qty)
               → ProductRepository (decrement stock)
               → CartService.clearCart()
         ← 201 Created { order }
   → paymentService.pay({ orderId, amount, method })
      → PaymentController.processPayment()
         → PaymentService (integration point for a payment gateway)
            → PaymentRepository.save()  (persist payment status)
      ← 200 OK { paymentStatus }
   → UI redirects to Order Confirmation page, showing order number and summary
```

### 📦 Order Tracking Flow
```
User opens "My Orders"
   → orderService.getOrders()  [Axios GET /api/orders]
      → OrderController.getUserOrders()
         → OrderService.findByUser()
            → OrderRepository.findByUserId()  (MySQL)
      ← 200 OK [ OrderSummaryDto... ]
   → User clicks an order → GET /api/orders/{id} → full order detail with items + status timeline
```

### ⭐ Review Flow
```
User submits a review on a Product Details page
   → reviewService.addReview({ productId, rating, comment })
      → ReviewController.create()
         → ReviewService.save()
            → ReviewRepository.save()
            → (optionally) ProductService recalculates average rating
      ← 201 Created
   → Product page refreshes review list + updated average rating
```

### 🛠️ Admin Product Management Flow
```
Admin fills "Add Product" form (with image)
   → uploadService.uploadImage(file)  [POST /api/upload, multipart/form-data]
      → UploadController.upload()
         → stores file (local static/uploads or external storage), returns URL
   → productService.createProduct({ ...fields, imageUrl })
      → ProductController.create()  (requires ROLE_ADMIN — enforced by SecurityConfig)
         → ProductService.create()
            → CategoryRepository (validate category exists)
            → ProductRepository.save()
      ← 201 Created
   → Admin product table re-fetches list and shows the new product
```

---

## Setup & Installation

### Prerequisites
- **Java 23** (JDK)
- **Maven 3.9+**
- **Node.js 18+** and **npm**
- **MySQL 8.x** running locally or accessible remotely

### 1. Clone the repository
```bash
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>
```

### 2. Backend setup
```bash
cd Backend
# Create the database first (see application.properties below)
mvn clean install
mvn spring-boot:run
```
The API starts on **`http://localhost:8080`** by default.

### 3. Frontend setup
```bash
cd Frontend
npm install
npm run dev
```
The app starts on **`http://localhost:5173`** by default (Vite's default port).

### 4. Verify
- Backend health / Swagger: `http://localhost:8080/swagger-ui/index.html`
- Frontend: `http://localhost:5173`

---

## Environment Configuration

### Backend — `src/main/resources/application.properties`
```properties
# --- Server ---
server.port=8080

# --- Datasource ---
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=

# --- JPA / Hibernate ---
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# --- JWT ---
jwt.secret=<a-long-random-base64-secret>
jwt.expiration=86400000

# --- File Upload ---
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
file.upload-dir=./uploads

# --- CORS ---
app.cors.allowed-origins=http://localhost:5173
```
> ⚠️ Never commit real secrets/passwords. Use environment variable placeholders (`${DB_PASSWORD}`, `${JWT_SECRET}`) in the committed file and supply actual values via a local `.env`, IDE run config, or CI/CD secrets store.

### Frontend — `.env`
```env
VITE_API_URL=http://localhost:8080
```
Access it in code via `import.meta.env.VITE_API_URL`, typically wired into a single Axios instance (`services/api.ts`) that every other service module imports.

---

## Deployment Guide

### Backend
```bash
cd Backend
mvn clean package -DskipTests
java -jar target/*.jar
```
Common hosting targets: **Render, Railway, AWS Elastic Beanstalk / EC2, Azure App Service**, or a Docker container behind a reverse proxy (Nginx). Point `spring.datasource.url` at a managed MySQL instance (e.g., AWS RDS, PlanetScale, Railway MySQL) in production.

### Frontend
```bash
cd Frontend
npm run build       # outputs static assets to dist/
```
Deploy the `dist/` folder to a static host: **Vercel, Netlify, AWS S3 + CloudFront, GitHub Pages**, or serve it via Nginx alongside the backend. Set `VITE_API_URL` to the deployed backend's public URL at build time.

### Suggested production checklist
- [ ] Set `spring.jpa.hibernate.ddl-auto` to `validate` (not `update`) once the schema is stable, and manage migrations with Flyway/Liquibase.
- [ ] Move all secrets (DB credentials, JWT secret) to environment variables / a secrets manager.
- [ ] Restrict CORS `allowed-origins` to the real production frontend domain.
- [ ] Serve uploaded images from object storage (e.g., S3) instead of local disk in multi-instance deployments.
- [ ] Enable HTTPS at the load balancer / reverse proxy level.
- [ ] Add rate limiting on `/api/auth/*` endpoints.

---

## Testing

- **Backend:** `mvn test` runs unit tests (service-layer logic, mappers) and any integration tests under `src/test/java`. Consider adding `@SpringBootTest` + `Testcontainers` for repository-level tests against a real MySQL instance.
- **Frontend:** if a test runner is configured (e.g., Vitest/Jest + React Testing Library), run `npm run test`. Otherwise, this is a good next addition — start with the service layer (mocking Axios) and critical components (Cart, Checkout).

---

## Error Handling & Conventions

- **Global exception handling:** the backend uses a `@ControllerAdvice` (`exception/`) to translate exceptions (validation failures, not-found, unauthorized, conflict) into consistent JSON error responses, e.g.:
```json
{
  "timestamp": "2026-07-22T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product with id 99 not found",
  "path": "/api/products/99"
}
```
- **Validation:** request DTOs use `jakarta.validation` annotations (`@NotBlank`, `@Positive`, `@Email`, etc.); failures return `400 Bad Request` with field-level messages.
- **HTTP status conventions:** `200` success, `201` created, `204` no content (deletes), `400` validation error, `401` missing/invalid token, `403` insufficient role, `404` not found, `409` conflict (e.g., duplicate email), `500` unexpected server error.
- **Frontend error handling:** a shared Axios response interceptor catches `401`s (redirects to login, clears stored token) and surfaces other error messages via toast/alert components.

---

## Screenshots

### 🏠 Home Page
Hero banner, trust badges (free shipping, secure payment, 24/7 support), and category browsing.

![Home Page](docs/screenshots/home-page.png)

### 🛠️ Admin Dashboard
Live revenue, catalog, user, order, and coupon stats, plus recent orders and an order-status breakdown.

![Admin Dashboard](docs/screenshots/admin-dashboard.png)

### 📦 Product Listing
All-products grid with sorting and price-range filtering, wallet balance and cart visible in the header.

![All Products](docs/screenshots/all-products.png)

> Additional screenshots to add as the app evolves:
- 🔑 Login / Register
- 🔍 Product Details Page
- 🛒 Cart Page
- 💳 Checkout Page
- 📜 Order History & Order Details

---

## Roadmap

- [ ] Refresh token / token rotation for longer-lived sessions
- [ ] Real payment gateway integration (Razorpay/Stripe)
- [ ] Order status email/SMS notifications
- [ ] Product recommendation engine
- [ ] Multi-image gallery per product
- [ ] Automated CI/CD pipeline (GitHub Actions) for build + test + deploy

---

## Contributing

Contributions are welcome!

1. **Fork** the repository
2. Create a **feature branch**: `git checkout -b feature/your-feature`
3. **Commit** your changes: `git commit -m "Add: your feature"`
4. **Push** to your fork: `git push origin feature/your-feature`
5. Open a **Pull Request** describing the change and its motivation

Please keep PRs focused (one feature/fix per PR) and include relevant tests where applicable.

---

## License

This project is licensed under the **MIT License** — see the `LICENSE` file for details.

---

*README generated and maintained as project documentation — update the endpoint tables and schema section whenever controllers or entities change, so this file stays the single source of truth for new contributors.*
