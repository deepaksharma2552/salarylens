# 💰 SalaryLens — Spring Boot + Hibernate Edition

IT Salary Intelligence Platform rewritten with a production-grade Java backend.

## Tech Stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Backend    | Spring Boot 3.2 + Spring Security       |
| ORM        | Hibernate (via Spring Data JPA)         |
| Database   | PostgreSQL 15                           |
| Auth       | JWT (jjwt library)                      |
| Frontend   | React 18 + Vite + Tailwind CSS          |
| Charts     | Recharts                                |
| Export     | OpenCSV                                 |
| Container  | Docker + Docker Compose                 |

---

## Project Structure

```
salarylens/
├── backend/
│   ├── src/main/java/com/salarylens/
│   │   ├── SalaryLensApplication.java      ← Entry point
│   │   ├── config/
│   │   │   └── DataSeeder.java             ← Auto-seeds DB on startup
│   │   ├── controller/
│   │   │   ├── SalaryController.java       ← REST endpoints
│   │   │   └── Controllers.java            ← Company + Auth controllers
│   │   ├── entity/
│   │   │   ├── Company.java                ← @Entity with @OneToMany
│   │   │   ├── Salary.java                 ← @Entity with @ManyToOne
│   │   │   └── User.java                   ← @Entity with Role enum
│   │   ├── repository/
│   │   │   ├── SalaryRepository.java       ← JPQL queries + Spring Data
│   │   │   ├── CompanyRepository.java
│   │   │   └── UserRepository.java
│   │   ├── security/
│   │   │   ├── JwtUtils.java               ← Token generation/validation
│   │   │   └── SecurityConfig.java         ← Filter chain, CORS, auth rules
│   │   ├── service/
│   │   │   ├── SalaryService.java          ← Business logic
│   │   │   └── AuthService.java            ← Register/login
│   │   └── exception/
│   │       └── GlobalExceptionHandler.java ← @RestControllerAdvice
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   │   ├── api/client.js                   ← All API calls to Spring Boot
│   │   ├── pages/                          ← Dashboard, Detail, Compare, etc.
│   │   └── App.jsx
│   ├── Dockerfile
│   └── nginx.conf
│
└── docker-compose.yml
```

---

## Quick Start (Docker — Recommended)

```bash
# 1. Clone the repo
git clone https://github.com/YOUR_USERNAME/salarylens.git
cd salarylens

# 2. Start everything (PostgreSQL + Spring Boot + React)
docker-compose up --build

# 3. Open in browser
open http://localhost:5173
```

Database is auto-seeded with 8 companies and 36 salary entries on first startup.

---

## Manual Setup (No Docker)

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+
- PostgreSQL 15 running locally

### Backend

```bash
cd backend

# 1. Create the database
psql -U postgres -c "CREATE DATABASE salarylens;"

# 2. Configure (edit if needed)
# src/main/resources/application.properties

# 3. Run
./mvnw spring-boot:run
# API available at http://localhost:8080/api
```

### Frontend

```bash
cd frontend

# 1. Install dependencies
npm install

# 2. Set API URL
echo "VITE_API_URL=http://localhost:8080/api" > .env

# 3. Run
npm run dev
# App available at http://localhost:5173
```

---

## API Reference

### Public (no auth required)

| Method | Endpoint                          | Description                   |
|--------|-----------------------------------|-------------------------------|
| GET    | /api/salaries                     | List salaries (filterable)    |
| GET    | /api/salaries?company=Google      | Filter by company name        |
| GET    | /api/salaries?level=L5&role=SDE   | Filter by level and role      |
| GET    | /api/salaries?sort=baseSalary     | Sort by field                 |
| GET    | /api/salaries/by-company/{id}     | All salaries for a company    |
| GET    | /api/salaries/compare?ids=1,2,3   | Comparison data (max 3)       |
| GET    | /api/salaries/stats               | Aggregated global stats       |
| GET    | /api/salaries/filters             | Available filter options      |
| GET    | /api/salaries/export              | Download CSV                  |
| GET    | /api/companies                    | List all companies            |
| GET    | /api/companies/{id}               | Company detail                |

### Auth

| Method | Endpoint             | Body                          |
|--------|----------------------|-------------------------------|
| POST   | /api/auth/register   | `{"email","password"}`        |
| POST   | /api/auth/login      | `{"email","password"}`        |

Returns: `{"token":"...","email":"...","role":"USER|ADMIN"}`

### Authenticated (Bearer token required)

| Method | Endpoint             | Description                   |
|--------|----------------------|-------------------------------|
| POST   | /api/salaries        | Submit salary (pending review)|

### Admin only (ROLE_ADMIN)

| Method | Endpoint                         | Description        |
|--------|----------------------------------|--------------------|
| GET    | /api/salaries/admin/pending      | Pending submissions|
| PATCH  | /api/salaries/admin/approve/{id} | Approve entry      |
| DELETE | /api/salaries/admin/reject/{id}  | Reject + delete    |
| PATCH  | /api/salaries/admin/edit/{id}    | Edit any field     |
| POST   | /api/companies                   | Create company     |

---

## Default Admin Account

```
Email:    admin@salarylens.com
Password: admin123
```

⚠️ Change this immediately in production via the DB or a PATCH request.

---

## Hibernate / JPA Details

- `Company` ↔ `Salary` — `@OneToMany` / `@ManyToOne` with lazy loading on Company side
- `totalCompensation` is auto-computed via `@PrePersist` / `@PreUpdate` hooks
- Custom JPQL queries in `SalaryRepository` for filtering, aggregation, and comparison
- `spring.jpa.hibernate.ddl-auto=update` — schema auto-managed in development

---

## Environment Variables

| Variable                    | Default                              | Description           |
|-----------------------------|--------------------------------------|-----------------------|
| SPRING_DATASOURCE_URL       | jdbc:postgresql://localhost:5432/... | DB connection URL     |
| SPRING_DATASOURCE_USERNAME  | postgres                             | DB username           |
| SPRING_DATASOURCE_PASSWORD  | password                             | DB password           |
| APP_JWT_SECRET              | (long string)                        | JWT signing secret    |
| APP_JWT_EXPIRATION_MS       | 86400000                             | Token TTL (24h)       |
| VITE_API_URL                | http://localhost:8080/api            | Frontend → API URL    |
