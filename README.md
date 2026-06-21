# 🎓 Exam Portal System

A full-stack online examination platform built with **Spring Boot 3.4 + Java 21** (backend) and **React 18 + Vite** (frontend).

---

## 📁 Project Structure

```
exam-portal/
├── backend/          # Spring Boot REST API
└── frontend/         # React SPA
```

---

## ⚙️ Prerequisites

| Tool        | Version     |
|-------------|-------------|
| Java        | 21+         |
| Maven       | 3.9+        |
| Node.js     | 18+         |
| PostgreSQL  | 14+         |

---

## 🗄️ Database Setup

```sql
-- Run in psql
CREATE DATABASE exam_portal;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE exam_portal TO postgres;
```

> Flyway will auto-create all tables on first startup.

---

## 🚀 Run Backend

```bash
cd backend

# Edit DB credentials if needed
# src/main/resources/application.properties
# spring.datasource.username=postgres
# spring.datasource.password=postgres

mvn clean install -DskipTests
mvn spring-boot:run
```

Backend runs at: **http://localhost:8080**  
Swagger UI: **http://localhost:8080/swagger-ui.html**

**Default admin account** (seeded by Flyway):
- Email: `admin@examportal.com`
- Password: `password`

---

## 🌐 Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at: **http://localhost:5173**

> The Vite proxy forwards `/api/*` → `http://localhost:8080/*` automatically.

---

## 🔗 Connecting Both

No extra config needed. The `vite.config.js` proxy handles CORS automatically in dev.

For production, build the frontend and serve via Nginx or embed in the Spring Boot JAR.

---

## 👤 Default Credentials

| Role    | Email                    | Password   |
|---------|--------------------------|------------|
| Admin   | admin@examportal.com     | password   |
| Student | Register at `/register`  | your choice|

---

## 📋 Key API Endpoints

| Method | Endpoint                             | Description              |
|--------|--------------------------------------|--------------------------|
| POST   | /auth/login                          | Login (admin + student)  |
| POST   | /auth/register                       | Student self-register    |
| GET    | /admin/dashboard                     | Dashboard stats          |
| GET    | /admin/categories                    | List categories          |
| POST   | /admin/categories                    | Create category          |
| GET    | /admin/questions                     | List questions           |
| POST   | /admin/questions                     | Create MCQ question      |
| GET    | /admin/tests                         | List tests               |
| POST   | /admin/tests                         | Create test              |
| POST   | /admin/tests/{uuid}/questions        | Add question to test     |
| PATCH  | /admin/tests/{uuid}/activate         | Activate test            |
| GET    | /admin/results/{testUuid}            | View student results     |
| GET    | /student/tests                       | Available tests          |
| POST   | /student/tests/{uuid}/start          | Start/resume test        |
| PATCH  | /student/tests/{uuid}/ping           | Save remaining time      |
| POST   | /student/tests/{uuid}/submit         | Submit answers           |
| GET    | /student/tests/{uuid}/result         | View result              |

---

## 🧪 Tech Stack

**Backend:** Java 21, Spring Boot 3.4.1, Spring Security, JWT, Flyway, MapStruct, Lombok, PostgreSQL  
**Frontend:** React 18, React Router 6, Axios, Vite

---

## 🔮 Remaining / Future Enhancements

- Unit tests (EvaluationService, AuthService)
- Email notifications on result
- Question randomization
- Negative marking support
- Docker Compose setup
- Mobile responsive UI
