---
name: java-packaging
description: Java package structure, naming conventions, dependency boundaries, and architectural standards for projects using com.edw as the root package, particularly Quarkus and Apache Camel applications.
---

# Java Packaging Standards

## 1. Root Package

All application Java classes MUST use `com.edw` as their root package.

Do not create application classes outside this package.

Use the following standard package structure:

```text
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── edw/
│   │           ├── resource/
│   │           ├── route/
│   │           ├── model/
│   │           └── helper/
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/
            └── edw/
                ├── resource/
                ├── route/
                ├── model/
                └── helper/
```

Additional packages are allowed when they improve separation of concerns. Use `com.edw` as their parent.

## 2. Package Responsibilities

### 2.1 resource

Package: `com.edw.resource`

Contains HTTP REST resources and API endpoints.

Responsibilities:
- Define REST endpoints using JAX-RS annotations.
- Handle HTTP request and response contracts.
- Perform request validation using Jakarta Bean Validation.
- Delegate business operations to services or Camel routes.
- Define HTTP-specific exception handling where appropriate.
- Document endpoints using MicroProfile OpenAPI annotations.

Naming convention:
- Use `Resource` suffix.
- Examples: `GreetingResource`, `OrderResource`, `CustomerResource`.

Rules:
- Do not implement complex business logic inside REST resources.
- Do not put Apache Camel route definitions in this package.
- Do not directly implement complex database or external integration operations.
- Keep REST resources thin and focused on HTTP responsibilities.

### 2.2 route

Package: `com.edw.route`

Contains Apache Camel route definitions.

Responsibilities:
- Define Camel routes using `RouteBuilder`.
- Implement message routing and integration orchestration.
- Define endpoint communication and routing patterns.
- Handle message transformations and mediation.
- Implement integration-specific error handling and retry policies.
- Integrate external systems through Camel components.

Naming convention:
- Use `Route` suffix.
- Examples: `OrderRoute`, `CustomerRoute`, `NotificationRoute`.

Rules:
- Use meaningful and unique Camel `routeId()` values.
- Prefer `direct:` endpoints for synchronous communication between internal routes.
- Use `seda:` only when asynchronous in-memory processing is required.
- Avoid putting complex business logic directly inside route definitions.
- Delegate business operations to CDI-managed services.
- Do not expose internal Camel endpoints as public HTTP APIs unless explicitly required.
- Avoid duplicating REST endpoint definitions using Camel REST DSL when Quarkus REST is already used.

### 2.3 model

Package: `com.edw.model`

Contains application data structures and domain models.

Responsibilities:
- Define REST request and response DTOs.
- Define integration request and response models.
- Define domain objects where appropriate.
- Define shared data structures exchanged between resources, routes and services.

Naming convention:
- Use descriptive names such as `OrderRequest`, `OrderResponse`, `Customer`, and `ApiError`.
- Use `Request` and `Response` suffixes for API and integration DTOs where applicable.

Rules:
- Prefer Java records for immutable DTOs.
- Use Jakarta Bean Validation annotations where appropriate.
- Avoid exposing persistence entities directly through REST APIs.
- Avoid placing business logic inside DTOs.
- Do not use this package as a general-purpose dumping ground for unrelated classes.

### 2.4 helper

Package: `com.edw.helper`

Contains reusable utility and helper classes.

Responsibilities:
- Provide reusable, stateless utility functions.
- Handle common formatting and conversion operations.
- Provide shared technical helper functionality.

Naming convention:
- Use descriptive names ending in `Helper` or `Utils` where appropriate.
- Examples: `DateTimeHelper`, `JsonHelper`, `StringUtils`.

Rules:
- Prefer stateless and reusable implementations.
- Avoid storing application or request-specific mutable state.
- Do not use helper classes as a substitute for proper service classes.
- Do not put business workflows or integration orchestration here.
- Prefer dependency injection when a helper requires application services or configuration.

## 3. Additional Packages

The following packages are recommended when the application requires them.

### 3.1 service

Package: `com.edw.service`

Contains application and business services.

Responsibilities:
- Implement business logic and domain operations.
- Coordinate multiple repositories or external services.
- Provide reusable operations consumed by REST resources and Camel routes.
- Handle application-level transaction boundaries where appropriate.

Naming convention:
- Use `Service` suffix.
- Examples: `OrderService`, `CustomerService`.

Rules:
- Prefer CDI-managed beans using `@ApplicationScoped` when appropriate.
- Keep business logic out of REST resources, Camel route definitions and helper classes.
- Do not introduce unnecessary service abstractions for simple operations.

### 3.2 config

Package: `com.edw.config`

Contains application configuration classes.

Responsibilities:
- Define typed configuration using `@ConfigMapping` or `@ConfigProperty`.
- Configure application-specific CDI beans.
- Define custom configuration producers when necessary.

### 3.3 exception

Package: `com.edw.exception`

Contains application-specific exceptions.

Responsibilities:
- Define domain and application exceptions.
- Define integration-related exceptions where appropriate.
- Keep exception classes descriptive and meaningful.

Naming convention:
- Use descriptive names ending in `Exception`.
- Examples: `OrderNotFoundException`, `ExternalServiceException`.

### 3.4 mapper

Package: `com.edw.mapper`

