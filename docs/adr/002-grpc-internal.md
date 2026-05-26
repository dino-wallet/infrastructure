# ADR 002 — gRPC for Internal Communication

## Status
Accepted

## Context
Services need to communicate. Options: REST, gRPC, message queue.

## Decision
All internal service-to-service communication uses gRPC. Proto definitions live in a shared `proto` repo submoduled into each service.

## Consequences
- Strongly typed contracts — breaking changes caught at compile time
- Generated client/server code eliminates boilerplate
- Efficient binary serialization
- Requires buf CLI and proto repo discipline
- Harder to debug than REST (no curl without grpcurl)
