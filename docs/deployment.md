# Deployment Guide

## Branch Strategy

```
main (prod) ← PR from stage only, manual approval required
  └── stage ← PR from dev only, CI green required
        └── dev ← all feature work
```

## Stage Deployment

Triggered automatically on merge to `stage` branch:
1. Integration tests run against real services
2. Docker images built and pushed to GHCR
3. SSH deploy to k3s stage cluster via `kubectl apply -k k8s/overlays/stage`

## Production Deployment

Triggered on merge to `main`:
1. Smoke tests run against stage cluster
2. Docker images tagged with VERSION file content
3. Manual approval required (GitHub environment protection)
4. SSH deploy to k3s prod cluster

## Required GitHub Secrets

```
STAGE_HOST, STAGE_USER, STAGE_SSH_KEY
PROD_HOST, PROD_USER, PROD_SSH_KEY
STAGE_API_URL, STAGE_TEST_TOKEN
ANTHROPIC_API_KEY
JWT_SECRET
GOOGLE_CLIENT_ID
DATABASE_URL_AUTH, DATABASE_URL_POLICY
REDIS_URL
KAFKA_BOOTSTRAP_SERVERS
S3_ENDPOINT, S3_ACCESS_KEY, S3_SECRET_KEY
EXPO_ACCESS_TOKEN
RESEND_API_KEY
TWILIO_SID, TWILIO_AUTH_TOKEN
SLACK_WEBHOOK
```
