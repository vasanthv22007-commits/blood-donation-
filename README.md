# LifeLink – Blood Donation Management System (Java Full Stack)
Java 17 · Spring Boot 3 · Spring Security + JWT (BCrypt) · Spring Data JPA · MySQL · HTML/CSS/JS · Docker

## Run (local)
    mvn spring-boot:run        # edit DB user/password in src/main/resources/application.properties first
## Run (Docker)
    docker compose up --build
## Test
    mvn test                   # H2 in-memory, MockMvc

App http://localhost:8080 · Admin http://localhost:8080/admin.html (admin / admin123) · Swagger http://localhost:8080/swagger-ui.html

## Features
Donor registration · search (masked phone, 90-day eligibility rule) · emergency requests with auto-matching · availability toggle ·
JWT admin login · dashboard (stats, chart, filters) · donation records · auto-fulfil requests · Swagger docs · tests · Docker

## Tables
donor, blood_request, donation, admin
