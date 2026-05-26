# api-gateway — Dino

API Gateway — sole orchestrator for all DinoInsure services.

## Responsibilities
- Validate JWTs via auth-service gRPC on every request
- Orchestrate policy upload flow (document → policy → notification)
- Serve SSE streaming chat (fetch policies → chat-service → SSE events)
- Issue JWTs on Google OAuth login

## Tech Stack
- Java 21 / Spring Boot 3.2
- REST (port 8080)
- gRPC clients to: auth, document, policy, chat
- Kafka producer to: notification.*

## REST API

| Method | Path | Description |
|--------|------|-------------|
| POST | /auth/google | Google OAuth login |
| POST | /policies/upload | Upload and extract policy PDF |
| GET | /policies | Get all user policies |
| GET | /policies/{id} | Get single policy |
| PUT | /policies/{id} | Update policy |
| DELETE | /policies/{id} | Delete policy |
| POST | /chat/message | SSE streaming chat |

## Environment Variables

| Variable | Required | Description |
|----------|----------|-------------|
| JWT_SECRET | yes | HMAC-SHA256 signing key |
| GOOGLE_CLIENT_ID | yes | Google OAuth client ID |
| KAFKA_BOOTSTRAP_SERVERS | yes | Kafka broker address |
| AUTH_SERVICE_GRPC | no | auth-service gRPC address |
| DOCUMENT_SERVICE_GRPC | no | document-service gRPC address |
| POLICY_SERVICE_GRPC | no | policy-service gRPC address |
| CHAT_SERVICE_GRPC | no | chat-service gRPC address |

## Health Check

`GET http://localhost:8080/actuator/health`
