# EduManage backend services

The backend is a Maven multi-module build containing the service registry, API gateway, and frais service. It leaves all other team services untouched. Versions are Java 21, Spring Boot 4.1.3, and Spring Cloud 2025.1.5.

## Local prerequisites

- JDK 21 and Maven 3.9+
- PostgreSQL 15+ with an empty database named `frais_DB`

Create the case-sensitive database using a PostgreSQL administrator, for example `psql -U postgres -c 'CREATE DATABASE "frais_DB";'`. Set credentials in the environment; no database username or password is stored in this repository. `DB_HOST`, `DB_PORT`, and `DB_NAME` default to `localhost`, `5432`, and `frais_DB`.

PowerShell example:

```powershell
$env:DB_USERNAME = "your-postgres-user"
$env:DB_PASSWORD = "your-postgres-password"
```

## Build and run

From the repository root, compile and run the focused service tests:

```powershell
mvn -f Backend\pom.xml clean verify
```

Start each application in its own terminal, from the repository root:

```powershell
mvn -f Backend\pom.xml -pl eureka-server spring-boot:run
mvn -f Backend\pom.xml -pl frais-service spring-boot:run
mvn -f Backend\pom.xml -pl api-gateway spring-boot:run
```

The registry dashboard is at `http://localhost:8761`; the gateway listens on `http://localhost:8080`; frais-service listens on `http://localhost:8086`. Start Eureka first, then frais-service and the gateway. The gateway routes `/api/**` to the registered `frais-service` instance through Eureka and Spring Cloud LoadBalancer. To override service addresses/ports, set `SERVER_PORT` and `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`.

## Docker Compose

From the repository root, set `POSTGRES_PASSWORD` and `RABBITMQ_PASSWORD`, then start the deployment stack:

```powershell
docker compose -f docker-compose.yml config
docker compose -f docker-compose.yml up --build -d
```

The Compose stack provides PostgreSQL, RabbitMQ, and `frais-service` on port `8086`. Override connection settings with `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`, `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`, or `FRAIS_STANDARD_TARIF_MONTANT`. The default Eureka DNS target is `eureka-server:8761`; provide that service or set an accessible registry URL before deployment.

## API

OpenAPI UI: `http://localhost:8086/swagger-ui.html`; JSON document: `http://localhost:8086/v3/api-docs`.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/tarifs` | Create a fee tariff |
| GET | `/api/tarifs` | List tariffs |
| GET | `/api/factures?etudiantId={id}` | List invoices; optional student filter |
| GET | `/api/factures/{id}` | Retrieve an invoice |
| POST | `/api/factures/{id}/paiements` | Record a payment |
| PATCH | `/api/factures/{id}/annuler` | Cancel an unpaid or partially paid invoice |
| GET | `/api/factures/{id}/pdf` | Download the invoice as PDF |

Invoice issuance is intentionally not exposed: the requested API only specifies invoice read, payment, cancellation, and PDF operations. Existing invoices can be supplied by the owning workflow or inserted by an authorized data process. Invoice numbers have a database unique constraint.

### Postman examples

Use `http://localhost:8080` as the base URL to exercise discovery-based gateway routing:

```http
POST /api/tarifs
Content-Type: application/json

{"libelle":"Frais de scolarite","description":"Annee universitaire","montant":1200.00,"actif":true}
```

```http
GET /api/tarifs
GET /api/factures?etudiantId=42
GET /api/factures/1

POST /api/factures/1/paiements
Content-Type: application/json

{"montant":300.00,"methode":"VIREMENT","reference":"TRX-2026-001"}

PATCH /api/factures/1/annuler
GET /api/factures/1/pdf
```

Payments must be positive and cannot exceed the remaining invoice balance. Payment writes lock the invoice row in a transaction, update the paid and remaining amounts, and set its status consistently. Cancelled invoices reject further payments. Validation errors return `400`; missing records return `404`; payment/cancellation conflicts return `409`.
