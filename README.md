# Mortgage Backend (skeleton)

## What this repo contains
- A Spring Boot 3 + Java 17 skeleton for the Mortgage Applications microservice.
- Feature-structured layout under `backend/src/...`
- Flyway migrations in `backend/src/main/resources/db/migration`
- Docker multi-stage Dockerfile and `infra/docker-compose.yml` for local testing (Postgres + Kafka + Zookeeper + Kafka UI)
- openapi.yaml and a minimal Postman collection.

## Quick start (local)
1. Start infra:
   ```bash
   docker compose -f infra/docker-compose.yml up -d
   ```
2. Build & run (in /mnt/data/mortgage-backend-skeleton/backend):
   ```bash
   mvn -f pom.xml spring-boot:run
   ```

## Notes / next steps
- Add JWT validation, RBAC filters (ROLE_APPLICANT, ROLE_OFFICER).
- Implement search/listing, pagination, presigned URL flow, OpenTelemetry.
- Add Testcontainers integration tests and GitHub Actions CI pipeline.

