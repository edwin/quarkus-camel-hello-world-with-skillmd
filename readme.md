# Quarkus Camel Hello World

A simple "Hello World" application built with **Quarkus** and **Apache Camel**.

## Project Overview

This project demonstrates a basic integration between Quarkus REST and Apache Camel. It exposes a REST endpoint that triggers a Camel route using `ProducerTemplate`.

- **REST Endpoint**: Exposes a GET method at `/` returning a JSON response.
- **Camel Route**: A simple route from `direct:hello` that sets a constant response body.
- **Model**: Uses Java 17/21 `record` for the JSON response.

## Tech Stack

- **Java**: 21
- **Quarkus**: 3.40.1.redhat-00004
- **Apache Camel Quarkus**: Integrated via BOM
- **Maven**: Build tool

## Skill Highlights

This project was developed following the best practices and guidelines defined in the **`quarkus-application-development`** skill.

Key adherence points from the skill:
- **Project Structure**: Followed standard Java packaging as per `references/java-packaging.md`.
- **REST Implementation**: Used `quarkus-rest-jackson` for JSON-based REST APIs (`references/rest.md`).
- **CDI & Scopes**: Utilized `@ApplicationScoped` for the Camel Route and `@Inject` for dependency injection (`references/config-cdi.md`).
- **Data Models**: Used Java `record` for DTOs (`HelloResponse.java`), as recommended.
- **Testing**: Implemented `@QuarkusTest` with **RestAssured** to verify the endpoint functionality (`HelloRouteTest.java`).
- **Dependency Management**: Extensions added via platform BOMs (Quarkus and Camel Quarkus).

## Getting Started

### Running the application in dev mode

You can run your application in dev mode that enables live coding using:
```shell script
./mvnw compile quarkus:dev
```

> **NOTE:** Quarkus now ships with a Dev UI, which is available in dev mode only at http://localhost:8080/q/dev-ui.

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
