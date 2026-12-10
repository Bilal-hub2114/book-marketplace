# Parlos. — Verified Condition C2C Second-Hand Book Marketplace

**Parlos.** is a full-stack consumer-to-consumer (C2C) second-hand book marketplace web application built with **Java 17, Spring Boot, MySQL**, and a **Vanilla HTML/CSS/JavaScript Single Page Application (SPA)** frontend.

Unlike standard listing platforms, Parlos enforces **verified condition grading (A / B / C)**, **mandatory condition photo uploads**, and **explicit damage reporting** to ensure transparency between independent sellers and buyers.

---

## Key Features

- **Verified Condition Grading & Damage Transparency:** Every listing requires a condition grade (`A — Mükemmel`, `B — İyi / Hafif İzli`, `C — Yıpranmış`), a detailed damage note, and a physical condition image.
- **Mandatory Image Upload & Static Resource Serving:** Real multipart file uploads (`MultipartFile`) validated at both frontend and DTO (`@NotBlank`) levels, stored locally and served seamlessly via Spring `WebConfig`.
- **Multi-Criteria Search & Real-Time Client Sorting:** Filter books simultaneously by title, author, condition grade, price range, and maximum page count (`AbortController`-protected against request race conditions), plus instant client-side sorting by price, page count, and recency.
- **End-to-End Order Lifecycle:** Authenticated buyers can inspect listings, submit delivery addresses, and place orders that atomically update book availability (`sold` status).
- **Interactive API Documentation:** Full Swagger UI / OpenAPI 3 specification available out of the box.

---

## Tech Stack

- **Backend:** Java 17, Spring Boot (Web, Data JPA, Validation), Spring Security Crypto (BCrypt password hashing), Springdoc OpenAPI 3
- **Database:** MySQL 8
- **Frontend:** Vanilla JavaScript (ES6+, Fetch API, `AbortController`), Semantic HTML5, Responsive CSS3

---

## Quick Start

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/Bilal-hub2114/book-marketplace.git](https://github.com/Bilal-hub2114/book-marketplace.git)
   cd book-marketplace
   ```

2. **Configure MySQL in `src/main/resources/application.properties`:**
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/book_marketplace?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the app & API docs:**
    - **Web App:** `http://localhost:8080`
    - **Swagger UI:** `http://localhost:8080/swagger-ui.html`