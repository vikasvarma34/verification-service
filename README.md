# verification-service

Standalone verification service monorepo.

## Tech Stack

- **Java:** 21
- **Spring Boot:** `4.1.2` (pinned in `backend/pom.xml`)
- **Build Tool:** Maven with Maven Wrapper (`backend/mvnw`)
- **Starters:** Web (`spring-boot-starter-webmvc`), Validation (`spring-boot-starter-validation`), Actuator (`spring-boot-starter-actuator`), Data Redis (`spring-boot-starter-data-redis`)
- **Redis (local lab):** `redis:8.12.2` (official Redis Open Source 8.x image, pinned in `compose.yaml`; persistence disabled)

## Redis License

Redis Open Source 8.x is available under your choice of **AGPLv3**, **RSALv2**, or **SSPLv1**. See the official Redis licensing documentation for details.

## Repository Layout

```text
.
├── backend/       # Spring Boot application and Maven Wrapper
├── docs/          # Project documentation and progress tracking
├── compose.yaml   # Local Redis service (127.0.0.1:6379, persistence disabled)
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
3. Generate two distinct local secrets (`OTP_HMAC_SECRET` and `DESTINATION_HMAC_SECRET`, each Base64-encoded 32 random bytes; required for application startup):
   ```bash
   openssl rand -base64 32
   openssl rand -base64 32
   ```
   Export them in your shell or set them in `.env` before running the backend. Never reuse the same value for both secrets and never commit real secrets.

## Local Redis

Start Redis (bound to `127.0.0.1:6379` only, with RDB snapshots and AOF disabled):

```bash
docker compose up -d redis
```

Check container status and health:

```bash
docker compose ps
docker compose exec redis redis-cli PING
```

Stop Redis:

```bash
docker compose down
```

## Run

Start Redis first (required for Redis health indicator and integration tests), then start the backend from the repository root:

```bash
cd backend && ./mvnw spring-boot:run
```

Redis connection settings are configured via environment variables (defaults shown):

- `REDIS_HOST` (`localhost`)
- `REDIS_PORT` (`6379`)

Required security configuration:

- `OTP_HMAC_SECRET` — Base64-encoded secret decoding to at least 32 bytes (no default; startup fails if missing, malformed, or too short). Generate locally with `openssl rand -base64 32`.
- `DESTINATION_HMAC_SECRET` — separate Base64-encoded secret decoding to at least 32 bytes (no default; must differ from `OTP_HMAC_SECRET`). Generate a distinct value with `openssl rand -base64 32`.

By default, the service starts on port `8080`. Actuator health endpoint: `http://localhost:8080/actuator/health`.

## Test

Ensure the local Redis container is running (`docker compose up -d redis`), then run the test suite using the Maven Wrapper:

```bash
cd backend && ./mvnw test
```
