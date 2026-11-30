# AI working journal

## Planning
- Asked AI to break down the brief: modules, REST vs Kafka, data model, build order.
- Chose a modular monolith over microservices because of the time limit.

## Setup
- Asked AI for docker-compose (MySQL, Kafka, Kafka UI) and application config.
- Changed: Spring Boot 4 uses Jackson 3, so `tools.jackson` imports instead of `com.fasterxml`.
- Changed: Java 26 to 21 (Lombok issues). MySQL port to 3307 (local MySQL on 3306).
- Overrode: AI suggested Flyway, I used `ddl-auto: update` to save time.

## Error handling
- Asked for a global exception handler. Kept ProblemDetail format.

## Security
- Asked for JWT filter and security config.
- Challenged: my old projects used UserDetails + DB lookup per request. Chose principal from JWT claims instead (no DB call).
- Asked why no AuthenticationManager. Not needed, password checked with BCrypt in AuthService.

## Login
- Same 401 for wrong email or password.

## Domain model
- Status rules in ClaimStatus.canMoveTo with unit tests.
- Overrode: no count()+1 for claim numbers (duplicates). MySQL has no sequences, used an AUTO_INCREMENT table.
- IntelliJ 2024.3 couldn't run JUnit 6 tests, ran with ./mvnw test.

## Submit claim
- Asked for submit with idempotency key and outbox.
- Changed: used mapper + setters instead of a factory method on the entity.
- Fixed wrong import (java.awt.print.Pageable).

## Officer actions
- Asked for assign, request info, settle, reject.
- Checked: one changeStatus() gate, only assigned officer can decide, 404 for other team's claims, @Version for concurrent pick up.

## Outbox publisher + DLT
- Publisher waits for Kafka ack before marking sent.
- Retry 3 times then dead-letter topic.

## Notifications
- Challenged: duplicate check keyed only on event id. Changed to consumer name + event id.

## Reporting
- Reporting reads through ClaimQueryService, not the claims repository.

## WebSocket
- Signal pushed after notifications are saved, data still comes from REST.
- JWT checked on connect, users only subscribe to their own channels.
