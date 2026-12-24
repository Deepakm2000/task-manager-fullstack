# Task Manager – Full Stack (Spring Boot + React)

A Jira/Trello-style task manager: create projects, add and assign tasks, and move them across a board (To do → In progress → Done). Secured with JWT authentication and role-based access (ADMIN / USER).

![Task board](docs/screenshots/board.png)

## Tech stack

**Backend:** Java 26 · Spring Boot 4.2 · Spring Security + JWT (jjwt) · Spring Data JPA (Hibernate) · MySQL · Bean Validation · springdoc-openapi (Swagger) · Lombok · Maven

**Frontend:** React · Vite · React Router · Axios

## Features

- **Authentication:** register and log in; passwords hashed with BCrypt; stateless JWT sent as `Authorization: Bearer <token>`
- **Role-based access:** only ADMIN can create projects and delete tasks (`@PreAuthorize`); the UI also hides those actions for USER
- **Projects and tasks:** CRUD, task assignment, due dates, status changes (TODO / IN_PROGRESS / DONE)
- **Filtering and pagination:** `GET /api/projects/{id}/tasks?status=TODO&page=0&size=10&sort=createdAt,desc`
- **Validation and error handling:** `@Valid` request DTOs and a global `@RestControllerAdvice` returning consistent JSON errors (400, 401, 403, 404, 409)
- **Performance:** `@EntityGraph` on task queries to avoid the N+1 problem
- **API docs:** interactive Swagger UI with JWT "Authorize" support
- **Frontend:** protected routes, auth context, Axios interceptors (attach token, auto-logout on 401), Kanban-style board

## Architecture

```
React (Vite, :5173)
   │  Axios + JWT
   ▼
Spring Boot (:8080)
   JwtAuthFilter → SecurityFilterChain
   Controller → Service (@Transactional) → Repository (Spring Data JPA)
   │
   ▼
MySQL (taskdb)
```

## Project structure

```
Task_manager_java/
├── taskManager/                  # Spring Boot backend
│   └── src/main/java/com/deepak/taskmanager/
│       ├── config/               # SecurityConfig, OpenApiConfig, DataSeeder
│       ├── controller/           # Auth, Project, Task, User REST controllers
│       ├── dto/                  # Request/response records
│       ├── entity/               # User, Project, Task, enums
│       ├── exception/            # Custom exceptions + GlobalExceptionHandler
│       ├── repository/           # Spring Data JPA repositories
│       ├── security/             # JwtService, JwtAuthFilter, UserDetailsService
│       └── service/              # Business logic
└── taskManagerUi/taskmanager-ui/ # React frontend
    └── src/
        ├── api/                  # Axios client + interceptors
        ├── components/           # Navbar, ProtectedRoute, TaskCard
        ├── context/              # AuthContext
        └── pages/                # Login, Projects, Task board
```

## Getting started

### Prerequisites
- JDK 17+ (built with JDK 26)
- Node.js 18+
- MySQL 8+

### 1. Database

```sql
CREATE DATABASE taskdb;
CREATE USER 'taskuser'@'localhost' IDENTIFIED BY 'taskpass';
GRANT ALL PRIVILEGES ON taskdb.* TO 'taskuser'@'localhost';
```

Credentials can be overridden with the `DB_USERNAME` and `DB_PASSWORD` environment variables.

### 2. Backend

```bash
cd taskManager
./mvnw spring-boot:run
```

- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

Tables are created automatically, and two demo users are seeded on first start.

### 3. Frontend

```bash
cd taskManagerUi/taskmanager-ui
npm install
npm run dev
```

Open http://localhost:5173

### Demo accounts

| Role  | Email               | Password |
|-------|---------------------|----------|
| ADMIN | admin@example.com   | admin123 |
| USER  | deepak@example.com  | user123  |

## API overview

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register (role USER) |
| POST | `/api/auth/login` | Public | Log in, returns JWT |
| GET | `/api/projects` | Authenticated | List projects |
| POST | `/api/projects` | ADMIN | Create project |
| GET | `/api/projects/{id}` | Authenticated | Project details |
| GET | `/api/projects/{id}/tasks` | Authenticated | Tasks (filter by status, paged) |
| POST | `/api/projects/{id}/tasks` | Authenticated | Create task |
| GET | `/api/tasks/{id}` | Authenticated | Task details |
| PATCH | `/api/tasks/{id}/status?status=DONE` | Authenticated | Change status |
| DELETE | `/api/tasks/{id}` | ADMIN | Delete task |
| GET | `/api/users` | Authenticated | List users (for assignment) |

## Screenshots

| Login | Projects | Task board |
|-------|----------|------------|
| ![Login](docs/screenshots/login.png) | ![Projects](docs/screenshots/projects.png) | ![Board](docs/screenshots/board.png) |

## Possible improvements

- Refresh tokens and token revocation
- Unit and integration tests (JUnit 5, Mockito, `@WebMvcTest`, `@DataJpaTest`)
- Drag-and-drop between board columns
- Task comments and activity history
- Docker Compose for MySQL + backend