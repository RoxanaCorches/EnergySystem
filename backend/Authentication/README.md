# Authentication Service

REST API authentication service built with Spring Boot, providing JWT (JSON Web Tokens) based authentication and integration with a user management service. Includes a Postman collection for quick testing.

## Project Structure

```
auth/
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── auth
│   │   │               ├── AuthenticationApplication.java
│   │   │               ├── config
│   │   │               │   ├── ApplicationConfig.java
│   │   │               │   ├── JwtAuthenticationFilter.java
│   │   │               │   ├── JwtService.java
│   │   │               │   ├── RabbitMQConfig.java
│   │   │               │   ├── RestTemplateConfig.java
│   │   │               │   └── SecurityConfiguration.java
│   │   │               ├── controllers
│   │   │               │   ├── AuthController.java
│   │   │               │   └── SyncUserController.java
│   │   │               ├── dtos
│   │   │               │   ├── AuthDTO.java
│   │   │               │   ├── AuthenticationRequest.java
│   │   │               │   ├── AuthenticationResponse.java
│   │   │               │   ├── AuthSyncDTO.java
│   │   │               │   ├── builders/
│   │   │               │   ├── CustomUserDetailsService.java
│   │   │               │   ├── RegisterRequest.java
│   │   │               │   ├── UserDetailsDTO.java
│   │   │               │   └── validators
│   │   │               │       ├── annotation
│   │   │               │       │   └── AgeLimit.java
│   │   │               │       └── AgeValidator.java
│   │   │               ├── entities
│   │   │               │   ├── Auth.java
│   │   │               │   └── Role.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── repositories
│   │   │               │   └── AuthRepository.java
│   │   │               └── services
│   │   │                   ├── AuthService.java
│   │   │                   └── SyncUserService.java
│   │   └── resources
│   │       ├── application.properties
│   │       └── auth-api.yaml
│   └── test
│       └── java
│           └── com
│               └── example
│                   └── demo
│                       └── DemoApplicationTests.java
├── .gitattributes
├── .gitignore
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── postman_collection.json
```

- **`src/main/java/...`** — Spring Boot source code
- **`src/main/resources/application.properties`** — Application configuration
- **`src/main/resources/auth-api.yaml`** — OpenAPI/Swagger specification
- **`postman_collection.json`** — Postman collection for import
- **`pom.xml`** — Maven project with Spring Boot 3.4.3 and Java 17
- **`Dockerfile`** — Docker configuration for containerization deployment

## Prerequisites

- **Java JDK 17**
- **PostgreSQL** server accessible from the application (configurable in `application.properties`)
- **Maven** (included in project via Maven Wrapper)
- **Postman** (optional, for testing)

## Database (PostgreSQL)

The application expects the PostgreSQL database to already exist. Default connection values:

```
DB_IP=postgres-auth
DB_PORT=5433
DB_USER=postgres
DB_PASSWORD=roxanna
DB_DBNAME=credential_database
```

> **Note:** Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so tables will be created/updated automatically on first run.

## Configuration

All important settings are in `src/main/resources/application.properties`. They can be overridden via environment variables:

| Purpose          | Property            | Env Variable  | Default                    |
| ---------------- | ------------------- | ------------- | -------------------------- |
| DB host          | `database.ip`       | `DB_IP`       | `postgres-auth`            |
| DB port          | `database.port`     | `DB_PORT`     | `5433`                     |
| DB user          | `database.user`     | `DB_USER`     | `postgres`                 |
| DB password      | `database.password` | `DB_PASSWORD` | `roxanna`                  |
| DB name          | `database.name`     | `DB_DBNAME`   | `credential_database`      |
| HTTP port        | `server.port`       | `PORT`        | `8082`                     |
| User Service URL | `user.service.url`  | -             | `http://user-service:8083` |

Effective JDBC URL:

```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```

## How to Run

From the project root directory (`auth/`), run with Maven Wrapper:

### Windows (PowerShell)

```powershell
# 1) Set environment variables if you need non-default values
$env:DB_IP="localhost"
$env:DB_PORT="5433"
$env:DB_USER="postgres"
$env:DB_PASSWORD="roxanna"
$env:DB_DBNAME="credential_database"
$env:PORT="8082"

# 2) Start the application
.\mvnw.cmd spring-boot:run
```

The application will start on: **http://localhost:8082** (unless you changed `PORT`).

## Docker

Build and run the Docker container:

```bash
# Build image
docker build -t auth-service ./auth

# Run container
docker run -p 8082:8082 \
  -e DB_IP=postgres-auth \
  -e DB_PORT=5433 \
  -e DB_USER=postgres \
  -e DB_PASSWORD=roxanna \
  -e DB_DBNAME=credential_database \
  auth-service
```

## API Endpoints

### 1. Login (Authentication)

**POST** `/auth/login`

Allows authentication for any user. Returns a JWT token.

**Request Body:**

```json
{
  "username": "username",
  "password": "password"
}
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "authUserDTO": {
    "id": "uuid",
    "username": "username",
    "password": "password",
    "role": "ADMIN|CLIENT"
  }
}
```

### 2. Register (Registration)

**POST** `/auth/register`

Allows registration of a new user. **Requires authentication as ADMIN** (Bearer token in header).

**Headers:**

```
Authorization: Bearer <admin_jwt_token>
```

**Request Body:**

```json
{
  "name": "string",
  "username": "string",
  "password": "string",
  "email": "string",
  "address": "string",
  "age": 25
}
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "authUserDTO": {
    "id": "uuid",
    "username": "string",
    "password": "string"
  }
}
```

> **Note:** Upon registration, the service creates a user in the authentication database and synchronizes data with User Service.

## Testing with Postman

1. Create/sign in to your **Postman** account
2. **Import** the collection file: `postman_collection.json`
3. In Postman, verify the collection variables:
   - `baseUrl` → `http://localhost:8082`
   - `resource` → `auth`
4. Run the requests in order:
   - First perform **Login** to obtain a token
   - Then use the token to access protected endpoints

## Where It Runs

The application binds by default to port **8082** on the host machine. The port can be configured via the `PORT` environment variable.
