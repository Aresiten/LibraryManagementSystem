# Library Management System - Microservices Documentation

## 1. Project Overview

The Library Management System is a Java Spring Boot microservices application converted from an older monolithic project. The system manages books, members, loans, users, notifications, data exports, and a browser-based frontend.

The application is implemented as a Maven multi-module project and is intended to run as a full Docker Compose stack. Each main business capability is separated into an independent microservice, with its own responsibilities and, where applicable, its own database.

The current system includes:

- Book management.
- Member management.
- Loan issuing and returning.
- User registration, login, password change, and user deletion.
- Notification service using RabbitMQ events.
- Export service for JSON, XML, and CSV formats.
- API Gateway for centralized backend routing.
- Eureka Registry for service discovery.
- Frontend service with browser UI.
- English/Romanian dynamic language switching.
- Controlled backend error handling with structured error responses.
- Client-side error display instead of frontend crashes.
- Docker Compose full-stack execution.
- MySQL database initialization scripts.
- Memory-limited Docker configuration for laptop-friendly execution.

---

## 2. Documentation Diagrams

All diagrams used in this documentation are stored in the `assets/` folder. Each diagram has:

- a PlantUML source file: `assets/<diagram-name>.puml`
- a rendered image used by the Markdown documentation: `assets/<diagram-name>.svg`

To regenerate diagrams locally, install PlantUML and run:

```bash
plantuml -tsvg assets/*.puml
```

The documentation references the rendered SVG files so the diagrams are visible in Markdown viewers and Git hosting platforms.

---

## 3. Technology Stack

| Area | Technology |
|---|---|
| Language | Java 11 |
| Framework | Spring Boot 2.7.x |
| Build Tool | Maven multi-module project |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Database | MySQL 8.0 |
| Messaging | RabbitMQ 3.12 Management |
| ORM | Spring Data JPA / Hibernate |
| Frontend | Spring Boot static frontend: HTML, CSS, JavaScript |
| Containerization | Docker and Docker Compose |
| Serialization | Jackson JSON, Jackson XML, Jackson CSV |
| Validation | Bean Validation / Hibernate Validator |
| Password Hashing | BCrypt |
| Error Handling | Global exception handlers and structured error DTOs |
| UI Localization | JavaScript-based English/Romanian translations |

---

## 4. High-Level Architecture

![Architecture Overview](assets/architecture_overview.svg)

PlantUML source: [`assets/architecture_overview.puml`](assets/architecture_overview.puml)

The frontend is exposed on port `3000`. The API Gateway is exposed on port `8080`. Backend services are available individually for debugging, but the normal access path is through the frontend and gateway.

The main runtime flow is:

```text
Browser -> frontend-service -> api-gateway -> target backend service -> service database
```

Eureka provides discovery between services, and RabbitMQ provides asynchronous event messaging.

---

## 5. Maven Module Structure

The root `pom.xml` defines the application as a multi-module Maven project.

```text
library-microservices
├── library-common
├── service-registry
├── api-gateway
├── book-service
├── loan-service
├── member-service
├── user-service
├── notification-service
├── export-service
└── frontend-service
```

### 5.1 Module Responsibilities

| Module | Purpose |
|---|---|
| `library-common` | Shared DTOs, domain events, and common error response classes |
| `service-registry` | Eureka server used for service discovery |
| `api-gateway` | Main backend entry point; routes `/api/**` requests to microservices |
| `book-service` | CRUD operations for books and copy availability updates |
| `loan-service` | Issues and returns loans; communicates with book-service |
| `member-service` | CRUD operations for library members |
| `user-service` | User registration, login, listing, deletion, password change |
| `notification-service` | Consumes RabbitMQ events and exposes email notification endpoint |
| `export-service` | Exports books, loans, and members in JSON, XML, or CSV formats |
| `frontend-service` | Browser UI and proxy to API Gateway |

---

## 6. Docker Deployment Architecture

![Docker Deployment](assets/docker_deployment.svg)

PlantUML source: [`assets/docker_deployment.puml`](assets/docker_deployment.puml)

The Docker Compose stack starts infrastructure containers and Spring Boot service containers. The Java services are built as executable Spring Boot JARs and then run in Java 11 runtime containers.

The Docker Compose setup includes memory limits and JVM options to reduce laptop resource usage.

---

## 7. Service Ports

