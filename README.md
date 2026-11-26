# Graduate Employment Management System

A full-stack **University Graduate Employment Management Platform** built with **Spring Boot 3.3 (Java 21)** and **Vue 3 (Vite)**. The system streamlines campus recruitment, internship/job applications, interview scheduling, career guidance, employment record tracking, and multi-dimensional employment analytics across four distinct user roles.

---

## Overview & Key Features

The platform serves **Students**, **Companies**, **Teachers/Advisors**, and **Administrators** through role-dedicated dashboards and workflows:

### Role-Based Capabilities
- **Student Portal (`/student/dashboard`)**: Browse active job postings and job fairs, submit applications with end-to-end status tracking (`ApplicationStatus`), attend scheduled interviews, review interview feedback, log employment outcomes, and request academic/career guidance.
- **Company Portal (`/company/dashboard`)**: Publish and manage open positions, screen student applications, schedule interviews, submit interview evaluations, and publish corporate recruitment announcements.
- **Teacher / Advisor Portal (`/teacher/dashboard`)**: Monitor class and major-level graduate employment rates, assign and track personalized career guidance (`StudentGuidance`), publish official employment notices, and support students throughout the job search cycle.
- **Admin Dashboard (`/admin/dashboard`)**: Manage organizational hierarchy (Colleges, Majors, Classes), oversee user accounts (Students, Teachers, Companies, Admins), coordinate Job Fairs, moderate community posts/messages, and audit system activity logs (`SystemLog`).

### Interactive Analytics & Core Modules
- **Data Visualization (`/statistics`)**: Interactive employment rate, industry distribution, and recruitment trend charts powered by **Apache ECharts**.
- **Campus Community & Communication**: Built-in `Announcements`, `EmploymentInfo`, `Guidance`, `Messages`, and forum `Posts`.
- **Single-Package Deployment**: Supports standalone frontend development or serving the compiled Vue SPA directly from Spring Boot static resources (`SpaWebMvcConfig`).

---

## Tech Stack

### Backend (`backend/`)
- **Language & Runtime**: Java 21
- **Framework**: Spring Boot `3.3.0` (Spring Web, Spring Data JPA / Hibernate, Spring Security, Bean Validation)
- **Databases**:
  - **MySQL 8.0+** (full production/local schema + sample dataset)
  - **H2 Database** (embedded MySQL-compatibility mode for zero-setup local evaluation)
- **Security & Engineering Practices**:
  - BCrypt password hashing (`BCryptPasswordEncoder`)
  - Custom security filtering (`SecurityFilter`), CORS (`CorsConfig`), and CSP security headers
  - Custom regex-based XSS input sanitization (`XssUtils`) and server-side validation (`ValidationUtils`)
  - Centralized REST error handling (`GlobalExceptionHandler`)

### Frontend (`frontend/`)
- **Core**: Vue `3.5`, Vue Router `4`, Vite `7`
- **HTTP & Visualization**: Axios, Apache ECharts `6`
- **Styling**: Custom modular CSS (`src/assets/modern.css`, `src/style.css`)

---

## Repository Structure

```text
graduate-employment/
├── backend/
│   ├── pom.xml                          # Maven dependencies (Spring Boot 3.3, Java 21)
│   ├── README-DEPLOY.md                 # Deployment notes (Chinese)
│   ├── application-prod.yml             # Production configuration template
│   └── src/main/
│       ├── java/com/employment/
│       │   ├── config/                  # SecurityConfig, CorsConfig, SpaWebMvcConfig, GlobalExceptionHandler
│       │   ├── constants/               # ApplicationStatus workflow states
│       │   ├── controller/              # 20+ REST controllers (Student, Company, Teacher, Admin, Statistics, etc.)
│       │   ├── dto/                     # Request/response DTOs
│       │   ├── entity/                  # 18 JPA domain entities
│       │   ├── filter/                  # SecurityFilter
│       │   ├── repository/              # Spring Data JPA repositories
│       │   ├── service/                 # Business logic layer
│       │   └── util/                    # XssUtils, ValidationUtils, DatabaseCheck
│       └── resources/
│           ├── application.yml          # Default MySQL profile (port 5000)
│           ├── application-h2.yml       # Embedded H2 profile (port 5000)
│           ├── schema.sql               # Core table definitions
│           ├── init-mysql.sql           # MySQL schema + seed data
│           └── static/                  # Pre-built Vue SPA assets
├── frontend/
│   ├── package.json                     # Vue 3 + Vite + ECharts scripts
│   ├── vite.config.js                   # Dev server & API proxy setup
│   └── src/
│       ├── api/                         # Axios API client & mock layer
│       ├── router/                      # Vue Router routes
│       └── views/                       # Role dashboards & feature views
└── init_database_complete.sql           # Complete SQL schema + synthetic test dataset
```

---

## Quick Start

### Prerequisites
- **JDK 21+** and **Maven 3.8+**
- **MySQL 8.0+** *(optional if running with the embedded H2 profile)*
- **Node.js 18+** & **pnpm** *(optional if modifying or running the frontend dev server)*

### Option 1: Zero-Setup Embedded H2 Mode (Fastest)
Spring Boot bundles both the embedded H2 database and the pre-built Vue frontend under `classpath:/static/`:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Once started, open:
- **Application**: `http://localhost:5000`
- **H2 Web Console**: `http://localhost:5000/h2-console` (`jdbc:h2:file:./data/employment_db`, user: `sa`, password: empty)

### Option 2: MySQL Mode
1. Initialize the database using the root script (contains schema and AI-generated synthetic test data):
   ```bash
   mysql -u root -p < init_database_complete.sql
   ```
2. Update your local database credentials in `backend/src/main/resources/application.yml` (`spring.datasource.username` / `password`), then run:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   Access the full app at `http://localhost:5000`.

### Option 3: Frontend Development Server (Separate Hot-Reload)
If developing the Vue frontend independently:

```bash
cd frontend
pnpm install
pnpm dev
```

> **Port Note**: `frontend/vite.config.js` runs on port `5000` and proxies `/api` to `http://localhost:8080`. When running `pnpm dev` alongside the backend, set `server.port: 8080` in `backend/src/main/resources/application.yml`.
