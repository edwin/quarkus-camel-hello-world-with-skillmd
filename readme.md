# Quarkus Camel Hello World

A sample application built with **Quarkus** and **Apache Camel** that demonstrates how to expose REST endpoints that delegate their work to Camel routes, backed by a relational database using Hibernate ORM with Panache.

## Project Overview

This project combines Quarkus REST, Apache Camel and Hibernate ORM Panache. REST resources act as thin entry points that hand off requests to Camel routes via a `ProducerTemplate`. The routes, in turn, invoke a service/repository layer that persists data to a database.

The application exposes two groups of endpoints:

- **Hello** – a simple demo endpoint returning a JSON message.
- **Customer** – a full CRUD API over a `Customer` entity persisted in a `t_customer` table.

### Architecture

```
REST Resource  ->  ProducerTemplate (direct:...)  ->  Camel Route  ->  CustomerService  ->  CustomerRepository (Panache)  ->  Database
```

- **Resources** (`com.edw.resource`): `HelloResource`, `CustomerResource`.
- **Routes** (`com.edw.route`): `HelloRoute`, `CustomerRoute` (`RouteBuilder`, `@ApplicationScoped`).
- **Service** (`com.edw.service`): `CustomerService` (`@ApplicationScoped`, `@Transactional` for write operations).
- **Repository** (`com.edw.repository`): `CustomerRepository` implementing `PanacheRepositoryBase<Customer, Integer>`.
- **Model** (`com.edw.model`): `Customer` JPA entity and `HelloResponse` Java `record`.

## REST Endpoints

### Hello

| Method | Path | Description |
| ------ | ---- | ----------- |
| GET    | `/`  | Returns a JSON greeting (`HelloResponse`) produced by the `direct:hello` Camel route. |

Example response:
```json
{
  "hello": "world",
  "message": "Camel rocks!"
}
```

### Customers

Base path: `/customers` (consumes/produces `application/json`).

| Method | Path              | Description                          | Camel Route               |
| ------ | ----------------- | ------------------------------------ | ------------------------- |
| GET    | `/customers`      | List all customers                   | `direct:get-customers`    |
| GET    | `/customers/{id}` | Get a customer by id                 | `direct:get-customer-by-id` |
| POST   | `/customers`      | Create a customer (returns 201 + id) | `direct:create-customer`  |
| PUT    | `/customers/{id}` | Update an existing customer          | `direct:update-customer`  |
| DELETE | `/customers/{id}` | Delete a customer (returns 204)      | `direct:delete-customer`  |

Customer payload:
```json
{
  "customerName": "John Doe"
}
```

## Tech Stack

- **Java**: 21
- **Quarkus**: 3.40.1.redhat-00004 (Red Hat build, `com.redhat.quarkus.platform`)
- **Apache Camel Quarkus**: `camel-quarkus-core`, `camel-quarkus-direct`, `camel-quarkus-bean`, `camel-quarkus-jackson` (via `quarkus-camel-bom`)
- **REST**: `quarkus-rest-jackson`
- **Persistence**: `quarkus-hibernate-orm-panache`
- **Database**: MySQL (`quarkus-jdbc-mysql`) in production, H2 in-memory (`quarkus-jdbc-h2`) for tests
- **Testing**: `quarkus-junit5` + RestAssured
- **Build tool**: Maven

## Configuration

Production configuration lives in `src/main/resources/application.properties` and targets MySQL:

```properties
quarkus.datasource.db-kind=mysql
quarkus.datasource.jdbc.url=${DB_URL:jdbc:mysql://localhost:3306/test_db}
quarkus.datasource.username=${DB_USER:root}
quarkus.datasource.password=${DB_PASSWORD:password}
```

The datasource URL, username and password can be overridden via the `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables. Schema management is disabled by default (`quarkus.hibernate-orm.schema-management.strategy=none`), so the `t_customer` table is expected to exist.

For tests, the `%test` profile (`src/test/resources/application.properties`) uses an in-memory H2 database with `drop-and-create` schema management and seeds data from `import.sql`.

## Getting Started

### Running the application in dev mode

You can run your application in dev mode that enables live coding using:
```shell script
./mvnw compile quarkus:dev
```

> **NOTE:** Quarkus ships with a Dev UI, available in dev mode only at http://localhost:8080/q/dev-ui.

### Running the tests

```shell script
./mvnw test
```

Tests run against an in-memory H2 database, so no external database is required.

### Packaging and running the application

The application can be packaged using:
```shell script
./mvnw package
```
It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory. Be aware that it is not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

### Creating a native executable

You can create a native executable using:
```shell script
./mvnw package -Pnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:
```shell script
./mvnw package -Pnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/quarkus-camel-hello-world-with-skillmd-1.0.0-SNAPSHOT-runner`
