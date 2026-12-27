# Progress

| Task | Description | Status |
| ---- | ----------- | ------ |
| A01  | Minimal monorepo bootstrap (Java 21, Spring Boot 4.1.2, Maven Wrapper, Web/Validation/Actuator, context-load test, docs, gitignore, `.env.example`) | Completed (27 December 2026) |
| A02  | Local Redis 8.12.2 Compose service (`127.0.0.1:6379`, persistence disabled, healthcheck, docs) | Completed (27 December 2026) |
| A03  | Manual Redis commands lab (`SET`, `GET`, `EX`, `TTL`, `HSET`, `HGETALL`, `EXPIRE`, `INCR`, `NX`) | Completed (27 December 2026) |
| A04  | Spring Data Redis integration (`spring-boot-starter-data-redis`, env-based config, `StringRedisTemplate` integration test, docs) | Completed (27 December 2026) |
| B01  | Secure OTP generation (`OtpGenerator` with reusable `SecureRandom`, locale-independent 6-digit formatting, unit tests) | Completed (27 December 2026) |
| B02  | OTP HMAC-SHA256 protection (`OtpHasher`, `OTP_HMAC_SECRET` startup validation, constant-time verify, unit tests, docs) | Completed (27 December 2026) |
| B03  | Next task | Pending |

## Milestones

- **Milestone A (A01–A04):** Completed (27 December 2026)

## A01 Verification Evidence (27 December 2026)

- Java 21.0.12
- Spring Boot 4.1.2
- Maven 3.9.16 via Maven Wrapper
- `./mvnw test`: `BUILD SUCCESS`
- Tests: 1 passed, 0 failures, 0 errors, 0 skipped
- Health endpoint: HTTP 200, status `UP`
- `.gitignore` and `.env.example` reviewed
- Non-blocking Mockito dynamic agent warning deferred

## A02 Verification Evidence (27 December 2026)

- Redis 8.12.2 running in Docker
- Container healthy
- Port bound to `127.0.0.1:6379`
- `redis-cli PING` returned `PONG`
- Runtime `CONFIG GET` confirmed `appendonly=no` and `save=""`
- No unresolved implementation issues

## A03 Verification Evidence (27 December 2026)

- `SET`, `GET`, `EX`, `TTL`, `HSET`, `HGETALL`, `EXPIRE`, `INCR` and `NX` worked successfully
- All four temporary lab keys were deleted

## A04 Verification Evidence (27 December 2026)

- Maven `clean test`: `BUILD SUCCESS`
- 2 tests passed, 0 failures, 0 errors, 0 skipped
- Redis integration test reviewed
- Write, read, TTL, expiration, deletion and cleanup verified
- Existing Mockito and Netty warnings remain deferred

## B01 Verification Evidence (27 December 2026)

- `OtpGenerator` Spring component using a reusable `java.security.SecureRandom` instance
- Generates uniformly distributed 6-digit OTPs (`000000`–`999999`) with `Locale.ROOT` formatting and no OTP logging
- Complete backend `./mvnw test`: `BUILD SUCCESS`
- Tests: 4 passed (`VerificationServiceApplicationTests`, 2× `OtpGeneratorTest`, `RedisIntegrationTests`), 0 failures, 0 errors, 0 skipped

## B02 Verification Evidence (27 December 2026)

- `OtpHasher` Spring component using `HmacSHA256` with fresh `Mac` per call for thread safety
- Reads Base64 `OTP_HMAC_SECRET` (min 32 decoded bytes) via `verification.otp.hmac-secret` with no insecure default; fails startup if missing, malformed, or too short
- Length-prefixed UTF-8 encoding binding `verificationId` and `otp`; Base64-encoded digest output; constant-time `MessageDigest.isEqual` verification; no logging of OTPs, secrets, or digests
- Complete backend `./mvnw test`: `BUILD SUCCESS`
- Tests: 13 passed (`VerificationServiceApplicationTests`, 2× `OtpGeneratorTest`, 9× `OtpHasherTest`, `RedisIntegrationTests`), 0 failures, 0 errors, 0 skipped
