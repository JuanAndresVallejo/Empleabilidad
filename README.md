# Project & Task Management

Java 17 + Spring Boot 3 application using Clean Architecture and Hexagonal (Ports & Adapters). The domain layer is framework-free and all dependencies point inward.

## What This Provides
- Project and task management with ownership enforcement and soft deletes.
- JWT authentication with access + refresh tokens, refresh rotation, and logout revocation.
- Audit logging for project activation and task completion.
- Notification Strategy pattern (console or noop).
- Flyway migrations for schema and seed data.
- OpenAPI/Swagger UI with JWT support.
- Tailwind-based frontend for quick testing.

## Architecture Overview
- Domain: Pure entities and exceptions, no Spring/JPA dependencies.
- Application: Use cases and ports (in/out) for business rules.
- Infrastructure: JPA adapters, security, notification strategies, Flyway.
- Presentation: REST controllers and request/response models.

## Roles and Access
- USER: Can CRUD only their own projects and tasks.
- ADMIN: Can list users and view each user’s projects and tasks. Admins cannot create personal projects or tasks.

## Running Locally (Maven)
1) Start PostgreSQL and create a database:
   - DB: empleabilidad
   - User: empleabilidad
   - Password: empleabilidad
2) Run:
```
mvn spring-boot:run
```
3) Open:
- Frontend: http://localhost:8080/
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Health: http://localhost:8080/actuator/health

## Docker Compose
```
docker compose up --build
```

### Reset the Database (clean start)
```
docker compose down -v
docker compose up --build
```
This removes the DB volume and re-applies all Flyway migrations and seed data.

## Sample Credentials
- demo / password (USER)
- admin / password (ADMIN)

## Frontend Usage
- Login/Register at /.
- Users: manage their own projects and tasks (create, rename, activate, delete, complete).
- Admins: load users as cards, select a user to view projects and tasks, and create projects for that user.

## API Endpoints (Main)
Auth:
- POST /api/auth/register
- POST /api/auth/login
- POST /api/auth/refresh
- POST /api/auth/logout

Projects:
- POST /api/projects
- GET /api/projects
- PATCH /api/projects/{id} (rename)
- PATCH /api/projects/{id}/activate
- DELETE /api/projects/{id}
- GET /api/projects/{id}/tasks

Tasks:
- POST /api/projects/{projectId}/tasks
- PATCH /api/tasks/{id} (rename)
- PATCH /api/tasks/{id}/complete
- DELETE /api/tasks/{id}

Admin:
- GET /api/admin/users
- GET /api/admin/users/{id}/projects
- POST /api/admin/users/{id}/projects

Audit:
- GET /api/audit

## Database Migrations
Flyway runs automatically at startup:
- V1__init.sql creates tables
- V2__seed.sql seeds initial demo data
- V3__user_roles.sql introduces roles
- V4__auth_audit.sql adds refresh tokens and audit log
- V5__reset_seed.sql clears and re-seeds demo/admin accounts
- V6__normalize_seed_users.sql normalizes usernames/emails and re-hashes demo/admin passwords

## Technical Decisions
- Use cases enforce business rules (activation requires tasks, completed tasks are immutable, soft delete).
- JWT access/refresh tokens include type, uid, and role claims.
- Refresh tokens are stored hashed and rotated on each refresh.
- Notifications use Strategy pattern via APP_NOTIFICATION_STRATEGY=console|noop.
- JPA adapters keep persistence out of the domain.

## Tests
Run unit tests:
```
mvn test
```
Tests are application-layer only and mock all outbound ports.