Contains object mapping and transformation classes.

Responsibilities:
- Convert between DTOs and domain models.
- Convert external integration models into internal models.
- Centralize reusable mapping logic.

Use this package only when mapping logic is sufficiently complex to justify separate classes.

### 3.5 repository

Package: `com.edw.repository`

Contains persistence and data-access implementations.

Responsibilities:
- Encapsulate database access.
- Implement Panache repositories or other persistence abstractions.
- Provide reusable data retrieval and persistence operations.

Do not access the database directly from REST resources or Camel route definitions when repository abstractions are appropriate.

## 4. Dependency and Architecture Rules

Follow these architectural boundaries:

- `resource` is responsible for HTTP and API concerns.
- `route` is responsible for integration orchestration.
- `service` is responsible for business logic.
- `repository` is responsible for persistence.
- `model` contains shared data structures.
- `helper` contains stateless technical utilities.
- `config` contains configuration.
- `exception` contains application-specific exceptions.
- `mapper` contains object transformation logic.

Preferred dependency flow:

```text
REST Resource
     |
     v
Service / Camel Route
     |
     v
Service / Repository
     |
     v
Database or External System
```

Additional rules:

- Avoid circular dependencies between packages.
- Avoid coupling REST resources directly to persistence implementations.
- Avoid putting business logic in model, helper or route classes.
- Prefer constructor injection for CDI dependencies.
- Avoid static mutable state.
- Avoid unnecessary interfaces and abstraction layers.
- Reuse existing classes before introducing duplicate implementations.
- Keep package dependencies explicit and easy to understand.

## 5. Naming Conventions

Follow standard Java naming conventions:

| Element | Convention | Example |
|---|---|---|
| Package | lowercase | `com.edw.resource` |
| Class | PascalCase | `OrderResource` |
| Interface | PascalCase | `OrderProcessor` |
| Method | camelCase | `createOrder()` |
| Variable | camelCase | `orderRequest` |
| Constant | UPPER_SNAKE_CASE | `DEFAULT_TIMEOUT` |
| REST resource | `Resource` suffix | `OrderResource` |
| Camel route | `Route` suffix | `OrderRoute` |
| Business service | `Service` suffix | `OrderService` |
| Exception | `Exception` suffix | `OrderNotFoundException` |
| DTO | `Request` / `Response` suffix | `OrderRequest` |

Avoid generic class names such as `Manager`, `Processor`, `Common`, and `Utils` unless their responsibilities are clearly defined.

## 6. Testing Package Structure

Test classes MUST follow the same package hierarchy as the production classes.

Example:

```text
src/test/java/com/edw/
├── resource/
│   └── OrderResourceTest.java
├── route/
│   └── OrderRouteTest.java
├── service/
│   └── OrderServiceTest.java
├── repository/
│   └── OrderRepositoryTest.java
└── helper/
    └── DateTimeHelperTest.java
```

Rules:
- Use JUnit 5.
- Use `@QuarkusTest` for Quarkus integration tests.
- Use RestAssured for REST endpoint testing.
- Test Camel routes independently where practical.
- Mock external dependencies in unit tests.
- Keep test classes in the corresponding production package.
- Use descriptive test method names.

## 7. Quarkus and Native Compilation Considerations

- Keep application classes under `com.edw` to maintain a consistent application package hierarchy.
- Use CDI-managed beans for injectable components.
- Prefer Quarkus-supported extensions and APIs.
- Avoid unnecessary reflection.
- Ensure JSON serialization and deserialization work with native compilation.
- Register reflection metadata only when required.
- Verify third-party Camel components for native-image compatibility.
- Do not introduce native-image configuration without an identified requirement.

## 8. Instructions for AI Coding Agents

When creating or modifying Java classes:

1. Inspect the existing project package structure first.
2. Always use `com.edw` as the root package.
3. Place each class in the appropriate package based on its responsibility.
4. Create additional packages only when justified.
5. Follow the existing naming conventions.
6. Reuse existing models, services, helpers and routes where appropriate.
7. Do not put all classes into a single package.
8. Do not introduce unnecessary layers or abstractions.
9. Keep production and test package structures consistent.
10. Do not move or rename existing classes unless required by the task.
11. Update package declarations and imports when moving classes.
12. Verify the project compiles and tests pass after modifying package structures.

Before considering implementation complete, verify:

```bash
./mvnw clean verify
```

For native-enabled projects, also verify the native build when relevant:

```bash
./mvnw package -Dnative
```

## 9. Reference Package Structure

A typical Quarkus + Apache Camel application should look like:

```text
com.edw
├── resource
│   ├── OrderResource.java
│   └── CustomerResource.java
├── route
│   ├── OrderRoute.java
│   └── CustomerRoute.java
├── model
│   ├── OrderRequest.java
│   ├── OrderResponse.java
│   └── Customer.java
├── service
│   ├── OrderService.java
│   └── CustomerService.java
├── repository
│   └── OrderRepository.java
├── helper
│   └── DateTimeHelper.java
├── config
│   └── ApplicationConfig.java
├── exception
│   └── OrderNotFoundException.java
└── mapper
    └── OrderMapper.java
```

This structure is the default standard. Do not create every optional package automatically. Introduce packages only when the application needs them.
