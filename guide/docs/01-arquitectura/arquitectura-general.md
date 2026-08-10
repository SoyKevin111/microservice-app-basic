# Arquitectura general del ecosistema

## Los 3 microservicios + el gateway, y por qué existen

| Pieza | Responsabilidad | Por qué es un servicio aparte |
|---|---|---|
| **product-service** | Dueño del catálogo y del stock | Otro equipo/otro ritmo de cambio que "pedidos"; el stock es un recurso que necesita consistencia propia (ver idempotencia) |
| **order-service** | Dueño del ciclo de vida de un pedido | Orquesta la creación de pedidos, pero no conoce el detalle interno de cómo Product Service guarda sus datos |
| **notification-service** | Reacciona a pedidos confirmados | No necesita saber nada de cómo se crea un pedido, solo reacciona a un evento — por eso es 100% asíncrono y sin base de datos propia |
| **nginx** (gateway) | Punto de entrada único para el cliente externo | No es un microservicio propio, es un reverse proxy externo. Ver [`api-gateway.md`](../03-patrones/api-gateway.md) y [`adr-004-migracion-a-nginx.md`](../08-decisiones/adr-004-migracion-a-nginx.md) |

## Flujo end-to-end: crear un pedido

```
Cliente
  │  POST /api/orders  {productId, quantity}
  ▼
Nginx (gateway)  ──(genera/propaga X-Correlation-Id)──▶  Order Service
                                                          │
                                                          │ 1. persiste Order(PENDING)
                                                          │
                                                          │ 2. POST /products/{id}/reservations
                                                          │    (síncrono, con Timeout/Retry/CircuitBreaker/Fallback)
                                                          ▼
                                                    Product Service
                                                          │ descuenta stock (idempotente por orderId)
                                                          │ devuelve unitPrice
                                                          ▼
                                                    Order Service
                                                          │ 3. marca Order CONFIRMED (o FAILED si el paso 2 falló)
                                                          │ 4. si CONFIRMED: publica evento "order-created" a RabbitMQ
                                                          ▼
                                                    RabbitMQ (exchange fanout order-events)
                                                          ▼
                                                Notification Service
                                                          │ consume el evento, loguea la notificación simulada
```

Cada flecha "servicio → servicio" es una decisión documentada aparte:
- Nginx → Order/Product: ver [`api-gateway.md`](../03-patrones/api-gateway.md)
- Order → Product (síncrono): ver [`rest-sincrono.md`](../02-comunicacion/rest-sincrono.md) y [`resiliencia.md`](../03-patrones/resiliencia.md)
- Order → RabbitMQ → Notification (asíncrono): ver [`comunicacion-asincrona.md`](../02-comunicacion/comunicacion-asincrona.md)

## Por qué no hay Service Discovery

Cada servicio corre como **una única instancia fija** (en dev: puerto fijo en localhost; en docker-compose: nombre de contenedor fijo en la red de Compose). Nada escala horizontalmente en este proyecto ni las direcciones cambian en runtime. Un Service Discovery (Eureka/Consul) resuelve el problema de "¿en qué IP:puerto está corriendo AHORA la instancia N de este servicio?" — acá esa pregunta no existe, así que agregar esa pieza sería infraestructura sin problema real que resolver. Ver la fila correspondiente en [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md).
