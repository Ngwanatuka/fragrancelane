# Fragrance Lane Platform

Fragrance Lane is a modern, full-stack e-commerce application specializing in perfumes. It provides a seamless shopping experience with features like user accounts, product browsing, cart management, secure checkout, and admin controls.

## 🛠 Technology Stack

### Backend

- **Java 17**: Core language.
- **Spring Boot 3.2.0**: Framework for building the REST API and managing application logic.
  - **Spring Data JPA**: For database interactions.
  - **Spring Security**: For authentication and authorization (JWT + OAuth2 resource server).
  - **Spring Web**: For building RESTful endpoints.
- **MySQL 8.0**: Relational database for storing users, products, orders, and reviews.
- **Lombok**: Reduces boilerplate code.

### Frontend

- **HTML5 / CSS3**: Structure and styling.
  - **Bootstrap 5.3**: Responsive design framework.
  - **Bootstrap Icons**: Iconography.
- **JavaScript (ES6+)**: Dynamic client-side logic.
  - **Fetch API**: For communicating with the backend APIs.

### Infrastructure & Deployment

- **Docker**: Containerization of the application and database.
- **Docker Compose**: Orchestration of multi-container environments (App + DB + Nginx).
- **Nginx**: Reverse proxy and web server for serving static files and routing API requests.
- **AWS EC2**: Hosting server.
- **Certbot (Let's Encrypt)**: Managing SSL/TLS certificates for HTTPS.

### External Services

- **Yoco**: Payment gateway integration for secure checkout.
- **AWS Cognito / Custom Auth**: User identity management (currently using custom JWT implementation).
- **SMTP (Gmail)**: Email notifications for order confirmations.

## 🏗 Architecture

The application follows a standard **Client-Server** architecture containing:

1. **Frontend (Client)**:
    - Static files (`.html`, `.css`, `.js`) are served by Nginx.
    - The browser executes JavaScript to fetch dynamic data from the Backend API.
    - Handles user interactions (add to cart, login, checkout).

2. **Backend (API Server)**:
    - Exposes REST endpoints (e.g., `/api/products`, `/api/orders`).
    - Processes business logic (calculating totals, validating stock).
    - Authenticates users ensuring secure access.

3. **Database (Data Layer)**:
    - Persistent storage for all application data.
    - Running in a dedicated Docker container with persistent volumes.

## 🚀 Key Features & Workflows

### 1. User Journey

- **Registration/Login**: Users create accounts to track orders and save details.
- **Browsing**: Filter products by category, season, or price.
- **Cart**: Persistent shopping cart (stored in database for logged-in users).
- **Checkout**:
    1. User initiates checkout.
    2. System creates a `PENDING` order.
    3. User is redirected to Yoco payment page.
    4. Upon success, Yoco redirects back, and order status updates to `PAID`.
- **Profile**: Users can view order history and retry payment for pending orders.

### 2. Admin Capabilities

- **Product Management**: Add, edit, delete products. marking as seasonal or active/inactive.
- **Order Management**: View all orders, update shipping status (Shipped, Delivered), and cancel orders.
- **Dashboard**: Overview of store performance (mocked/implied).

## 📂 Project Structure

```
perfume-ecommerce/
├── src/main/java/com/perfume/ecom  # Backend Source Code
│   ├── controller/                 # API Endpoints
│   ├── service/                    # Business Logic
│   ├── repository/                 # Database Access
│   ├── entity/                     # Data Models
│   └── config/                     # Security & App Config
├── src/main/resources/
│   ├── static/                     # Frontend Assets (HTML, CSS, JS)
│   └── application.properties      # App Configuration
├── nginx/                          # Nginx Configuration
├── docker-compose.yml              # Container Definition
└── deploy.sh                       # Deployment Script
```

## 🔄 Deployment Process

The project uses a custom shell script (`deploy.sh`) for automated deployment:

1. **Package**: Compresses source code into a tarball.
2. **Upload**: Transfers code to the AWS EC2 instance via SCP.
3. **Deploy**:
    - Backs up the existing database.
    - Stops running containers.
    - Builds new Docker images.
    - Starts the application stack using `docker compose up`.

## 🔒 Security

- **HTTPS**: All traffic is encrypted via SSL (Let's Encrypt).
- **Environment Variables**: Sensitive keys (DB passwords, API keys) are stored in `.env` files, not in code.
- **JWT Auth**: Stateless authentication for API security.

## 🛠 Setup & Run (Local)

### Prerequisites

- Java 17+
- Maven 3.9+
- Docker (for MySQL)

### Steps

1. **Start Database**:

   ```bash
   docker-compose up -d
   ```

   This starts a MySQL container on port 3306.

2. **Build Project**:

   ```bash
   mvn clean install
   ```

3. **Run Application**:

   ```bash
   mvn spring-boot:run
   ```

   The app will start at [http://localhost:8080](http://localhost:8080).

4. **Access Frontend**:
   Open browser to `http://localhost:8080/index.html`.
