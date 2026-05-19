# DTU Pay

Distributed payment platform where **customers** pay **merchants** using single-use anonymous tokens. A **manager** can view all payments; customers and merchants see scoped reports only.

## How it works

```text
Customer / Merchant / Manager
        │
        ▼
  Web services (REST)          Ports 8080 / 8081 / 8082
        │
        ▼
     RabbitMQ  ◄────────►  Domain services
        │                  (account, token, payment, report)
        ▼
  FastMoney bank (SOAP)    Real transfers in payment & E2E flows
```

1. **Register** — Customer or merchant signs up; account service stores identity (CPR-unique); payment service tracks bank account ids.
2. **Tokens** — Customer requests 1–5 tokens; token service enforces single-use and unused-token limits.
3. **Pay** — Merchant submits token + amount; payment service verifies the token, transfers funds via FastMoney, publishes completion; report service updates read models.
4. **Reports** — Per-role payment history (manager sees full detail; others see anonymized fields).

Communication between domain services is **event-driven** over RabbitMQ (topic exchange). Web services publish events and await correlated responses.

## Services

| Module | Role |
|--------|------|
| `account-service` | Customer & merchant registration / unregistration |
| `token-service` | Token issuance & verification |
| `payment-service` | Payment orchestration & bank transfers |
| `report-service` | Payment reports (CQRS read models) |
| `customer-web-service` | REST API for customers (port **8080**) |
| `merchant-web-service` | REST API for merchants (port **8081**) |
| `report-web-service` | REST API for manager reports (port **8082**) |
| `messaging-utilities` | Shared RabbitMQ messaging library |
| `end-to-end-tests` | Full-system Cucumber tests |

API contracts: `customer-web-service.openapi.yaml`, `merchant-web-service.openapi.yaml`, `reports-web-service.openapi.yaml`.

## Prerequisites

- **JDK 21+**
- **Maven 3.9+**
- **Docker** — RabbitMQ (see `messaging-utilities/compose.yml` or `end-to-end-tests/compose.yml`)

## Quick start

Start RabbitMQ:

```bash
cd messaging-utilities && docker compose up -d
```

Build and run the full stack (builds dependencies, deploys services, runs E2E):

```bash
./build_and_run.sh
```

Clean Maven `target` directories:

```bash
./clean.sh
```

Per-module development: use `./mvnw quarkus:dev` inside each web service, or `./build.sh` / `mvn test` in domain services (see module READMEs).

## Testing

- **Unit / behaviour tests:** `mvn test` in each service module.
- **End-to-end:** `end-to-end-tests` — requires all services, RabbitMQ, and access to the DTU FastMoney bank.

### FastMoney (payment service & E2E)

Set these **locally only** (do not commit real DTU values to a public repo):

| Setting | File |
|---------|------|
| Bank user id | `end-to-end-tests/.../DTUPaySteps.java` → `FASTMONEY_USER` |
| WSDL URL | `end-to-end-tests/.../FastMoneyConfig.java` and `payment-service/.../FastMoneyConfig.java` → `WSDL_URL` |

Defaults use placeholders (`YOUR_FASTMONEY_BANK_USER`, `http://example.invalid/...`). For `mvn` SOAP codegen, override `fastmoney.wsdl.url` in the module `pom.xml` on your machine.

## Tech stack

- Java 21, Maven, Quarkus (web facades)
- RabbitMQ, Gson event payloads
- Cucumber (BDD), JUnit 5, Mockito
- JAX-WS client for FastMoney `BankService`
