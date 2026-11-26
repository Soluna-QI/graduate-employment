# Backend Deployment Guide

## Overview

The Graduate Employment Management System backend is built on **Spring Boot 3.3.0** (Java 21) with Spring Data JPA, Spring Security (BCrypt), and support for embedded **H2** (zero-config local/demo runs) as well as **MySQL 8** and **PostgreSQL**.

## Requirements

| Component | Version | Notes |
| --- | --- | --- |
| JDK | 21+ | Required for runtime and Maven build |
| Maven | 3.9+ | Required to build or run from source |
| MySQL | 8.0+ | Optional if using the embedded `h2` profile |
| Node.js + pnpm | 20+ / 9+ | Only needed when rebuilding `frontend/` assets |

## Configuration Profiles

### 1. Embedded H2 Profile (`application-h2.yml`) — Zero External Setup

Runs out of the box and triggers `DataInitializer` to seed demo records automatically when the database is empty:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

- Server port: `8080` (override via `SERVER_PORT`)
- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/employment_db` (`sa` / empty password)

### 2. MySQL Profile (`application.yml`)

Create the database manually or import `src/main/resources/init-mysql.sql`:

```sql
CREATE DATABASE IF NOT EXISTS employment_system
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Configure connection credentials using environment variables instead of editing YAML files directly:

```bash
export SERVER_PORT=8080
export DB_URL="jdbc:mysql://localhost:3306/employment_system?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"
export APP_AUTH_SECRET="replace-with-random-secret"

mvn spring-boot:run
```

### 3. Production JAR Deployment

```bash
cd backend
mvn clean package -DskipTests
java -Xms512m -Xmx1024m -jar target/graduate-employment-system-1.0.0.jar
```

If deploying against PostgreSQL using `application-prod.yml`, copy or reference it with `--spring.config.additional-location=file:./application-prod.yml` and supply `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` via environment variables.

## Core API Endpoints

| Endpoint | Method | Description |
| --- | --- | --- |
| `/health` | GET | Service health check |
| `/api/students`, `/api/students/login`, `/api/students/register` | GET / POST | Student management and auth |
| `/api/companies`, `/api/companies/login`, `/api/companies/pending-audit` | GET / POST | Company management, audit, and auth |
| `/api/teachers`, `/api/admins` | GET / POST / PUT / DELETE | Teacher and admin accounts |
| `/api/positions` | GET / POST / PUT / DELETE | Job position listings and search |
| `/api/applications` | GET / POST / PUT / DELETE | Resume applications and interview state transitions |
| `/api/job-fairs`, `/api/job-fairs/{id}/register` | GET / POST / PUT / DELETE | Job fair management and registration |
| `/api/guidance`, `/api/student-guidance` | GET / POST / PUT / DELETE | Career guidance articles and teacher notes |
| `/api/employment-info`, `/api/announcements`, `/api/messages` | GET / POST / PUT / DELETE | Campus news, announcements, and Q&A messages |
| `/api/employment-records` | GET / POST / PUT / DELETE | Student placement records |
| `/api/statistics/*` | GET | Analytics endpoints (`overview`, `employment-rate`, `college-employment`, `major-employment`, `position-distribution`, `salary-distribution`, `monthly-trend`) |

## Demo Accounts (Seeded by `DataInitializer`)

| Role | Login Identifier | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Teacher | `teacher1` | `teacher123` |
| Student | `2024001` | `123456` |
| Company | `alibaba` | `123456` |

## Rebuilding Embedded Frontend Assets

When deploying as a single Spring Boot JAR, build `frontend/` with Vite and copy the `dist/` output into `src/main/resources/static/`:

```bash
cd ../frontend
pnpm install && pnpm build
rm -rf ../backend/src/main/resources/static/*
cp -R dist/* ../backend/src/main/resources/static/
```
