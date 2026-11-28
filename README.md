# ScholarSphere Digital Knowledge Platform

## Stack
- Frontend: HTML, CSS and JavaScript (open `frontend` with VS Code Live Server).
- Backend: Spring Boot microservices, Eureka discovery and Spring Cloud Gateway.
- Database: PostgreSQL database `scholarsphere_db`; tables are created/updated automatically by each service's JPA entities.

## Database setup (no SQL script)
1. In pgAdmin, create an empty PostgreSQL database named `scholarsphere_db` once. A database server must exist, but **do not run any SQL schema file**.
2. Run `setup_windows.ps1` once from the extracted `scholarsphere` folder. It asks for your local PostgreSQL password and updates the four service configuration files automatically; no manual code editing is needed.
3. Every data service has PostgreSQL/JPA settings in its own `src/main/resources/application.properties`; `spring.jpa.hibernate.ddl-auto=update` creates/updates tables from Java entity classes on startup.

Default connection settings are `jdbc:postgresql://localhost:5432/scholarsphere_db` and username `postgres`. Set the password directly in each service’s `application.properties`.

## JWT / admin setup
The project already contains the same valid Base64 JWT key in Auth Service and API Gateway, so no JWT environment variable setup is required for this demo. In `auth-service`, you may set `ADMIN_EMAIL` and `ADMIN_PASSWORD` if you want to override the bootstrap admin account. Do not use the example password for a real deployment.

## Start order and ports
1. `eureka-server` — 8761
2. `auth-service` — 8081
3. `content-service` — 8082
4. `access-service` — 8083
5. `usage-service` — 8084
6. `api-gateway` — 8080
7. Frontend using VS Code Live Server, normally `http://localhost:5500`.

## Persistence
- Auth Service: `users` table (passwords are BCrypt hashes).
- Content Service: `resources` table.
- Access Service: `resource_requests` table.
- Usage Service: `usage_events` table.

The services share the same PostgreSQL database but own their respective tables. Database schema is managed by Java JPA entities and each service's `application.properties`; there is no standalone SQL file.
