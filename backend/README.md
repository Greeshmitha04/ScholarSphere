# Backend setup in STS

Java 17 and Maven are required. Import each service folder as **File > Import > Maven > Existing Maven Projects**. Create an empty PostgreSQL database named `scholarsphere_db` once in pgAdmin. Do not import or run a schema SQL file.

Configure `DB_USERNAME` and `DB_PASSWORD` in the Run Configuration environment for **auth-service, content-service, access-service and usage-service**. Each service's `src/main/resources/application.properties` contains the PostgreSQL URL and JPA configuration. `spring.jpa.hibernate.ddl-auto=update` creates/updates the tables from that service's entity classes.

Set the same Base64 `JWT_SECRET` in `auth-service` and `api-gateway`; set `ADMIN_EMAIL` and `ADMIN_PASSWORD` for the initial administrator in auth-service.

Start Eureka (8761), Auth (8081), Content (8082), Access (8083), Usage (8084), and Gateway (8080), in that order.
