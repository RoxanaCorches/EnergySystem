# User Management Microservice

A Spring Boot microservice for managing users in the Energy System backend. This service provides RESTful APIs for user CRUD operations, role-based access management, and synchronization with the device service.

## Project Structure

```
UserManagement/
├── user-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── example/
│   │   │   │           └── userservice/
│   │   │   │               ├── config/
│   │   │   │               │   ├── RabbitMQConfig.java
│   │   │   │               │   └── RestTemplateConfig.java
│   │   │   │               ├── controllers/
│   │   │   │               │   ├── SyncAuthController.java
│   │   │   │               │   └── UserController.java
│   │   │   │               ├── dtos/
│   │   │   │               │   ├── builders/
│   │   │   │               │   │   └── UserBuilder.java
│   │   │   │               │   ├── validators/
│   │   │   │               │   ├── AuthUserSyncDTO.java
│   │   │   │               │   ├── UserDetailsDTO.java
│   │   │   │               │   ├── UserDTO.java
│   │   │   │               │   ├── UserGetDTO.java
│   │   │   │               │   ├── UserSyncDTO.java
│   │   │   │               │   └── UserUpdateDTO.java
│   │   │   │               ├── entities/
│   │   │   │               │   ├── Role.java
│   │   │   │               │   └── User.java
│   │   │   │               ├── handlers/
│   │   │   │               │   ├── exceptions/
│   │   │   │               │   │   └── model/
│   │   │   │               │   │       ├── CustomException.java
│   │   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │   │               │   │       └── ResourceNotFoundException.java
│   │   │   │               │   └── RestExceptionHandler.java
│   │   │   │               ├── repositories/
│   │   │   │               │   └── UserRepository.java
│   │   │   │               ├── services/
│   │   │   │               │   └── UserService.java
│   │   │   │               └── UserApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   │       └── java/
│   │           └── com/
│   │               └── example/
│   │                   └── demo/
│   │                       └── DemoApplicationTests.java
│   ├── Dockerfile
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   ├── postman_collection.json
│   └── user-api.yaml
└── README.md
```

- `src/main/...` — Spring Boot source code
- `src/main/resources/application.properties` — application configuration
- `postman_collection.json` — Postman collection for API testing
- `user-api.yaml` — OpenAPI 3.0.3 specification for the User Service API
- `pom.xml` — Maven project with Spring Boot 3.3.4 and Java 21
- `Dockerfile` — Docker configuration for containerized deployment

## Features

- **User CRUD Operations** - Create, read, update, and delete users
- **Role-Based Access** - Support for ADMIN and CLIENT roles
- **Device Sync** - Synchronization endpoint for device service integration
- **RabbitMQ Integration** - Message queue integration for async communication with auth and device services
- **RESTful API** - Standard REST endpoints with proper HTTP status codes
- **Exception Handling** - Centralized exception handling with custom error responses
- **Database Integration** - PostgreSQL database with JPA/Hibernate

## Prerequisites

- **Java JDK 21**
- **Maven 3.9+** (Maven wrapper included)
- **PostgreSQL** server (accessible from the application)
- **RabbitMQ** server (for message queue integration)
- **Docker** (optional, for containerized deployment)
- **Postman** (optional, for API testing)

## Database (PostgreSQL)

The application expects a PostgreSQL database to already exist. Default connection values:

```
DB_IP=postgres-user
DB_PORT=5433
DB_USER=postgres
DB_PASSWORD=roxanna
DB_DBNAME=user_database
```

> Note: Hibernate is set to `spring.jpa.hibernate.ddl-auto=update`, so tables will be created/updated automatically on first run

## Configuration

All important settings are in `user-service/src/main/resources/application.properties`. You can override them via environment variables:

| Purpose            | Property                   | Env var         | Default                      |
| ------------------ | -------------------------- | --------------- | ---------------------------- |
| DB host            | `database.ip`              | `DB_IP`         | `postgres-user`              |
| DB port            | `database.port`            | `DB_PORT`       | `5433`                       |
| DB user            | `database.user`            | `DB_USER`       | `postgres`                   |
| DB password        | `database.password`        | `DB_PASSWORD`   | `roxanna`                    |
| DB name            | `database.name`            | `DB_DBNAME`     | `user_database`              |
| HTTP port          | `server.port`              | `PORT`          | `8083`                       |
| RabbitMQ host      | `spring.rabbitmq.host`     | `RABBITMQ_HOST` | `rabbitmq`                   |
| RabbitMQ port      | `spring.rabbitmq.port`     | `RABBITMQ_PORT` | `5672`                       |
| RabbitMQ username  | `spring.rabbitmq.username` | `RABBITMQ_USER` | `admin`                      |
| RabbitMQ password  | `spring.rabbitmq.password` | `RABBITMQ_PASS` | `admin`                      |
| Device service URL | `device.service.url`       | -               | `http://device-service:8081` |

Effective JDBC URL:

```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```

## How to Run

From the `user-service/` directory, run with the Maven Wrapper:

**Windows (PowerShell):**

```powershell
# 1) Set environment variables if you need non-defaults
$env:DB_IP="localhost"
$env:DB_PORT="5433"
$env:DB_USER="postgres"
$env:DB_PASSWORD="roxanna"
$env:DB_DBNAME="user_database"
$env:PORT="8083"

# 2) Start the application
.\mvnw.cmd spring-boot:run
```

The application will start on: **http://localhost:8083**.

### Docker

Build and run the Docker container:

```bash
cd user-service

# Build the image
docker build -t user-service .

# Run the container
docker run -p 8083:8083 \
  -e DB_IP=postgres-user \
  -e DB_PORT=5433 \
  -e DB_USER=postgres \
  -e DB_PASSWORD=roxanna \
  -e DB_DBNAME=user_database \
  user-service
```

## API Endpoints

The User Service provides the following REST endpoints:

### User Management

- **GET** `/users` — Retrieve all users
- **POST** `/users` — Create a new user
  - Request body: `UserDetailsDTO` (JSON)
  - Returns: `UserDetailsDTO` with location header
- **GET** `/users/{id}` — Get user by ID (UUID)
  - Returns: `UserDetailsDTO`
  - Status: 200 (found), 404 (not found)
- **PUT** `/users/{id}` — Update an existing user
  - Request body: `UserUpdateDTO` (JSON)
  - Returns: Success message
  - Status: 200 (updated), 400 (invalid data), 404 (not found)
- **DELETE** `/users/{id}` — Delete a user by ID
  - Returns: Success message
  - Status: 200 (deleted), 404 (not found), 500 (server error)

### Authentication Sync

- **POST** `/sync/auth` — Create user from device service
  - Request body: `UserDetailsDTO` (JSON)
  - Returns: UUID of created user

### Swagger Documentation

Full API specification is available in `user-service/user-api.yaml` (OpenAPI 3.0.3 format).

## Testing with Postman

1. Create/sign in to your **Postman** account
2. **Import** the collection file: `user-service/postman_collection.json`
3. In Postman, verify the collection variables:
   - `baseUrl` → `http://localhost:8083`
   - `resource` → `users`
4. Run the requests in order (the collection includes tests that remember `userId` after create)

## Where it Runs

By default, the application binds to `PORT` (default **8083**) on your machine.

The service integrates with:

- **Device Service** at `http://device-service:8081` (configured via `device.service.url`)
- **Authentication Service** via `/sync/auth` endpoint and RabbitMQ message queue
- **RabbitMQ** message broker for async communication (exchange: `sync.exchange`)

---
