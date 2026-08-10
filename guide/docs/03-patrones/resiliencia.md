# Resiliencia: Timeout, Retry, Circuit Breaker, Fallback

## El problema

Order Service depende de una llamada de red a Product Service para confirmar un pedido. En memoria (monolito) eso nunca "no responde"; por red sí: puede tardar mucho, puede fallar una vez y funcionar la siguiente, o puede estar completamente caído durante minutos. Sin manejar esto explícitamente, un Product Service lento dejaría a Order Service colgado indefinidamente, y un Product Service caído generaría reintentos infinitos que empeoran la situación.

## Los 4 mecanismos, qué problema resuelve cada uno

| Mecanismo | Qué resuelve | Qué pasa si no existiera |
|---|---|---|
| **Timeout** | No esperar indefinidamente una respuesta | Un hilo de Order Service podría quedar bloqueado para siempre por cada request colgada, agotando el pool de hilos |
| **Retry** | Fallos transitorios (un paquete perdido, un GC pause momentáneo) se resuelven solos en el segundo intento | Un fallo de un instante tumbaría un pedido que hubiera funcionado perfectamente medio segundo después |
| **Circuit Breaker** | Si Product Service está realmente caído, dejar de insistir por un rato en vez de bombardearlo con reintentos | Cada pedido nuevo seguiría reintentando 3 veces contra un servicio que ya sabemos que no responde, desperdiciando tiempo y agravando la carga sobre un servicio que intenta recuperarse |
| **Fallback** | Dar una respuesta controlada (pedido FAILED, 503 explícito) en vez de propagar un error crudo/no manejado | El cliente vería un 500 genérico sin explicación, y el pedido podría quedar en un estado inconsistente |

## Dónde está implementado

Los cuatro juntos, en un solo método: [`ProductServiceGateway.reserveStock`](../../order-service/src/main/java/com/microservicelab/order/client/ProductServiceGateway.java):

```java
@Timeout(2000)
@Retry(maxRetries = 3, delay = 200, abortOn = OrderException.class)
@CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 5000)
@Fallback(fallbackMethod = "reserveStockFallback", skipOn = OrderException.class)
public ReservationResponseDTO reserveStock(Long orderId, Long productId, int quantity) { ... }
```

## Un detalle importante: no todo fallo se reintenta igual

Si Product Service responde **409 (sin stock)** o **404 (no existe)**, eso es un rechazo de negocio, no una falla transitoria — reintentarlo no cambiaría nada (el stock no va a aparecer solo). Por eso el código traduce esos casos a `OrderException` y los marca con `abortOn`/`skipOn` para que **no** pasen por Retry ni por Fallback: se propagan directo como el error de negocio que son. Solo las fallas de infraestructura reales (timeout, conexión rechazada, 5xx) entran en el ciclo completo Retry → CircuitBreaker → Fallback. Ver los tests en [`OrderResourceIntegrationTest`](../../order-service/src/test/java/com/microservicelab/order/resource/OrderResourceIntegrationTest.java), que verifican ambos caminos con WireMock.

## Por qué esto vive en un bean separado (`ProductServiceGateway`) y no en `OrderService`

Las anotaciones de fault tolerance son interceptores CDI. Si `OrderService` llamara a un método `this.algo()` anotado dentro de sí mismo, el interceptor **no se activa** (self-invocation) — Java no pasa por el proxy de Arc cuando un objeto se llama a sí mismo. Por eso la llamada resiliente vive en un bean CDI aparte, y `OrderService` lo inyecta y lo llama como colaborador externo.

## Por qué no Rate Limiting acá

Rate Limiting protege a **quien recibe** tráfico de que lo saturen — es un problema distinto ("no dejes que me llamen demasiado seguido"), no resiliencia ante la caída de un servicio del que dependo. Ver la fila correspondiente en [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md).
