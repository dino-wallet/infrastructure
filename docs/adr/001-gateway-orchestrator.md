# ADR 001 — Gateway as Sole Orchestrator

## Status
Accepted

## Context
DinoInsure requires several services to collaborate on each user request (e.g., upload requires document extraction, policy creation, and push notification). We need to decide where to put the orchestration logic.

## Decision
The API gateway is the single orchestrator. Services never call each other — they expose gRPC endpoints and wait to be called by the gateway.

## Consequences
- Services are fully decoupled and independently deployable
- All cross-service logic lives in one place (gateway controllers)
- The gateway becomes a critical path — must be highly available
- Testing cross-service flows means testing the gateway
