# Netflix Clone — Project Status & Roadmap

**Last Updated:** 2026-12-01
**Stack:** Java 21 + Spring Boot 3.5.3 | React 18 + TypeScript + Vite | MySQL 8.0 | HLS.js

---

## 1. Where We Are Right Now

The **core MVP (end-to-end working application)** is built, wired to MySQL, and verified.

### ✅ Completed

| Area | What Is Done | Key Files |
| :--- | :--- | :--- |
| **Dev Environment** | JDK 21, Maven 3.9.9, Node v26, npm 11, MySQL 8.0.46 (`MySQL80` running), FFmpeg 9.1, Redis 3.0.504, Git | — |
| **Database (MySQL + Flyway)** | `netflix_clone` DB & `netflix_app` user created; `V1` schema (11 tables) & `V2` seed data (3 plans, 6 genres, 6 titles, HLS streams) applied | `backend/src/main/resources/db/migration/V1__create_application_schema.sql`, `V2__seed_catalog_data.sql` |
| **Backend Auth & Profiles** | BCrypt registration/login, stateless JWT (`JwtService`, `JwtAuthFilter`), Spring Security + CORS, auto-created default profile & `Standard` subscription, up to 5 profiles per user | `backend/src/main/java/com/netflixclone/auth/` |
| **Backend Billing** | Plans listing (`/api/plans`), current subscription (`/api/subscriptions/me`), plan switching (`/api/subscriptions`) | `backend/src/main/java/com/netflixclone/billing/` |
| **Backend Catalog** | Home feed (`/api/catalog/home`), title details + episodes (`/api/catalog/titles/{id}`), search (`/api/catalog/search`), genres (`/api/catalog/genres`) | `backend/src/main/java/com/netflixclone/catalog/` |
| **Backend Playback & Watchlist** | Subscription entitlement check, playback manifest + resume timestamp, progress heartbeats (`/api/playback/progress`), Continue Watching, My List (`/api/watchlist`) | `backend/src/main/java/com/netflixclone/playback/` |
| **Frontend (React + Vite)** | Auth screen (Sign In / Sign Up), Profile selector & creator, Browse home (Hero banner, Continue Watching with progress bars, Genre rows), Search, My List, Title Detail modal, Fullscreen **HLS.js** adaptive bitrate player with quality selector & 10s heartbeats | `frontend/src/` |
| **Tests & Packaging** | `JwtServiceTest` unit test, executable JAR (`backend/target/backend-0.1.0-SNAPSHOT.jar`), Vite production bundle (`frontend/dist/`) | `backend/src/test/java/com/netflixclone/auth/JwtServiceTest.java` |

---

## 2. Still What To Do (Remaining Backlog)

### High Priority (Next Features)
1. **Profile PIN Lock (`AUTH-04`)** — Add `pin_hash` verification endpoint and PIN prompt in React `ProfilesPage`.
2. **Redis Caching & Heartbeat Buffering (`CAT-04`)** — Add `spring-boot-starter-data-redis` to cache `/api/catalog/home` rows and buffer playback progress heartbeats before flushing to MySQL.
3. **Billing & Account UI** — Add a React Account/Plan page to view and switch between `Basic`, `Standard`, and `Premium` plans and enforce `max_concurrent_streams`.

### Media Pipeline (Phase 4)
4. **Admin Upload & Presigned URLs (`ING-01`)** — Add MinIO/S3 integration for raw video uploads.
5. **Async Transcoding Queue (`ING-02`)** — Add RabbitMQ/Kafka job publishing on upload completion.
6. **FFmpeg HLS Worker (`ING-03`)** — Transcode uploaded MP4s into `480p`/`720p`/`1080p` `.m3u8` + `.ts` segments.

### Infrastructure & Quality (Phase 7)
7. **Docker Compose (`INFRA-01`)** — Local stack file for MySQL + Redis + MinIO + RabbitMQ.
8. **Expanded Test Suite** — Integration tests (`@SpringBootTest` / MockMvc) for Auth, Catalog, and Playback controllers, plus frontend Vitest/Playwright tests.
9. **CI/CD Pipeline (`INFRA-03`)** — GitHub Actions workflow running `mvn test` and `npm run build` on PRs.
10. **Resilience & Rate Limiting** — Spring Cloud Gateway / Bucket4j rate limiting and Resilience4j circuit breakers.

---

## 3. How to Run Locally Right Now

**Terminal 1 — Backend (`http://localhost:8080`)**
```powershell
cd d:\netflix_clone\backend
java -jar target\backend-0.1.0-SNAPSHOT.jar
```

**Terminal 2 — Frontend (`http://localhost:5173`)**
```powershell
cd d:\netflix_clone\frontend
npm run dev
```

Open **`http://localhost:5173`** in your browser, create an account, pick your profile, and stream any title.
