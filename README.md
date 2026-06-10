# FirstClub Membership Program Backend

Production-oriented Java 21 / Spring Boot 3 backend for configurable e-commerce memberships. It supports membership plans, tiers, benefits, subscriptions, user metrics, tier evaluation, JWT security, Flyway migrations, observability, Docker, Swagger, Postman, and focused tests.

## Folder Structure

```text
src/main/java/com/firstclub/membership
  domain          DDD entities, value objects, rules, lifecycle states, benefit and discount strategies
  application     DTOs, mappers, use-case services, evaluation flow, idempotency
  infrastructure  JPA repositories, security, bootstrap, observability, OpenAPI
  presentation    REST controllers
  shared          API envelope and exception handling
src/main/resources
  db/migration    Flyway PostgreSQL schema and seed data
src/test/java     Unit, web, repository, concurrency, and Testcontainers tests
postman           Postman collection
```

## Architecture Diagram

```mermaid
flowchart LR
  Client --> Controllers
  Controllers --> App[Application Services]
  App --> Domain[Domain Model and Services]
  App --> Repos[JPA Repositories]
  Repos --> DB[(PostgreSQL)]
  Controllers --> Security[JWT Security]
  App --> Events[Domain Events]
  Controllers --> Obs[Correlation IDs and Request Logs]
```

## Database ER Diagram

```mermaid
erDiagram
  users ||--o{ user_roles : has
  roles ||--o{ user_roles : assigned
  roles ||--o{ role_permissions : grants
  permissions ||--o{ role_permissions : included
  users ||--o{ subscriptions : owns
  membership_plans ||--o{ subscriptions : selected
  membership_tiers ||--o{ subscriptions : current
  membership_tiers ||--o{ tier_rules : configures
  membership_tiers ||--o{ tier_benefits : has
  benefits ||--o{ tier_benefits : assigned
  subscriptions ||--o{ membership_history : records
  users ||--|| user_metrics : measured
  users ||--o{ membership_history : audits
```

## DDD Design

Entities include `User`, `MembershipPlan`, `MembershipTier`, `Subscription`, `Benefit`, `TierBenefit`, `TierRule`, `MembershipHistory`, and `UserMetrics`. Value objects include `Money`, `MembershipPeriod`, and `Discount`.

The `Subscription` aggregate owns lifecycle state and membership period changes. Tier eligibility stays outside the aggregate because it is policy-driven and configurable through `tier_rules`. History is append-only audit data written in the same transaction as the membership mutation.

## API Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui.html
```

Main API groups:

- `POST /api/v1/auth/register`, `POST /api/v1/auth/login`
- `GET/POST/PUT/PATCH /api/v1/plans`
- `GET/POST/PUT/PATCH /api/v1/tiers`
- `POST/PUT/PATCH /api/v1/benefits`, assignment and removal endpoints
- `POST /api/v1/memberships/subscribe|upgrade|downgrade|renew|cancel`
- `GET /api/v1/memberships/current|history`
- `PUT/GET /api/v1/users/{userId}/metrics`
- `POST /api/v1/users/{userId}/metrics/evaluate`
- `POST /api/v1/discounts/preview`

All responses use:

```json
{
  "success": true,
  "message": "Operation completed",
  "data": {}
}
```

## Security Flow

JWT authentication is implemented with Spring Security. `USER` can view plans/tiers and manage their own membership. `ADMIN` can manage plans, tiers, benefits, rules, and tier evaluation. A local bootstrap admin is created by default:

```text
email: admin@firstclub.local
password: Admin@12345!
```

Set `BOOTSTRAP_ENABLED=false` in production and manage admin users through your identity lifecycle.

## Tier Evaluation Flow

Tier rules are stored in `tier_rules`, not hardcoded. The `RuleEvaluationEngine` builds `Specification<UserMetrics>` objects per rule and evaluates active tiers from highest level to lowest. Supported criteria include orders, monthly spend, cohort, region, loyalty points, purchase categories, and membership age.

## Concurrency Strategy

Subscriptions carry `@Version` for optimistic locking. Tier mutation loads the active subscription using `OPTIMISTIC_FORCE_INCREMENT`, so simultaneous upgrades operate on the same version and only one commit wins. Idempotency is supported through `Idempotency-Key` and persisted in `idempotency_records`.

## Setup Instructions

Prerequisites:

- Java 21
- Maven 3.9+
- PostgreSQL 16, or Docker

Run locally:

```bash
mvn clean install
mvn spring-boot:run
```

Run with Docker:

```bash
docker-compose up --build
```

Health check:

```text
GET http://localhost:8080/actuator/health
```

## Configuration

Key environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/firstclub_membership
DB_USERNAME=firstclub
DB_PASSWORD=firstclub
JWT_SECRET=firstclub-membership-super-secret-key-change-me-64-bytes-minimum
JWT_ISSUER=firstclub-membership
JWT_EXPIRATION_MINUTES=120
```

## Tests

The test suite includes unit tests, service tests, controller tests, repository concurrency tests, and a Testcontainers PostgreSQL migration test that skips when Docker is unavailable.

```bash
mvn test
```

## Assumptions

- Payment authorization is outside this service; subscription creation assumes payment succeeded.
- User identity is local JWT for this assignment; it can be replaced with OAuth/OIDC.
- Tier evaluation uses AND semantics across active rules for a tier.
- `configurationJson` is stored as text for simple portability while preserving JSON payloads.

## Future Enhancements

- Publish domain events to Kafka for CRM, notifications, and analytics.
- Add payment provider integration and invoice records.
- Add admin audit reports and approval workflows for benefit changes.
- Cache active plan/tier configuration with event-based invalidation.
- Add scheduled expiry jobs and outbox-pattern event delivery.

## System Design Explanation

The abstractions are intentionally small. Entities own invariants that are always true, while application services orchestrate transactions, security context, idempotency, repositories, history, and event publication. Benefit and discount logic use factories plus strategies so new processors are additive. The subscription state pattern keeps lifecycle rules local to status handlers. The evaluation template method fixes the flow while letting rule loading, matching, and application remain separately testable.

The main transaction boundaries are subscription mutations, metric updates, and tier evaluation. Each membership mutation updates the subscription and inserts history atomically. Scalability comes from indexed user/status lookups, configuration-driven rules, stateless JWT auth, and clean extension points for asynchronous events, caching, and read models.
