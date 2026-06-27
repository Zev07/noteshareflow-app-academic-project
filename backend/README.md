# NoteShare — Backend API

REST API for the NoteShare mobile application, a collaborative note-taking platform with offline-first sync, JWT authentication, and a public community feed.

Built with **Spring Boot 3.2** and **Java 17**, deployed on **Railway** with **PostgreSQL 15**.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Database Schema](#database-schema)
- [Security](#security)
- [Deployment](#deployment)
- [Project Structure](#project-structure)
- [Mobile App](#mobile-app)
- [Team](#team)
- [License](#license)

---

## Features

- **JWT Authentication** — stateless auth with token revocation on logout
- **Full CRUD** — create, read, update, and soft-delete notes with ownership enforcement
- **Categories** — user-scoped categories with color coding and many-to-many note association
- **Community Feed** — public notes shared across all users
- **Trash & Restore** — soft-delete with 30-day auto-purge via scheduled job
- **Search** — keyword search across note titles and content
- **Rate Limiting** — brute-force protection on login (5 req/min/IP via Bucket4j)
- **Profile Management** — update name, avatar, course, and password
- **Error Handling** — RFC 7807 Problem Details for consistent error responses
- **Database Migrations** — versioned schema with Flyway (V1–V10)
- **Swagger/OpenAPI** — interactive API documentation

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                    Spring Boot                       │
│                                                      │
│  ┌──────────┐   ┌──────────┐   ┌──────────────────┐ │
│  │Controller │──▸│ Service  │──▸│   Repository     │ │
│  │  (REST)   │   │ (Logic)  │   │  (Spring Data)   │ │
│  └──────────┘   └──────────┘   └────────┬─────────┘ │
│       ▲                                  │           │
│  ┌────┴─────┐                  ┌────────▼─────────┐ │
│  │   DTO    │                  │   Entity (JPA)   │ │
│  │ Request/ │                  │  ┌─────────────┐ │ │
│  │ Response │                  │  │ PostgreSQL  │ │ │
│  └──────────┘                  │  │   + Flyway  │ │ │
│                                │  └─────────────┘ │ │
│  ┌──────────────────────────┐  └──────────────────┘ │
│  │      Security Layer      │                        │
│  │ JwtAuthFilter │ RateLimit│                        │
│  └──────────────────────────┘                        │
└─────────────────────────────────────────────────────┘
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2.3 |
| Language | Java 17 |
| Database | PostgreSQL 15 |
| ORM | Hibernate / Spring Data JPA |
| Migrations | Flyway |
| Auth | JWT (jjwt 0.12.5) |
| Rate Limiting | Bucket4j |
| API Docs | Springdoc OpenAPI (Swagger) |
| Build | Maven |
| Deploy | Docker + Railway |
| Monitoring | Spring Actuator |

---

## Getting Started

### Prerequisites

- **JDK 17** (Eclipse Temurin recommended)
- **Docker & Docker Compose** (recommended) or **PostgreSQL 15** installed locally

### Option 1 — Docker (recommended)

```bash
git clone https://github.com/<your-username>/noteshare-backend.git
cd noteshare-backend
docker compose up -d --build
```

The API will be available at `http://localhost:8080` and Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

### Option 2 — Local

1. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE noteshare;
   ```

2. Update `src/main/resources/application.properties` if your credentials differ from `postgres/admin`.

3. Run:
   ```bash
   ./mvnw spring-boot:run
   ```

> **Note for Android Emulator:** use `10.0.2.2:8080` instead of `localhost`.

---

## API Endpoints

Base URL: `http://localhost:8080/api`

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/auth/register` | Create account (name, email, password, course) |
| `POST` | `/auth/login` | Login — returns JWT token |
| `POST` | `/auth/logout` | Revoke current token |

### Notes

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/notes` | List user's notes (paginated) |
| `POST` | `/notes` | Create note |
| `GET` | `/notes/{id}` | Get note by ID |
| `PUT` | `/notes/{id}` | Update note |
| `DELETE` | `/notes/{id}` | Soft-delete (move to trash) |
| `GET` | `/notes/search?q=` | Search notes by keyword |
| `GET` | `/notes/public` | Community feed (public notes) |
| `GET` | `/notes/trash` | List trashed notes |
| `POST` | `/notes/{id}/restore` | Restore from trash |
| `DELETE` | `/notes/{id}/permanent` | Permanently delete |
| `POST` | `/notes/{id}/categories/{catId}` | Assign category |
| `DELETE` | `/notes/{id}/categories/{catId}` | Remove category |

### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/categories` | List user's categories |
| `POST` | `/categories` | Create category (name, color) |
| `PUT` | `/categories/{id}` | Update category |
| `DELETE` | `/categories/{id}` | Delete category |

### User Profile

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/user/me` | Get current user profile |
| `PUT` | `/user/me` | Update profile |
| `PUT` | `/user/me/password` | Change password |

> All endpoints except `/auth/*` and `/notes/public` require `Authorization: Bearer <token>` header.

Full interactive documentation at **`/swagger-ui/index.html`**.

---

## Database Schema

10 versioned Flyway migrations (V1–V10):

| Table | Description |
|-------|-------------|
| `users` | id, name, email, password_hash, avatar_url, course, created_at |
| `notes` | id, title, content, user_id (FK), is_public, deleted_at, created/updated_at |
| `categories` | id, name, color, user_id (FK) |
| `note_categories` | Many-to-many junction (note_id, category_id) |
| `revoked_tokens` | Blacklisted JWTs for secure logout |
| `password_reset_tokens` | Time-limited password recovery tokens |
| `comments` | Comments on notes |
| `saved_notes` | Bookmarked/favorited notes |
| `tags` | Note tags |

---

## Security

- **JWT (HMAC-SHA256)** — stateless authentication with token validation on every request via `JwtAuthFilter`
- **Token Revocation** — logout invalidates the token server-side (`revoked_tokens` table)
- **Rate Limiting** — login endpoint limited to 5 requests/minute per IP using Bucket4j
- **Ownership Enforcement** — every note/category operation verifies resource belongs to the authenticated user (403 otherwise)
- **Soft Delete** — notes are never immediately destroyed; `@SQLDelete` sets `deleted_at`, auto-purge after 30 days
- **Input Validation** — Bean Validation (`@NotBlank`, `@Size`, `@Email`) on all request DTOs
- **Error Handling** — `GlobalExceptionHandler` returns RFC 7807 Problem Details
- **CORS** — configured for cross-origin requests from the mobile app

---

## Deployment

### Railway (Production)

The app is deployed on [Railway](https://railway.app) using a multi-stage Dockerfile.

**Environment variables required:**

| Variable | Value |
|----------|-------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `SPRING_DATASOURCE_USERNAME` | `${{Postgres.PGUSER}}` |
| `SPRING_DATASOURCE_PASSWORD` | `${{Postgres.PGPASSWORD}}` |
| `JWT_SECRET` | (your secret key) |

**Health check:** `GET /actuator/health` returns `{"status": "UP"}`.

---

## Project Structure

```
backend/
├── src/main/java/NoteShare/backend/
│   ├── controller/        # REST controllers (Auth, Note, Category, User)
│   ├── dto/               # Request/Response DTOs with Bean Validation
│   ├── entity/            # JPA entities (User, Note, Category, etc.)
│   ├── exception/         # Custom exceptions + GlobalExceptionHandler
│   ├── repository/        # Spring Data JPA repositories
│   ├── security/          # JWT filter, rate limiter, SecurityConfig, Swagger
│   └── service/           # Business logic + scheduled jobs
├── src/main/resources/
│   ├── db/migration/      # Flyway migrations (V1–V10)
│   ├── application.properties
│   └── application-prod.properties
├── Dockerfile             # Multi-stage build
├── docker-compose.yml     # Local dev (PostgreSQL + backend)
├── railway.toml           # Railway deployment config
└── pom.xml
```

---

## Mobile App

The Android companion app is built with **Kotlin + Jetpack Compose** and features:

- Offline-first architecture with Room (SQLite) for local persistence
- Automatic background sync via WorkManager when connectivity returns
- Hilt dependency injection
- Retrofit + OkHttp + Moshi for API communication
- Dark theme UI

Repository: [`noteshare-android`](https://github.com/<your-username>/noteshare-android)

---

## Team

| Name | Contribution |
|------|-------------|
| José Silva (Zëv) | Backend, mobile app, architecture, deployment, API design |
| Jhonatan Brum | UI/UX screens |

Academic project — Systems Engineering course, A4 assignment (Mobile Development).

---

## License

This project was developed for academic purposes. All rights reserved by the authors.
