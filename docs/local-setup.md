# Local Development Setup

## Prerequisites

- Docker Desktop
- Java 21 (Temurin)
- Python 3.12
- Node.js 20 + npm
- Expo CLI (`npm install -g expo-cli`)
- Buf CLI (`brew install bufbuild/buf/buf`)

## Start Infrastructure

```bash
make up
```

This starts: postgres-auth, postgres-policy, redis, kafka, zookeeper, minio.

## Start Services

```bash
# auth-service
cd services/auth && ./mvnw spring-boot:run -Dspring.profiles.active=dev

# policy-service
cd services/policy && ./mvnw spring-boot:run -Dspring.profiles.active=dev

# document-service
cd services/document && uvicorn main:app --reload --port 8086

# chat-service
cd services/chat && uvicorn main:app --reload --port 8087

# notification-service
cd services/notification && ./mvnw spring-boot:run -Dspring.profiles.active=dev

# gateway
cd services/gateway && ./mvnw spring-boot:run -Dspring.profiles.active=dev
```

## Environment Variables (dev)

Copy `.env.example` to `.env` in each Python service directory. Java services use `application-dev.yml`.

Required secrets for dev:
- `ANTHROPIC_API_KEY` — get from console.anthropic.com
- `GOOGLE_CLIENT_ID` — get from Google Cloud Console

## Run Tests

```bash
make test-unit
```
