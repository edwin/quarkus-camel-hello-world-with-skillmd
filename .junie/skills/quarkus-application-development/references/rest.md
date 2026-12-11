# REST, validation, exception mappers, OpenAPI and Camel integration

## Extensions

- `quarkus-rest-jackson` (Quarkus REST + Jackson)
- `quarkus-hibernate-validator`
- `quarkus-smallrye-openapi`
- Camel Quarkus extensions (`camel-quarkus-*`) for integration requirements.

Do not mix with `quarkus-resteasy*` (legacy) in new code.

For Camel integration, use the Camel Quarkus extensions compatible with the project's Quarkus platform and Camel Quarkus version. Add only the required components, such as `camel-quarkus-core`, `camel-quarkus-direct`, `camel-quarkus-jackson`, or other integration components.

Do not introduce Camel components when standard Quarkus functionality is sufficient.

## Resource, validation, exception mapper (verified 3.40.1 and 3.27.6)

```java
@Path("/greetings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GreetingResource {
    public record GreetingRequest(@NotBlank @Size(max = 20) String name) {}
    public record Greeting(String message) {}
    public record ApiError(String code, String message) {}
    public static class NotFound extends RuntimeException { public NotFound(String m) { super(m); } }

    @Inject GreetingConfig config;            // package-private injection, no private

    @POST
    @Operation(summary = "Create a greeting")          // org.eclipse.microprofile.openapi.annotations
    public Greeting create(@Valid @NotNull GreetingRequest req) { return new Greeting(config.prefix() + " " + req.name()); }

    @GET @Path("/{name}")
    public Greeting get(@PathParam("name") String name) {
        if ("missing".equals(name)) throw new NotFound("no " + name);
        return new Greeting(config.prefix() + " " + name);
    }

    @ServerExceptionMapper                               // org.jboss.resteasy.reactive.server
    public RestResponse<ApiError> notFound(NotFound e) {
        return RestResponse.status(Response.Status.NOT_FOUND, new ApiError("NOT_FOUND", e.getMessage()));
    }
}
```

- Invalid bodies return 400 automatically with a violation report; `@NotNull` makes a JSON `null` body a 400 too, since `@Valid` skips null.
- Test: `given().contentType("application/json").body("{\"name\":\"\"}").post("/greetings")` returns 400.
- `@ServerExceptionMapper` methods live in the resource class (local) or in any CDI bean (global). A classic `ExceptionMapper<T>` provider with `@Provider` also works; prefer the annotation form.

## OpenAPI

`quarkus-smallrye-openapi` serves `/q/openapi` (add `?format=json`) and Swagger UI at `/q/swagger-ui` in dev (verified: the JSON contains the `/greetings` path).

Configure with `quarkus.smallrye-openapi.info-title=...`.

Annotate only where descriptions add value (`@Operation`, `@APIResponse`, `@Tag`); the schema is inferred from records and resource methods.

## REST + Apache Camel integration

### Architecture and responsibilities

Use Quarkus REST as the HTTP entry point and Camel for integration orchestration.

- REST resources handle HTTP-specific concerns: routing, request validation, HTTP status codes and response contracts.
- Camel routes handle integration workflows: message routing, transformations, mediation, external service calls and protocol integration.
- Keep business logic in CDI services rather than putting complex logic inside REST resources or Camel processors.
- Use `direct:` endpoints for communication between REST resources and Camel routes within the same application.
- Do not expose internal Camel endpoints directly as public APIs unless explicitly required.
- Avoid duplicating HTTP endpoint definitions using both Quarkus REST and Camel REST DSL.

### REST resource invoking a Camel route

Prefer `ProducerTemplate` for synchronous request-response integration.

```java
@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    ProducerTemplate producerTemplate;

    @POST
    public OrderResponse create(@Valid @NotNull OrderRequest request) {
        return producerTemplate.requestBody(
            "direct:create-order",
            request,
            OrderResponse.class
        );
    }
}
```

### Camel route

Use `RouteBuilder` and CDI-managed beans.

```java
@ApplicationScoped
public class OrderRoute extends RouteBuilder {

    @Inject
    OrderService orderService;

    @Override
    public void configure() {

        from("direct:create-order")
            .routeId("create-order")
            .bean(orderService, "createOrder");
    }
}
```

Keep business logic in `OrderService`:

```java
@ApplicationScoped
public class OrderService {

    public OrderResponse createOrder(OrderRequest request) {
        // Business logic and integration orchestration
        return new OrderResponse("ORDER-001", "CREATED");
    }
}
```

### Camel integration guidelines

- Use `ProducerTemplate` for synchronous request-response interactions.
- Use `FluentProducerTemplate` when a fluent API improves readability.
- Use `direct:` for synchronous in-process route invocation.
- Use `seda:` only when asynchronous, in-memory queue processing is actually required.
- Use `wireTap()` or other asynchronous EIPs only when the processing semantics are understood and appropriate.
- Do not block an event-loop thread with long-running or blocking integration operations. Use `@Blocking` where appropriate on REST endpoints.
- Prefer CDI beans and typed DTOs over large inline `.process()` implementations.
- Assign meaningful `routeId()` values to routes for observability and troubleshooting.
- Keep route definitions focused on orchestration, not domain business rules.
- Avoid creating a new `ProducerTemplate` per request; use CDI injection.
- Do not use `direct:` as a substitute for an external messaging system or durable queue.

### Exception handling

- Define exception handling deliberately at the integration boundary.
- Use Camel `onException()` for integration-specific recovery, retries, redelivery and routing.
- Use `@ServerExceptionMapper` for HTTP response mapping.
- Do not expose internal Camel exception messages or stack traces to API consumers.
- Be aware that exceptions thrown through `ProducerTemplate` can be wrapped in `CamelExecutionException`. Do not assume an HTTP exception mapper for the original exception will automatically match the wrapped exception.
- Translate integration exceptions into application-level exceptions or explicitly unwrap known causes before HTTP mapping.
- Do not retry non-idempotent operations without considering duplicate processing and idempotency.

Example:

```java
@Override
public void configure() {

    onException(ExternalServiceException.class)
        .maximumRedeliveries(3)
        .redeliveryDelay(1000)
        .handled(false);

    from("direct:invoke-external-service")
        .routeId("invoke-external-service")
        .bean(externalService, "invoke");
}
```

Adapt retry and error-handling policies to the operation's idempotency and failure characteristics.

### Camel testing

- Use `@QuarkusTest` for REST and Camel integration tests.
- Use RestAssured to verify HTTP contracts, validation and exception mapping.
- Test Camel routes independently where practical.
- Use `AdviceWith` when a test needs to replace external endpoints.
- Mock external dependencies instead of calling real external systems in unit tests.
- Verify both successful processing and failure/retry scenarios.
- Avoid tests that depend on external services unless explicitly intended as integration tests.

## Other points

- Content negotiation, multipart and SSE exist in Quarkus REST (`Multi<T>` with `@RestStreamElementType`); read the REST guide at https://quarkus.io/guides/rest before using them.
- Cross-cutting: `@ServerRequestFilter` / `@ServerResponseFilter` (static or CDI methods) instead of JAX-RS filters.
- CORS: `quarkus.http.cors.enabled=true` and explicit `quarkus.http.cors.origins`; do not use `*` in production.
- Do not run long blocking work in `Uni`-returning methods without `@Blocking`; see `reactive-messaging.md`.
- For Camel-specific integration patterns, consult https://camel.apache.org/camel-quarkus/ and https://camel.apache.org/components/ before introducing a component.