| Component | Container Name | Internal Port | Host Port |
|---|---:|---:|---:|
| Frontend Service | `frontend-service-app` | 8090 | 3000 |
| API Gateway | `api-gateway-service` | 8080 | 8080 |
| Eureka Registry | `service-registry` | 8761 | 8761 |
| Book Service | `book-service-app` | 8081 | 8081 |
| Loan Service | `loan-service-app` | 8082 | 8082 |
| Member Service | `member-service-app` | 8083 | 8083 |
| User Service | `user-service-app` | 8084 | 8084 |
| Notification Service | `notification-service-app` | 8085 | 8085 |
| Export Service | `export-service-app` | 8086 | 8086 |
| RabbitMQ AMQP | `rabbitmq-broker` | 5672 | 5673 |
| RabbitMQ UI | `rabbitmq-broker` | 15672 | 15673 |
| Book MySQL | `mysql-book-db` | 3306 | 3310 |
| Loan MySQL | `mysql-loan-db` | 3306 | 3311 |
| Member MySQL | `mysql-member-db` | 3306 | 3312 |
| User MySQL | `mysql-user-db` | 3306 | 3313 |

---

## 8. Service Discovery with Eureka

![Eureka Registry](assets/eureka_registry.svg)

PlantUML source: [`assets/eureka_registry.puml`](assets/eureka_registry.puml)

The service registry is implemented using Netflix Eureka. It acts as a central discovery server where each microservice registers itself at startup. The API Gateway and other services can then locate services by logical name instead of hardcoded addresses.

