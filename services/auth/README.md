# auth-service — Dino

Authentication service — Google OAuth token validation + JWT issuance.

## Responsibilities
- Validate Google OAuth ID tokens and create/update users
- Validate JWT tokens issued by the gateway
- Store user profiles (email, name, picture, preferred language, Expo push token)

## Tech Stack
- Java 21 / Spring Boot 3.2
- PostgreSQL 16
- gRPC (port 9081)

## gRPC API

| RPC | Request | Response | Description |
|-----|---------|----------|-------------|
| ValidateToken | ValidateTokenRequestGrpc | ValidateTokenResponseGrpc | Validates a JWT token |
| GetUser | GetUserRequestGrpc | UserResponseGrpc | Fetches user by ID |
| CreateOrUpdateUser | CreateOrUpdateUserRequestGrpc | UserResponseGrpc | Upsert user from Google OAuth |

## Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| DATABASE_URL | yes | — | PostgreSQL JDBC URL |
| DATABASE_USER | yes | — | PostgreSQL user |
| DATABASE_PASSWORD | yes | — | PostgreSQL password |
| JWT_SECRET | yes | — | HMAC-SHA256 key (min 256 bits) |
| GRPC_PORT | no | 9081 | gRPC server port |

## Local Development

```bash
docker compose up -d postgres-auth
./mvnw spring-boot:run -Dspring.profiles.active=dev
```

## Testing

```bash
./mvnw test
./mvnw verify -P integration-test
```

## Health Check

`GET http://localhost:8081/actuator/health`
