# NoteShare

A full-stack collaborative note-taking platform with offline-first sync, JWT authentication, and a public community feed.

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-15-4169E1?logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Deploy-Railway-0B0D0E?logo=railway&logoColor=white" />
</p>

---

## Overview

NoteShare is a mobile-first note-taking app where users can create, organize, and share notes. It features **offline-first architecture** — notes created without internet are stored locally and synced automatically when connectivity returns.

### Key Features

- **JWT Authentication** — secure login/register with token revocation
- **Full CRUD** — create, edit, soft-delete, and restore notes
- **Categories** — color-coded, user-scoped categories with many-to-many associations
- **Community Feed** — share notes publicly for all users to browse
- **Offline Sync** — Room (SQLite) local storage + WorkManager background sync
- **Trash & Restore** — soft-delete with 30-day auto-purge
- **Search** — keyword search across titles and content
- **Rate Limiting** — brute-force protection (5 req/min/IP on login)
- **Swagger UI** — interactive API documentation

---

## Architecture

```
┌────────────────────┐         HTTPS/JSON          ┌─────────────────────┐
│   Android App      │ ◄──────────────────────────► │   Spring Boot API   │
│                    │    Authorization: Bearer     │                     │
│  Kotlin + Compose  │                              │  Java 17 + JPA      │
│  MVVM + Clean Arch │                              │  MVC + Flyway       │
│  Room + WorkManager│                              │  JWT + Bucket4j     │
│  Hilt + Retrofit   │                              │  PostgreSQL 15      │
└────────────────────┘                              └─────────────────────┘
        │                                                     │
        │ offline?                                            │
        ▼                                                     ▼
  ┌───────────┐                                      ┌──────────────┐
  │   Room    │  ──── sync on reconnect ────────►    │  PostgreSQL  │
  │  (SQLite) │                                      │   (Railway)  │
  └───────────┘                                      └──────────────┘
```

---

## Project Structure

```
NoteShare/
├── backend/              # Spring Boot REST API
│   ├── src/main/java/    # Controllers, Services, Repositories, Security
│   ├── src/main/resources/db/migration/  # Flyway V1–V10
│   ├── Dockerfile        # Multi-stage build
│   ├── docker-compose.yml
│   ├── railway.toml
│   └── README.md         # Backend-specific documentation
│
└── mobile/android/       # Android app (Kotlin + Jetpack Compose)
    ├── app/src/main/java/com/example/noteshare/
    │   ├── core/          # DI, network, storage
    │   ├── data/          # Remote API + Local DB + Repositories
    │   ├── domain/        # Models, interfaces, use cases
    │   ├── ui/            # Screens + ViewModels (MVVM)
    │   └── presentation/  # Navigation graphs
    └── build.gradle.kts
```

---

## Getting Started

### Backend

```bash
# With Docker (recommended)
cd backend
docker compose up -d --build

# API available at http://localhost:8080
# Swagger UI at http://localhost:8080/swagger-ui/index.html
```

See [`backend/README.md`](backend/README.md) for detailed setup, endpoints, and deployment.

### Mobile

1. Open `mobile/android/` in Android Studio
2. Sync Gradle
3. Run on emulator or physical device

> The debug build connects to `localhost:8080` (emulator uses `10.0.2.2`). The release APK connects to the Railway production server.

---

## API Highlights

| Area | Endpoints | Auth |
|------|-----------|------|
| Authentication | `POST /auth/register`, `/login`, `/logout` | Public |
| Notes CRUD | `GET/POST/PUT/DELETE /notes` | JWT |
| Community | `GET /notes/public` | Public |
| Trash | `GET /notes/trash`, `POST /restore`, `DELETE /permanent` | JWT |
| Categories | `GET/POST/PUT/DELETE /categories` | JWT |
| Profile | `GET/PUT /user/me`, `PUT /user/me/password` | JWT |

Full documentation at **`/swagger-ui/index.html`** when the server is running.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Spring Boot 3.2, Java 17, PostgreSQL 15, Flyway, JWT (jjwt), Bucket4j, Swagger |
| **Mobile** | Kotlin, Jetpack Compose, Material3, Hilt, Retrofit, Room, WorkManager, DataStore |
| **Infrastructure** | Docker, Railway, Spring Actuator |

---

## Security

- JWT (HMAC-SHA256) with server-side token revocation
- Rate limiting on authentication endpoints
- Resource ownership enforcement on all operations
- Input validation (Bean Validation) on all DTOs
- RFC 7807 Problem Details error responses
- Soft-delete with scheduled auto-purge

---

## Team

| Name | Contribution |
|------|-------------|
| José Silva (Zëv) | Backend, mobile app, architecture, deployment, API design |
| Jhonatan Brum | UI/UX screens |

---

## License

This project was developed for academic purposes. All rights reserved by the authors.
