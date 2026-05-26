# policy-service — Dino

Policy CRUD service — stores and manages user insurance policies.

## Responsibilities
- Create, read, update, delete insurance policies
- Store extracted contract data (coverages, exclusions, dates, premiums)

## Tech Stack
- Java 21 / Spring Boot 3.2
- PostgreSQL 16
- gRPC (port 9082)

## gRPC API

| RPC | Request | Response | Description |
|-----|---------|----------|-------------|
| CreatePolicy | CreatePolicyRequestGrpc | PolicyResponseGrpc | Create new policy |
| UpdatePolicy | UpdatePolicyRequestGrpc | PolicyResponseGrpc | Update policy fields |
| GetPolicy | GetPolicyRequestGrpc | PolicyResponseGrpc | Get policy by ID |
| GetUserPolicies | GetUserPoliciesRequestGrpc | GetUserPoliciesResponseGrpc | Get all policies for user |
| DeletePolicy | DeletePolicyRequestGrpc | DeletePolicyResponseGrpc | Delete policy |

## Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| DATABASE_URL | yes | — | PostgreSQL JDBC URL |
| DATABASE_USER | yes | — | PostgreSQL user |
| DATABASE_PASSWORD | yes | — | PostgreSQL password |
| GRPC_PORT | no | 9082 | gRPC server port |

## Local Development

```bash
docker compose up -d postgres-policy
./mvnw spring-boot:run -Dspring.profiles.active=dev
```

## Testing

```bash
./mvnw test
./mvnw verify -P integration-test
```

## Health Check

`GET http://localhost:8082/actuator/health`
