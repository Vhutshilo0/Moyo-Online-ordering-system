# MOYO Order Management System (OMS)

The MOYO Order Management System is a Spring Boot and PostgreSQL application for managing orders, vendors, stock and pricing. New orders are allocated to vendors with available stock in real time, and every order produces an event that is published to Kafka through the Outbox Pattern.

It suits order workflows in retail, delivery and similar businesses, and comes with a simple web interface for day-to-day use.

## Features

- **Orders**: place orders with any number of lines. Each line is automatically allocated to the first vendor with enough stock, and that stock is reduced.
- **Stock and pricing**: keep stock levels and unit prices per vendor and product.
- **Vendors**: add and list vendors.
- **Event outbox**: every new order writes an `ORDER_CREATED` event in the same database transaction. A background job publishes pending events to Kafka and marks them sent. If Kafka is down, events wait and are retried, so none are lost.
- **Web UI**: a plain HTML/CSS/JS frontend at `http://localhost:8080`, served by the app itself, with no separate build.
- **REST API**: JSON endpoints for everything the UI does (listed below).

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation) |
| Database | PostgreSQL 16, Flyway migrations |
| Events | Apache Kafka (KRaft, single node for local use), Outbox Pattern |
| Frontend | Plain HTML, CSS and JavaScript in `src/main/resources/static` |
| Local infrastructure | Docker Compose (Postgres, Kafka, Adminer) |

Planned: vendor login with Spring Security and OAuth2/Keycloak.

## Getting started

### Prerequisites

- JDK 21 or newer
- Maven 3.9+ (or open the project in IntelliJ IDEA, which bundles both)
- Docker Desktop

### 1. Clone

```powershell
git clone https://github.com/Vhutshilo0/Moyo-Online-ordering-system.git
cd Moyo-Online-ordering-system
```

### 2. Start Postgres, Kafka and Adminer

```powershell
docker compose up -d
```

This starts:

| Service | Address | Login |
|---|---|---|
| PostgreSQL | `localhost:5432`, database `order_mgmt` | `postgres` / `postgres` |
| Kafka | `localhost:9092` | none |
| Adminer (database browser) | http://localhost:8081 | System PostgreSQL, server `postgres`, user and password `postgres` |

If one of those ports is already in use on your machine, choose another before starting:

```powershell
$env:DB_PORT = '55432'; $env:KAFKA_PORT = '59092'; $env:ADMINER_PORT = '8082'; docker compose up -d
```

and point the app at the new ports in step 3.

### 3. Run the app

```powershell
mvn spring-boot:run
```

Or run `com.moyo.oms.Application` from IntelliJ. Flyway creates the tables on first start, so no separate migration step is needed.

If you changed the ports in step 2, set these first:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:55432/order_mgmt'; $env:KAFKA_BOOTSTRAP_SERVERS = 'localhost:59092'
```

### 4. Use it

Open **http://localhost:8080**. The Orders page shows a short checklist while the system is empty:

1. Add a vendor.
2. Give it some stock, for example product `PROD-1`.
3. Place an order for that product.

Then watch the order's event go from `PENDING` to `SENT` on the **Event outbox** page.

### Stopping

Stop the app with Ctrl-C. Stop the containers with `docker compose down`. Running `docker compose down -v` also **deletes all database data**.

## Configuration

Settings live in `src/main/resources/application.yml`. You can override each one with an environment variable:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/order_mgmt` | Database connection |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka broker address |
| `OUTBOX_TOPIC` | `order-events` | Topic that order events are published to |
| `PORT` | `8080` | HTTP port |

Docker Compose reads `DB_PORT`, `KAFKA_PORT` and `ADMINER_PORT` to choose host ports.

## API

All endpoints accept and return JSON. Errors come back as `{"message": "..."}` with status 400 (invalid input), 404 (not found) or 409 (duplicate).

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api` | Health check |
| `POST` | `/api/order-events` | Place an order and allocate its lines to vendors |
| `GET` | `/api/orders` | List orders, newest first |
| `GET` | `/api/orders/{id}` | Get one order with its lines |
| `POST` | `/api/orders` | Record an order as-is, without allocation |
| `GET` | `/api/vendors` | List vendors |
| `POST` | `/api/vendors` | Add a vendor |
| `POST` | `/api/vendors/{id}/inventory` | Set a vendor's stock level for a product |
| `POST` | `/api/vendors/{id}/prices` | Set a vendor's price for a product |
| `GET` | `/api/inventory` | List stock across all vendors |
| `GET` | `/api/prices` | List prices across all vendors |
| `GET` | `/api/outbox` | The 100 most recent outbox events |
| `GET` | `/api/outbox/pending` | Events not yet published to Kafka |

Example: place an order.

```powershell
curl.exe -X POST http://localhost:8080/api/order-events -H "Content-Type: application/json" -d '{\"externalOrderId\":\"demo-1\",\"items\":[{\"productCode\":\"PROD-1\",\"quantity\":2}]}'
```

Product codes can be given in full (`PROD-1`) or in short form (`P1`).

## Database schema

Managed by Flyway in `src/main/resources/db/migration`.

| Table | Contents |
|---|---|
| `vendor` | Vendors (unique name) |
| `inventory` | Stock per vendor and product |
| `price` | Unit price and currency per vendor and product |
| `orders` | Order header: reference, status, created time |
| `order_line` | Lines of an order, with the allocated vendor and a note |
| `outbox_event` | Events waiting to be, or already, published to Kafka |

## Project layout

```
src/main/java/com/moyo/oms
  config/       Kafka producer and CORS settings
  controller/   REST endpoints and error handling
  domain/       JPA entities
  dto/          Request bodies
  repo/         Spring Data repositories
  service/      Allocation, Kafka publishing, outbox relay
src/main/resources
  application.yml
  db/migration/ Flyway SQL
  static/       Web UI
```
