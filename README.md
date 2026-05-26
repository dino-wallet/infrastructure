# infrastructure — DinoInsure

Backend monorepo for DinoInsure — all microservices.

## Services

| Service | Tech | Description |
|---------|------|-------------|
| gateway | Spring Boot 3.2 | API gateway — sole orchestrator |
| auth | Spring Boot 3.2 | Authentication — Google OAuth + JWT |
| policy | Spring Boot 3.2 | Policy CRUD — stores extracted contract data |
| notification | Spring Boot 3.2 | Kafka consumer — push/email/SMS delivery |
| document | FastAPI 3.12 | PDF extraction + Claude AI + PII anonymization |
| chat | FastAPI 3.12 | RAG + Claude streaming chat assistant |

## Quick Start

```bash
# Start infrastructure (postgres, redis, kafka, minio)
make up

# Run unit tests
make test-unit

# Run integration tests
make test-integration

# Lint all services
make lint

# Regenerate proto stubs
make proto
```

## Architecture

See [docs/architecture.md](docs/architecture.md).

## Local Setup

See [docs/local-setup.md](docs/local-setup.md).

## Deployment

See [docs/deployment.md](docs/deployment.md).
