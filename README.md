# Mortgage Backend Service

[![CI/CD Pipeline](https://github.com/your-username/mortgage-backend-skeleton/actions/workflows/ci.yml/badge.svg)](https://github.com/your-username/mortgage-backend-skeleton/actions/workflows/ci.yml)
[![codecov](https://codecov.io/gh/your-username/mortgage-backend-skeleton/branch/main/graph/badge.svg)](https://codecov.io/gh/your-username/mortgage-backend-skeleton)

A feature-based microservice for mortgage application processing, built with Spring Boot 3 and organized by domain-driven design principles.

## 🏗️ Architecture

```
backend/src/main/java/com/example/mortgage/
├── MortgageApplication.java
├── users/          # User management domain
├── applications/   # Mortgage applications domain
├── documents/      # Document management domain
├── decisions/      # Decision workflow domain
└── shared/         # Cross-cutting concerns
    ├── common/enums/
    ├── config/
    ├── security/
    ├── event/
    └── exception/
```

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Docker & Docker Compose
- Maven 3.8+

### One-Command Setup

```bash
docker-compose -f infra/docker-compose.yml up -d
```

This starts:

- **PostgreSQL** (port 5432)
- **Kafka + Zookeeper** (port 9092)
- **Kafka UI** (http://localhost:8080)

Then run the application:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## 📋 API Documentation

### Core Endpoints

| Method | Endpoint                             | Description           | Roles                          |
| ------ | ------------------------------------ | --------------------- | ------------------------------ |
| POST   | `/api/v1/applications`               | Create application    | APPLICANT                      |
| GET    | `/api/v1/applications/{id}`          | Get application by ID | APPLICANT (own), OFFICER (all) |
| GET    | `/api/v1/applications`               | List applications     | OFFICER                        |
| GET    | `/api/v1/applications/my`            | Get my applications   | APPLICANT                      |
| PATCH  | `/api/v1/applications/{id}/decision` | Make decision         | OFFICER                        |

Access API documentation at: http://localhost:8080/swagger-ui.html
