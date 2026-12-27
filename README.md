# verification-service

Standalone verification service monorepo.

## Tech Stack

- **Java:** 21
- **Spring Boot:** `4.1.2` (pinned in `backend/pom.xml`)
- **Build Tool:** Maven with Maven Wrapper (`backend/mvnw`)
- **Starters:** Web (`spring-boot-starter-webmvc`), Validation (`spring-boot-starter-validation`), Actuator (`spring-boot-starter-actuator`)

## Repository Layout

```text
.
├── backend/       # Spring Boot application and Maven Wrapper
├── docs/          # Project documentation and progress tracking
├── .env.example   # Sample environment variables (no real credentials)
├── .gitignore
└── README.md
```

## Setup

1. Ensure Java 21 is installed and active:
   ```bash
   java -version
   ```
2. (Optional) Copy the example environment file:
   ```bash
   cp .env.example .env
   ```

## Run

Start the backend from the repository root:

```bash
cd backend && ./mvnw spring-boot:run
```

By default, the service starts on port `8080`. Actuator health endpoint: `http://localhost:8080/actuator/health`.

## Test

Run the test suite using the Maven Wrapper:

```bash
cd backend && ./mvnw test
```
