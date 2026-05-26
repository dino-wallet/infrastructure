# notification-service — Dino

Kafka consumer — delivers push notifications, emails, and SMS. No gRPC server, no REST API.

## Responsibilities
- Consume Kafka topics: notification.push, notification.otp, notification.email, notification.sms
- Send Expo push notifications to mobile users
- Send transactional emails via Resend
- Send SMS via Twilio

## Tech Stack
- Java 21 / Spring Boot 3.2
- Kafka consumer only (NO gRPC server)

## Kafka Topics

| Topic | Payload | Handler |
|-------|---------|---------|
| notification.push | {userId, title, body, data} | Expo Push API |
| notification.otp | {phone, otpCode, expiresAt} | SMS (Twilio) |
| notification.email | {to, subject, template, vars} | Resend |
| notification.sms | {phone, message} | SMS (Twilio) |

## Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| KAFKA_BOOTSTRAP_SERVERS | yes | localhost:9092 | Kafka broker |
| EXPO_ACCESS_TOKEN | yes | — | Expo push access token |
| RESEND_API_KEY | yes | — | Resend API key |
| TWILIO_SID | yes | — | Twilio account SID |
| TWILIO_AUTH_TOKEN | yes | — | Twilio auth token |

## Testing

```bash
./mvnw test
```

## Health Check

`GET http://localhost:8083/actuator/health`