Inside Docker, services use this Eureka URL:

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://service-registry:8761/eureka
```

The Eureka dashboard is available at:

```text
http://localhost:8761
```

Services should appear in Eureka using their Spring application names, for example:

```text
BOOK-SERVICE
LOAN-SERVICE
MEMBER-SERVICE
USER-SERVICE
API-GATEWAY
FRONTEND-SERVICE
```

---

## 9. API Gateway

The API Gateway is the central backend entry point. It forwards requests to backend services based on URL paths.

Typical routes:

| Path | Target Service |
|---|---|
| `/api/books/**` | `book-service` |
| `/api/loans/**` | `loan-service` |
| `/api/members/**` | `member-service` |
| `/api/users/**` | `user-service` |
| `/api/auth/**` | `user-service` |
| `/api/notifications/**` | `notification-service` |
| `/api/exports/**` | `export-service` |

The frontend normally calls:

```text
http://localhost:3000/api/**
```

The frontend service proxies those requests internally to:

```text
http://api-gateway:8080
```

---

## 10. Database Design and Ownership

![Database Ownership](assets/database_ownership.svg)

PlantUML source: [`assets/database_ownership.puml`](assets/database_ownership.puml)

Each main data-owning service has its own MySQL database:

| Service | Database | Main Table |
|---|---|---|
| `book-service` | `library_book_db` | `books` |
| `loan-service` | `library_loan_db` | `loans` |
| `member-service` | `library_member_db` | `members` |
| `user-service` | `library_user_db` | `users` |

The microservices design avoids cross-database foreign keys. For example, `loan-service` stores `book_id` and `member_id`, but does not create foreign key constraints to the book or member databases. Consistency is handled at the service level.

---

## 11. Request Flow Example: Create Book

![Create Book Request Flow](assets/request_flow_create_book.svg)

PlantUML source: [`assets/request_flow_create_book.puml`](assets/request_flow_create_book.puml)

The create-book operation follows this flow:

1. User submits the create-book form in the frontend.
2. Browser sends `POST /api/books` to the frontend service.
3. Frontend service proxies the request to the API Gateway.
4. API Gateway routes the request to `book-service`.
5. `book-service` validates the input.
6. `book-service` saves the book in `library_book_db`.
7. `book-service` publishes a RabbitMQ event.
8. Response returns through the gateway and frontend.
9. UI displays success or error feedback.

---

## 12. Controlled Error Handling

![Error Handling Flow](assets/error_handling_flow.svg)

PlantUML source: [`assets/error_handling_flow.puml`](assets/error_handling_flow.puml)

The application handles errors in a controlled and user-friendly manner.

### 12.1 Backend Error Format

Backend services return errors in a consistent structured format:

```json
{
  "message": "Book not found",
  "errorCode": "NOT_FOUND",
  "timestamp": "2026-06-01T14:30:00"
}
```

The response contains:

| Field | Meaning |
|---|---|
| `message` | User-readable explanation |
| `errorCode` | Stable application-level error code |
| `timestamp` | Time when the error happened |

The backend avoids exposing internal implementation details such as stack traces, class names, SQL errors, or framework exceptions.

### 12.2 Typical Error Codes

| Error Code | Meaning |
|---|---|
| `VALIDATION_ERROR` | Request body or parameter is invalid |
| `NOT_FOUND` | Requested resource does not exist |
| `BUSINESS_ERROR` | Domain/business rule failed |
| `BAD_REQUEST` | Request is malformed or unsupported |
| `INTERNAL_ERROR` | Unexpected server-side error |

### 12.3 Client-Side Error Display

The frontend captures failed HTTP responses and displays a clear message in the UI. Failed requests should not crash the application.

Examples:

| Scenario | UI Behavior |
|---|---|
| Invalid form input | Show validation message |
| Resource not found | Show not-found message |
| Backend unavailable | Show connection/server error |
| Unexpected error | Show generic friendly message |

---

## 13. Frontend Internationalization

![Frontend i18n Flow](assets/i18n_frontend_flow.svg)

PlantUML source: [`assets/i18n_frontend_flow.puml`](assets/i18n_frontend_flow.puml)

The frontend supports two languages:

- English: `en`
- Romanian: `ro`

The UI language can be switched dynamically without restarting the application.

The implementation uses:

- a language selector in the frontend page;
- JavaScript translation dictionaries;
- elements marked with `data-i18n` attributes;
- `localStorage` to remember the selected language.

The expected frontend URL is:

```text
http://localhost:3000
```

If the language selector is not visible after changes, rebuild the frontend image without cache:

```bash
sudo docker compose stop frontend-service
sudo docker compose rm -f frontend-service
sudo docker compose build --no-cache frontend-service
sudo docker compose up -d frontend-service
```

Verify the packaged frontend contains the selector:

```bash
sudo docker cp frontend-service-app:/app/app.jar ./frontend-app.jar
unzip -p frontend-app.jar BOOT-INF/classes/static/index.html | grep languageSelect
```

---

## 14. Docker Commands

### 14.1 Start Full Application

```bash
sudo docker compose down --remove-orphans
sudo docker compose up --build -d
```

### 14.2 Check Running Containers

```bash
sudo docker compose ps
```

### 14.3 Follow Logs

```bash
sudo docker compose logs -f
```

### 14.4 Follow Logs for One Service

```bash
sudo docker compose logs -f book-service
```

### 14.5 Stop Everything

```bash
sudo docker compose down
```

### 14.6 Stop and Reset Database Data

Use this when you want MySQL initialization scripts to run again:

```bash
sudo docker compose down -v --remove-orphans
sudo docker compose up --build -d
```

### 14.7 Laptop-Friendly Startup

For a minimal book-management demo:

```bash
sudo docker compose up -d mysql-book rabbitmq service-registry api-gateway book-service frontend-service
```

For books and members:

```bash
sudo docker compose up -d mysql-book mysql-member rabbitmq service-registry api-gateway book-service member-service frontend-service
```

For books, members, and loans:

```bash
sudo docker compose up -d mysql-book mysql-member mysql-loan rabbitmq service-registry api-gateway book-service member-service loan-service frontend-service
```

---

## 15. Main URLs

| Purpose | URL |
|---|---|
| Frontend UI | `http://localhost:3000` |
| API Gateway | `http://localhost:8080` |
| Eureka Dashboard | `http://localhost:8761` |
| RabbitMQ Management UI | `http://localhost:15673` |
| Book Service Direct | `http://localhost:8081` |
| Loan Service Direct | `http://localhost:8082` |
| Member Service Direct | `http://localhost:8083` |
| User Service Direct | `http://localhost:8084` |
| Notification Service Direct | `http://localhost:8085` |
| Export Service Direct | `http://localhost:8086` |

RabbitMQ login:

```text
username: guest
password: guest
```

---

## 16. Testing with cURL

### 16.1 Create a Book

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "isbn": "9780132350884",
    "category": "Programming",
    "totalCopies": 5,
    "availableCopies": 5
  }'
```

### 16.2 List Books

```bash
curl -i http://localhost:8080/api/books
```

### 16.3 Delete a Book

Replace `1` with the actual book ID:

```bash
curl -i -X DELETE http://localhost:8080/api/books/1
```

### 16.4 Create a Member

```bash
curl -i -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ion Popescu",
    "email": "ion.popescu@example.com",
    "phone": "0712345678",
    "address": "Bucharest"
  }'
```

### 16.5 Issue a Loan

```bash
curl -i -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{
    "bookId": 1,
    "memberId": 1,
    "dueDate": "2026-06-15"
  }'
```

### 16.6 Return a Loan

```bash
curl -i -X POST http://localhost:8080/api/loans/1/return
```

### 16.7 Test Error Handling

Request a missing book:

```bash
curl -i http://localhost:8080/api/books/999999
```

Expected response style:

```json
{
  "message": "Book not found",
  "errorCode": "NOT_FOUND",
  "timestamp": "2026-06-01T14:30:00"
}
```

---

## 17. Database Access

### 17.1 Connect to Book Database

```bash
sudo docker exec -it mysql-book-db mysql -u root -proot library_book_db
```

### 17.2 Connect to Loan Database

```bash
sudo docker exec -it mysql-loan-db mysql -u root -proot library_loan_db
```

### 17.3 Connect to Member Database

```bash
sudo docker exec -it mysql-member-db mysql -u root -proot library_member_db
```

### 17.4 Connect to User Database

```bash
sudo docker exec -it mysql-user-db mysql -u root -proot library_user_db
```

### 17.5 Useful SQL Checks

```sql
SHOW TABLES;
SELECT * FROM books;
SELECT * FROM members;
SELECT * FROM loans;
SELECT * FROM users;
```

Seeded users:

```text
admin / admin123
librarian / admin123
visitor / admin123
```

---

## 18. Build and Packaging

The project uses Maven multi-module builds. To build locally without Docker:

```bash
mvn clean install
```

To build Docker images:

```bash
sudo docker compose build --no-cache
```

To rebuild only the frontend:

```bash
sudo docker compose build --no-cache frontend-service
sudo docker compose up -d frontend-service
```

---

## 19. Troubleshooting

### 19.1 Port Already in Use

If MySQL port `3306` or RabbitMQ port `5672` is already used, the project maps them to different host ports:

| Service | Host Port |
|---|---:|
| Book MySQL | 3310 |
| Loan MySQL | 3311 |
| Member MySQL | 3312 |
| User MySQL | 3313 |
| RabbitMQ AMQP | 5673 |
| RabbitMQ UI | 15673 |

### 19.2 Container Name Conflict

Remove old containers:

```bash
sudo docker compose down --remove-orphans
sudo docker rm -f mysql-book-db mysql-loan-db mysql-member-db mysql-user-db rabbitmq-broker service-registry api-gateway-service book-service-app loan-service-app member-service-app user-service-app notification-service-app export-service-app frontend-service-app 2>/dev/null || true
```

### 19.3 Frontend Does Not Show Latest Changes

Rebuild the frontend without cache:

```bash
sudo docker compose stop frontend-service
sudo docker compose rm -f frontend-service
sudo docker compose build --no-cache frontend-service
sudo docker compose up -d frontend-service
```

Then hard refresh the browser:

```text
Ctrl + F5
```

### 19.4 No Main Manifest Attribute

If a Java container logs:

```text
no main manifest attribute, in app.jar
```

then the service JAR was not repackaged as an executable Spring Boot JAR. Ensure the Spring Boot Maven plugin runs the `repackage` goal in the Maven build.

### 19.5 Docker Freezes the Laptop

Start fewer services while developing:

```bash
sudo docker compose up -d mysql-book rabbitmq service-registry api-gateway book-service frontend-service
```

Use:

```bash
sudo docker stats
```

to inspect memory and CPU usage.

---

## 20. Summary

The Library Management System is a Dockerized Spring Boot microservices application with service discovery, API Gateway routing, separate service-owned databases, asynchronous RabbitMQ messaging, a browser frontend, multilingual UI support, and controlled backend/frontend error handling.

The architecture demonstrates core microservices concepts:

- independent services;
- separate data ownership;
- service discovery through Eureka;
- centralized routing through API Gateway;
- event-driven communication through RabbitMQ;
- Dockerized deployment;
- frontend/backend separation;
- consistent error handling;
- dynamic UI internationalization.
