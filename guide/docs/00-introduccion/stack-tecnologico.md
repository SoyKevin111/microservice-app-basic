# Stack tecnológico — referencia para replicar

Listado completo de tecnologías, dependencias y versiones usadas en el proyecto. Pensado para poder arrancar un proyecto nuevo con el mismo stack sin tener que releer todo el código.

## Lenguaje y build

| Ítem | Versión/valor |
|---|---|
| Java | 21 (LTS) |
| Quarkus | 3.38.1 |
| Build tool | Maven (`mvnw` wrapper incluido en cada servicio) |
| Empaquetado | `fast-jar` (modo JVM, sin build nativo GraalVM) |

## Extensiones Quarkus por servicio

### Todos los servicios (base común)
- `quarkus-rest-jackson` — JAX-RS reactivo (stack `quarkus-rest`, no `resteasy-classic`) + serialización Jackson.
- `quarkus-hibernate-validator` — Bean Validation (`@NotBlank`, `@Positive`, etc.)
- `quarkus-smallrye-health` — Health checks (`/q/health`, `/q/health/live`, `/q/health/ready`).
- `quarkus-smallrye-openapi` — OpenAPI/Swagger UI (`/q/swagger-ui`).

### Product Service / Order Service (persistencia)
- `quarkus-hibernate-orm-panache` — Panache en modo repository pattern (no active record).
- `quarkus-jdbc-postgresql` — driver JDBC PostgreSQL.

### Order Service (comunicación)
- `quarkus-rest-client-jackson` — cliente REST declarativo (MicroProfile Rest Client) para llamar a Product Service.
- `quarkus-smallrye-fault-tolerance` — `@Timeout`, `@Retry`, `@CircuitBreaker`, `@Fallback`.
- `quarkus-messaging-rabbitmq` — SmallRye Reactive Messaging, conector RabbitMQ (`@Outgoing`).

### Notification Service (comunicación)
- `quarkus-messaging-rabbitmq` — consumidor de eventos (`@Incoming`).

### API Gateway
- **Nginx** (`nginx:1.27-alpine`) como reverse proxy externo, no un microservicio Quarkus. Ver [`adr-004-migracion-a-nginx.md`](../08-decisiones/adr-004-migracion-a-nginx.md). Configuración en [`nginx/nginx.conf`](../../nginx/nginx.conf).

## Librerías no-Quarkus

- **Lombok** — reduce boilerplate en entidades/DTOs (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`).
- **MapStruct** — mapeo DTO ↔ Entity generado en compilación, con `lombok-mapstruct-binding` para que convivan los dos annotation processors.

## Testing

- `quarkus-junit5` — `@QuarkusTest`, integra JUnit 5 con el contexto de Quarkus.
- `rest-assured` — testing HTTP fluido contra los endpoints.
- `quarkus-junit5-mockito` — `@InjectMock` para mockear beans CDI dentro de `@QuarkusTest`; Mockito puro (`MockitoExtension`) para unit tests sin contexto Quarkus.
- `quarkus.wiremock` (o `com.github.tomakehurst:wiremock-standalone` con `QuarkusTestResourceLifecycleManager`) — simula el servicio downstream (Product Service) en los tests de Order Service.
- **Dev Services**: Quarkus levanta automáticamente contenedores descartables (Testcontainers) de PostgreSQL y RabbitMQ en `test`/`dev` cuando no hay configuración explícita de conexión.

## Infraestructura y contenedores

- **PostgreSQL 16** — una instancia por servicio con estado (Product Service, Order Service). Notification Service es stateless (no persiste nada, solo consume y loguea).
- **RabbitMQ 3 (management)** — broker de mensajería, exchange/queue para el evento `order-created`.
- **Docker** — cada servicio con su propio `Dockerfile` (multi-stage: build con Maven + imagen runtime `eclipse-temurin:21-jre`).
- **Docker Compose** — orquesta los 4 servicios + 2 Postgres + RabbitMQ en una red común; resolución de servicios por nombre de contenedor (sin Service Discovery adicional).

## Configuración

- `application.properties` por servicio, con prefijos de perfil `%dev.` / `%test.` / (prod = default), siguiendo el mismo patrón que el proyecto de referencia `EP-JAVA-SASF-002`.
- Variables de entorno para todo lo sensible/variable en producción (credenciales de BD, URL de RabbitMQ, URLs de servicios downstream).
- Correlation ID propagado vía header HTTP `X-Correlation-Id`, generado en el borde (Gateway) si no llega, propagado en las llamadas REST salientes y en los mensajes de RabbitMQ, incluido en el MDC de logging.

## Por qué NO están estas tecnologías (decisión explícita, ver `decisiones-iniciales.md`)

Kafka, Kubernetes, Service Discovery (Eureka/Consul), Config Server centralizado, Contract Testing (Pact), Rate Limiting, build nativo GraalVM, MongoDB.
