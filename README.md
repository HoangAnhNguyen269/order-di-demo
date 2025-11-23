# Order DI Demo

This project demonstrates Dependency Inversion in a simple OrderService:

- Branch `02-god-service-bad`: a god service tightly coupled to Postgres / Elasticsearch / ClickHouse, with a fat interface that doesn't really help.
- Branch `03-di-refactor`: a clean version where `OrderService` depends only on ports:
  - `OrderPersistencePort`
  - `OrderSearchPort`
  - `OrderReportPort`
- Branch `05-di-tests`: illustrates how OrderService can be tested with fake ports, without infrastructure.
- Branch `06-multi-persistence`: an example where a new `OrderPersistencePort` implementation writes to multiple backends (Postgres + Elasticsearch + ClickHouse) without changing `OrderService`.

## Requirements

- Docker & docker compose
- JDK 21 (or compatible with the project setup)
- Maven wrapper (`./mvnw`) in the project

## Start infrastructure

```bash
docker compose up -d
```

This will start:
- PostgreSQL on `localhost:5432` (container: `demo-postgres`)
- Elasticsearch on `localhost:9200` (container: `demo-elasticsearch`, security disabled)
- ClickHouse on `localhost:8123` (container: `demo-clickhouse`)

## Run the application

```bash
./mvnw spring-boot:run
```

By default the app runs on [http://localhost:8080](http://localhost:8080).

## Initialize demo data

There is a helper script to create the ClickHouse table, Elasticsearch index, and send a few sample orders through the HTTP API.

First, make the script executable:

```bash
chmod +x scripts/init-demo-data.sh
```

Then run:

```bash
./scripts/init-demo-data.sh
```

What this script does:
- Creates the ClickHouse table `orders_report` if it does not exist.
- Creates the Elasticsearch index `orders` with a simple mapping if it does not exist.
- Waits for the Spring Boot app to be ready.
- Sends several `POST /orders` requests to create some sample orders.

If you are on the `06-multi-persistence` branch (with `MultiBackendOrderPersistenceAdapter` configured as `@Primary`), each created order will be:
- Saved to PostgreSQL (source of truth).
- Indexed into Elasticsearch index `orders`.
- Inserted into ClickHouse table `orders_report`.

## Try it out

After running the init script, you can:

```bash
# Search via HTTP API
curl "http://localhost:8080/orders/search?keyword=Alice"

# Check ClickHouse
docker exec -it demo-clickhouse clickhouse-client -q "SELECT * FROM orders_report LIMIT 10"

# Check Elasticsearch
curl "http://localhost:9200/orders/_search?pretty"
```

## Branch walkthrough

- `02-god-service-bad`: god OrderService + meaningless interface, tightly coupled to infra.
- `03-di-refactor`: OrderService implements OrderApplicationService and only depends on ports. Backends are swapped via `search.backend` and `report.backend` properties.
- `05-di-tests`: unit tests showing that OrderService can be tested with fake ports, without infrastructure.
- `06-multi-persistence`: multi-backend persistence adapter that composes existing JPA persistence and adds Elasticsearch / ClickHouse sync without changing OrderService.
