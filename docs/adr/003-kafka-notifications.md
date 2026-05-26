# ADR 003 — Kafka for Notifications (Fire-and-Forget)

## Status
Accepted

## Context
Notifications (push, email, SMS) are side effects of main flows. They should not block the response and can tolerate eventual delivery.

## Decision
The gateway publishes notification events to Kafka topics. The notification-service is a Kafka consumer only — no gRPC server, no REST endpoint. This service has no database; it reads from Kafka and calls external APIs (Expo, Resend, Twilio).

## Consequences
- Main flows are not blocked by notification delivery
- Notifications can be replayed on failure
- notification-service is completely decoupled from the rest of the system
- No gRPC server means simpler deployment (no port 9090 needed)
- Kafka adds operational complexity — must be running for notifications to work
