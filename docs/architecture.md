# DinoInsure — Architecture

## Overview

DinoInsure is a microservices-based insurance wallet for the Moroccan market. The architecture follows a strict gateway-orchestrator pattern.

```
Expo Mobile
     ↕ REST / SSE
API Gateway (Spring Boot) ← ONLY orchestrator
     ↓ gRPC            ↓ gRPC         ↓ gRPC         ↓ gRPC        ↓ Kafka
auth-service    document-service  policy-service   chat-service   notification-service
(Spring Boot)    (FastAPI)        (Spring Boot)    (FastAPI)      (Spring Boot — Kafka consumer ONLY)
```

## Services

| Service | Tech | Port HTTP | Port gRPC | DB |
|---------|------|-----------|-----------|----|
| gateway | Spring Boot 3.2 | 8080 | — | — |
| auth | Spring Boot 3.2 | 8081 | 9081 | postgres-auth |
| policy | Spring Boot 3.2 | 8082 | 9082 | postgres-policy |
| notification | Spring Boot 3.2 | 8083 | — | — |
| document | FastAPI 0.109 | 8086 | 9086 | — |
| chat | FastAPI 0.109 | 8087 | 9087 | — |

## Key Design Decisions

1. Gateway is the sole orchestrator — no service-to-service calls
2. All inter-service communication is gRPC
3. notification-service is Kafka consumer only — no gRPC server
4. Kafka is used only for fire-and-forget events (notifications)
5. S3/MinIO stores anonymized PDFs — personal data never stored in DB
6. Redis stores conversation history in chat-service (TTL 24h)

## Data Flow — Policy Upload

```
Mobile → POST /policies/upload (multipart)
       → gateway validates JWT via auth-service gRPC
       → gateway calls document-service gRPC ExtractDocument
       → document-service: extract PDF → anonymize PII → upload to S3 → call Claude API
       → document-service returns ExtractedPolicyData
       → gateway calls policy-service gRPC CreatePolicy
       → gateway publishes to Kafka notification.push (fire-and-forget)
       → gateway returns 201 PolicyRestResponse
```
