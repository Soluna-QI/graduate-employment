# Graduate Employment Management System

A full-stack campus recruitment and graduate employment management platform built with **Spring Boot 3.3.0** and **Vue 3**, supporting four roles: **Students**, **Companies**, **Teachers**, and **Administrators**.

## Tech Stack

| Layer | Technology | Notes |
| --- | --- | --- |
| Backend | Spring Boot 3.3.0 (Java 21) | REST APIs, Spring Security (BCrypt), Spring Data JPA |
| Database | MySQL 8 / H2 / PostgreSQL | Automatic demo data seeding via `DataInitializer` |
| Frontend | Vue 3.5 + Vue Router 4 + Vite 7 | Multi-role dashboards + ECharts 6 analytics center |
| API Layer | Axios HTTP + Persistent Mock Store | Falls back cleanly to `localStorage` demo store when offline or `VITE_USE_MOCK=true` |

## Key Features

- **Public Portal**: Job search (type, city, keyword), position details & resume submission, career guidance articles, employment news categories, policy announcements (pinned posts & detail modals), interactive campus job fair listings & registration, and Q&A message board.
- **Student Dashboard (`/student/dashboard`)**: Profile & resume management, job browsing/filtering, one-click application, application lifecycle tracking, and interview invitation accept/decline actions.
- **Company Dashboard (`/company/dashboard`)**: Company profile editing, job posting CRUD, application workflow management (`Pending` → `Viewed` → `Interview` → `Hired`/`Rejected`), and candidate resume search.
- **Teacher Dashboard (`/teacher/dashboard`)**: Student employment status tracking, 1-on-1 and batch guidance notes, guidance article publishing, student message replies, employment placement recording, and cohort reports.
- **Admin Dashboard (`/admin/dashboard`)**: Overview statistics & recent activity feed, company qualification review (approve/reject with remarks), multi-role account status/deletion controls, and college/major/class dictionary management.
- **Statistics Center (`/statistics`)**: Interactive ECharts dashboards for employment rate, college comparison, major comparison, job type distribution, salary range distribution, and monthly hiring trends.

## Project Structure

```text
graduate-employment-system-source/
├── backend/                     # Spring Boot 3 backend (default port: 8080)
│   ├── src/main/java/com/employment/
│   │   ├── config/              # SecurityConfig, DataInitializer, SpaWebMvcConfig
│   │   ├── controller/          # REST controllers
│   │   ├── entity/              # JPA entities (passwords marked WRITE_ONLY)
│   │   ├── service/             # Business services & BCrypt authentication
│   │   └── util/                # PasswordUtil, TokenUtil, XssUtils, DatabaseCheck
│   ├── src/main/resources/
│   │   ├── application.yml      # MySQL configuration (with env-var overrides)
│   │   └── application-h2.yml   # Zero-config embedded H2 quickstart profile
│   └── application-prod.yml     # Production template (uses env vars; no secrets)
├── frontend/                    # Vue 3 + Vite 7 frontend (dev server port: 5173)
│   ├── src/api/                 # API client + localStorage-backed mock store
│   ├── src/views/               # 15 route views
│   └── vite.config.js           # Proxies /api to http://localhost:8080
├── init_database_complete.sql   # Optional manual MySQL schema & seed script
└── .github/workflows/ci.yml     # GitHub Actions build workflow (Maven + pnpm)
```

## Quick Start

### Option 1: Full-Stack Quickstart with Embedded H2 (Recommended)

Start the backend (`DataInitializer` automatically creates tables and seeds sample records on first run):

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
# Backend API runs at http://localhost:8080
# H2 Console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:file:./data/employment_db)
```

Start the frontend development server:

```bash
cd frontend
pnpm install
pnpm dev
# Open http://localhost:5173 (/api requests proxy to http://localhost:8080)
```

### Option 2: Frontend-Only Demo Mode (No JDK or Database Required)

```bash
cd frontend
pnpm install
VITE_USE_MOCK=true pnpm dev
```

*(When `VITE_USE_MOCK` is unset and the backend is unreachable, the frontend also automatically falls back to the persistent `localStorage` demo database.)*

### Option 3: MySQL 8 with Environment Variables

```bash
export DB_URL="jdbc:mysql://localhost:3306/employment_system?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"

cd backend
mvn spring-boot:run
```

### Rebuilding Embedded Frontend Static Assets

After modifying files under `frontend/`, rebuild the static bundle served by Spring Boot:

```bash
cd frontend
pnpm install && pnpm build
rm -rf ../backend/src/main/resources/static/*
cp -R dist/* ../backend/src/main/resources/static/
```

## Demo Credentials

| Role | Identifier | Password | Dashboard Route |
| --- | --- | --- | --- |
| Student | Student ID `2024001` | `123456` | `/student/dashboard` |
| Teacher | Username `teacher1` | `teacher123` | `/teacher/dashboard` |
| Company | Username `alibaba` | `123456` | `/company/dashboard` |
| Admin | Username `admin` | `admin123` | `/admin/dashboard` |

## Environment Variables

- `SERVER_PORT`: Backend HTTP port (default: `8080`).
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`: Database connection URL and credentials. Never commit real credentials into the repository.
- `APP_AUTH_SECRET`: HMAC-SHA256 signing secret for login tokens (set a strong random string in production).
- `VITE_API_BASE_URL`, `VITE_API_PROXY_TARGET`, `VITE_USE_MOCK`: Frontend API base URL, Vite `/api` proxy target, and forced mock-mode flag.
