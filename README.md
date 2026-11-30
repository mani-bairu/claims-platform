# Claims platform

Backend for motor and property insurance claims.

- Claimant submits a claim, tracks it, replies when more info is asked
- Officer picks up claims from the team queue, asks for info, settles or rejects
- Manager sees outstanding exposure and team workload

Tech: Java 21, Spring Boot 4, MySQL, Kafka, WebSocket, JWT

## Run

Need Docker and Java 21.

```
docker compose up -d
./mvnw spring-boot:run
```

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Kafka UI: http://localhost:8090

MySQL runs on port 3307. Tables get created on startup, and demo users and policies are added the first time.

## Tests

Unit tests (no database or Kafka needed):

```
./mvnw test -Dtest='ClaimStatusTest,ClaimServiceTest,NotificationServiceTest'
```

- ClaimStatusTest - allowed and blocked status moves
- ClaimServiceTest - submit, idempotency key, policy check, assign, settle/reject rules
- NotificationServiceTest - notifications created once, duplicates skipped

I also tested the full flow manually in Postman (submit, pick up, request info, respond, settle, and the error cases).

## Users

Password for all: `password123`

- ali@demo.com - claimant (policies MOT-1001, PRO-2001, MOT-1999 is expired)
- siti@demo.com - officer, motor-team
- raj@demo.com - officer, motor-team
- mei@demo.com - officer, property-team
- tan@demo.com - manager

## Endpoints

Login with `POST /api/auth/login` and use the token as `Authorization: Bearer <token>`.

Claimant
- `POST /api/claimant/claims` (needs `Idempotency-Key` header)
- `GET /api/claimant/claims`
- `GET /api/claimant/claims/{id}`
- `POST /api/claimant/claims/{id}/respond`

Officer / manager
- `GET /api/staff/claims/queue` (manager adds `?teamId=`)
- `GET /api/staff/claims/mine`
- `GET /api/staff/claims/{id}`
- `POST /api/staff/claims/{id}/assign`
- `POST /api/staff/claims/{id}/request-info`
- `POST /api/staff/claims/{id}/settle`
- `POST /api/staff/claims/{id}/reject`

Manager
- `GET /api/staff/reports/exposure`
- `GET /api/staff/reports/workload`

Everyone
- `GET /api/notifications`
- `PATCH /api/notifications/{id}/read`

## Claim status

SUBMITTED -> UNDER_REVIEW -> SETTLED or REJECTED

UNDER_REVIEW can go to INFO_REQUESTED and back. SETTLED and REJECTED are final, anything else gives 409.

## How it works

One Spring Boot app with modules: auth, policy, claims, notifications, reporting and shared.

REST is used when the user is waiting for a response. Kafka is used for things that happen after a change (notifications, reports).

When a claim changes:
1. Claim, history row and outbox row are saved in one transaction
2. Outbox publisher sends unsent rows to the `claim-events` topic every 500 ms (key is claim id)
3. Notification consumer saves notifications (skips duplicates) and pushes a WebSocket message
4. Reporting consumer recalculates exposure and pushes a WebSocket message
5. Failed messages are retried 3 times, then go to `claim-events.DLT`

WebSocket is at `ws://localhost:8080/ws` (STOMP, JWT in the connect header). Channels are `/topic/user/{id}`, `/topic/team/{teamId}` and `/topic/dashboard`. The message only says something changed, the screen should reload from REST.

## Decisions

- Modular monolith, not microservices, because of time. Modules can be split later.
- Outbox table so events are not lost if Kafka is down.
- Duplicate check in the notification consumer since the outbox can send the same event twice.
- @Version on claims so two officers can't pick up the same claim.
- Idempotency key on submit so double clicks don't create two claims.
- Claim number from an auto increment table because MySQL has no sequences.

## Shortcuts

- `ddl-auto: update` instead of Flyway
- Exposure is a SUM query, no summary table
- In-memory WebSocket broker (single instance only)
- In-app notifications only, no email
- Dev JWT secret in config

## Not done

- Frontend
- Document upload
- Backend in docker compose
- Integration tests with real MySQL and Kafka (only unit tests for now)

## Next steps

- Flyway, Testcontainers tests, Angular app
- Split notifications and reporting into services
- Debezium for the outbox, Redis/RabbitMQ for WebSocket
