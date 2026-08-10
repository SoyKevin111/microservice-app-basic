# microservice-app — laboratorio de microservicios con Quarkus

Proyecto educativo: 4 microservicios pequeños que demuestran, de forma explícita y progresiva, los conceptos fundamentales de una arquitectura de microservicios. No es una plantilla de producción — es un "libro de aprendizaje" con código funcionando detrás.

**Empezá por `docs/`** — cada decisión técnica y cada patrón implementado tiene su propio documento explicando qué problema resuelve, por qué se eligió así, y dónde está en el código. `docs/00-introduccion/decisiones-iniciales.md` es el contrato arquitectónico completo del proyecto.

## Servicios

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `api-gateway` | 8080 | Punto de entrada único, enruta a los demás servicios |
| `product-service` | 8081 | Catálogo y stock de productos |
| `order-service` | 8082 | Ciclo de vida de pedidos |
| `notification-service` | 8083 | Consume eventos de pedidos confirmados (async) |

## Correr todo con Docker Compose

```bash
docker compose build
docker compose up -d
docker compose ps
```

Probar el flujo completo:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Teclado","description":"Mecanico","price":49.90,"stock":10}'

curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2}'

curl http://localhost:8083/notifications
```

Ver [`docs/07-infraestructura/docker.md`](docs/07-infraestructura/docker.md) para más detalle.

## Correr un servicio en modo desarrollo

Cada servicio es un proyecto Maven independiente:

```bash
cd product-service
./mvnw quarkus:dev
```

Requiere Postgres/RabbitMQ locales fijos en los puertos definidos en `%dev` de cada `application.properties` (o levantarlos con `docker compose up product-db order-db rabbitmq`).

## Correr los tests

```bash
cd product-service && ./mvnw test
cd order-service && ./mvnw test
cd notification-service && ./mvnw test
cd api-gateway && ./mvnw test
```

Requieren Docker corriendo (Dev Services levanta Postgres/RabbitMQ descartables automáticamente).

## Mapa de la documentación

- `docs/00-introduccion/` — qué es esto, decisiones tomadas, stack completo para replicar.
- `docs/01-arquitectura/` — cómo está armado el ecosistema y cada servicio por dentro.
- `docs/02-comunicacion/` — REST síncrono vs eventos asíncronos.
- `docs/03-patrones/` — API Gateway, resiliencia, correlation ID, idempotencia.
- `docs/04-datos/` — database per service, consistencia eventual.
- `docs/06-testing/` — estrategia de testing y por qué no se aplicó TDD formal.
- `docs/07-infraestructura/` — Docker y Docker Compose.
- `docs/08-decisiones/` — ADRs de las decisiones más discutibles.
