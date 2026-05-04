# Backend API

Spring Boot API for the Weight Tracker app.

## Stack

- Java 21
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Jakarta Bean Validation
- PostgreSQL driver
- H2 for tests in PostgreSQL compatibility mode

## Package Structure

- `config` for application-wide configuration
- `controller` for HTTP endpoints
- `dto` for request and response models
- `exception` for shared exception handling
- `model` for JPA entities
- `repository` and `repository/interfaces` for data access
- `service` and `service/interfaces` for business logic
- `security` for JWT parsing and request authentication

## Implemented Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/users/me`
- `GET /api/weight-entries`
- `POST /api/weight-entries`
- `GET /api/weight-entries/{id}`
- `PUT /api/weight-entries/{id}`
- `DELETE /api/weight-entries/{id}`
- `GET /api/weight-insights`

## Auth Flow

Registration accepts a `username` and `password`, creates a `USER` profile, and stores an Argon2 password hash. Login returns a short-lived bearer token and sets a refresh token as an HttpOnly cookie. Refresh rotates the cookie-backed refresh token.

## Configuration

The backend reads:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_SECURITY_JWT_SECRET`
- `APP_SECURITY_JWT_ACCESS_TOKEN_EXPIRATION_SECONDS`
- `APP_SECURITY_JWT_REFRESH_TOKEN_EXPIRATION_SECONDS`

## Running

```powershell
.\mvnw.cmd spring-boot:run
```

## Testing

```powershell
.\mvnw.cmd test
```

`src/main/resources/schema.sql` creates the application tables for SQL init. Functional tests create their own users and entries.
