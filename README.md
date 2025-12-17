# Perfume E-commerce Platform

A full-stack e-commerce application for selling perfumes, built with Spring Boot 3 (Java 17) and Vanilla JavaScript.

## Features

- **User Authentication**: Register and Login with JWT security.
- **Product Catalog**: Browse perfumes with pagination and search.
- **Scent Filtering**: Filter perfumes by scent notes (e.g., Floral, Woody).
- **Product Details**: View scent pyramid (Top, Heart, Base notes) and reviews.
- **Shopping Cart**: Add/Remove items, view total.
- **Checkout**: Place dummy orders.
- **Admin**: (Backend ready) Manage products.

## Tech Stack

- **Backend**: Spring Boot 3, Spring Data JPA, Spring Security (JWT), MySQL 8, Flyway.
- **Frontend**: HTML5, Bootstrap 5, Vanilla JS.
- **Build**: Maven.

## Setup & Run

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

### Default Data

The application seeds 20+ perfumes on startup if the database is empty.
Register a new user to start shopping.
