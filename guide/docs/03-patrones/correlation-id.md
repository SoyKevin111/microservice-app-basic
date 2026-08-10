# Correlation ID

## El problema

Un pedido pasa por Gateway → Order Service → Product Service, y opcionalmente dispara un evento que llega a Notification Service. Cada uno de esos 4 servicios escribe sus propios logs, en su propia consola/archivo. Si algo sale mal, ¿cómo encontrás **todas** las líneas de log de ese pedido específico, repartidas en 4 lugares distintos?

## Qué concepto enseña

Un identificador único generado al principio de una operación (en el borde del sistema, normalmente el Gateway) que se propaga **sin cambiar** a través de todas las llamadas que esa operación dispara — HTTP saliente, mensajes de eventos — y aparece en cada línea de log. Es la herramienta básica para depurar un sistema distribuido: convierte "logs sueltos en 4 lugares" en "una historia completa filtrando por un id".

## Dónde está implementado

Cada servicio HTTP tiene su propio `CorrelationIdFilter` (código duplicado a propósito, ver [`que-es-microservicios.md`](../00-introduccion/que-es-microservicios.md)):

- **Entrada** (`ContainerRequestFilter`): lee el header `X-Correlation-Id`; si no vino (típicamente porque este servicio es el primer punto de entrada), genera uno nuevo con `UUID.randomUUID()`. Lo guarda en el **MDC** (`org.jboss.logging.MDC`), que es lo que hace que aparezca automáticamente en cada línea de log de esa request — ver `%X{correlationId}` en cada `application.properties`.
- **Salida** (`ContainerResponseFilter`): devuelve el mismo id en la respuesta HTTP, y limpia el MDC.
- **Propagación hacia otros servicios**: [`CorrelationIdClientFilter`](../../order-service/src/main/java/com/microservicelab/order/filter/CorrelationIdClientFilter.java) (en Order Service y en el Gateway) lee el valor del MDC y lo agrega como header a cada llamada saliente del REST Client — así el mismo id que generó el Gateway llega hasta Product Service.

## Ejemplo real (de una corrida de test)

```
[correlationId=d4bfe518-...] Publicando order-created para pedido 1
[correlationId=d4bfe518-...] Connection with RabbitMQ broker established for channel `order-events`
```
El mismo id conecta la creación del pedido en Order Service con la publicación del evento, y aparecería también en los logs de Product Service (la reserva de stock) y de Notification Service (la notificación consumida) para esa misma operación.

## Qué pasaría si no existiera

Para depurar "¿por qué falló el pedido #348?" habría que buscar manualmente por timestamp aproximado en 4 consolas de log distintas, adivinando qué líneas corresponden a la misma request — inviable ni bien el sistema tiene tráfico concurrente real.

## Cuándo no hace falta

En un monolito no hace falta: todo el flujo está en el mismo proceso y el mismo log. El correlation ID es específicamente una respuesta al problema que introduce **distribuir** el sistema.
