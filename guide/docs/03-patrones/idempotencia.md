# Idempotencia

## El problema

Order Service llama a Product Service para reservar stock, y esa llamada tiene **Retry** (ver [`resiliencia.md`](resiliencia.md)): si la primera respuesta no llega a tiempo, Order Service reintenta. Pero, ¿y si la primera llamada **sí llegó** a Product Service, descontó el stock, y lo único que se perdió fue la respuesta (por ejemplo, la conexión se cortó justo al volver)? Un reintento ingenuo descontaría el stock **dos veces** para el mismo pedido.

## Qué concepto enseña

Una operación es **idempotente** cuando ejecutarla una vez o N veces produce el mismo resultado final. Retry sin idempotencia es peligroso: convierte "recuperarse de una falla de red" en "corromper los datos". Por eso, cualquier endpoint que otro servicio vaya a reintentar necesita ser diseñado para tolerar duplicados.

## Dónde está implementado

`POST /products/{id}/reservations` recibe un `orderId` (ver [`StockReservationRequestDTO`](../../product-service/src/main/java/com/microservicelab/product/dto/StockReservationRequestDTO.java)) — no es un dato de negocio adicional, es la **clave de idempotencia**. [`ProductService.reserveStock`](../../product-service/src/main/java/com/microservicelab/product/service/ProductService.java):

```java
var existing = reservationRepository.findByOrderId(dto.getOrderId());
if (existing.isPresent()) {
    // ya se aplicó esta reserva antes: se devuelve el mismo resultado,
    // sin volver a tocar el stock.
    ...
}
// primera vez para este orderId: recién acá se descuenta stock de verdad
```

Existe una tabla (`stock_reservation`) con `order_id` **único** — es el registro de "esta reserva ya se aplicó". Antes de descontar stock, se pregunta si ya existe una reserva para ese `orderId`; si existe, se devuelve el mismo resultado sin tocar el stock de nuevo.

## Por qué no alcanza con una restricción UNIQUE simple en otra tabla

Porque la pregunta no es solo "evitar duplicados en la tabla de reservas", sino "que reintentar la llamada completa (HTTP + lógica) sea seguro". La combinación de: (1) buscar si ya existe reserva para ese `orderId` y (2) si no existe, descontar stock y crear la reserva, dentro de la misma transacción, es lo que hace que un segundo POST con el mismo `orderId` sea un no-op observable (mismo resultado, sin efecto secundario adicional).

## Qué pasaría si no existiera

Cada vez que Order Service reintentara por un timeout (algo que va a pasar, es justamente lo que Retry está diseñado para manejar), existiría el riesgo de descontar stock de más — un bug silencioso, difícil de reproducir, que solo aparece bajo latencia de red real.

## Cuándo no hace falta

En operaciones de solo lectura (GET) la idempotencia es gratis (leer dos veces no cambia nada). Tampoco hace falta en operaciones donde reintentar de más es aceptable o imposible de duplicar por diseño. Se vuelve necesaria específicamente cuando una operación que **modifica estado** puede ser reintentada por el llamador — que es exactamente el caso de cualquier llamada envuelta en `@Retry`.
