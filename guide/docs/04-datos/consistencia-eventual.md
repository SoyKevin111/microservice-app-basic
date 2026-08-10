# Transacciones distribuidas, consistencia eventual, y por qué son distintas de una transacción de BD

## El problema

En un monolito, "crear pedido" sería una única transacción SQL: `BEGIN; descontar stock; insertar pedido; COMMIT;`. Si algo falla, `ROLLBACK` deshace todo — o pasó completo, o no pasó nada.

En microservicios, "descontar stock" vive en la base de datos de Product Service y "guardar el pedido" vive en la base de datos de Order Service. **No existe una transacción SQL que abarque las dos bases a la vez.** No es una limitación técnica que se pueda resolver con más esfuerzo — es una consecuencia directa de [Database per Service](database-per-service.md): dos bases de datos distintas no pueden participar en la misma transacción ACID sin un protocolo de transacciones distribuidas (2PC) que casi ningún sistema real usa hoy, porque bloquea recursos entre servicios y mata la disponibilidad.

## Qué hace este proyecto en vez de una transacción distribuida

Un patrón de **pasos compensables**, versión reducida de Saga:

1. Order Service guarda el pedido en estado `PENDING` (transacción propia, ya comprometida).
2. Llama a Product Service para reservar stock (fuera de cualquier transacción de BD — es una llamada HTTP).
3. Según el resultado:
   - Éxito → una segunda transacción propia marca el pedido `CONFIRMED`.
   - Fallo → una segunda transacción propia marca el pedido `FAILED` (no hay nada que "compensar" del lado de Product Service porque, si falló, el stock nunca se llegó a descontar — ver [idempotencia.md](../03-patrones/idempotencia.md)).

Ver [`OrderService.createOrder`](../../order-service/src/main/java/com/microservicelab/order/service/OrderService.java).

## Por qué son dos transacciones separadas, no una

Si todo el método `createOrder` fuera una única `@Transactional`, cualquier excepción (incluyendo "Product Service no respondió") haría rollback de **todo**, incluyendo el registro `PENDING` inicial — perdiendo el rastro de que el pedido se intentó. Al separar en dos transacciones independientes (`QuarkusTransaction.requiringNew()`), el estado `FAILED` queda persistido como registro auditable, aunque la operación de negocio haya fallado.

## Consistencia eventual, en este proyecto

Entre el momento en que Order Service confirma el pedido y el momento en que Notification Service procesa el evento y "notifica", hay una ventana de tiempo donde el sistema está en un estado transitorio: el pedido ya existe como `CONFIRMED`, pero la notificación todavía no se envió. Eso es consistencia eventual: el sistema converge al estado correcto, pero no instantáneamente ni de forma atómica entre servicios. Es aceptable acá porque nadie necesita que la notificación sea simultánea a la confirmación del pedido.

## Qué pasaría si se ignorara esto

El error típico es tratar una llamada entre microservicios como si fuera tan confiable y atómica como una transacción SQL local — y no manejar el caso "se guardó la mitad". Eso deja datos inconsistentes sin ningún registro de que algo quedó a medias, mucho más difícil de diagnosticar que un simple rollback.

## Cuándo esto no alcanza

Para flujos con más de dos pasos que si fallan a mitad de camino necesitan **deshacer** pasos anteriores ya aplicados (no solo marcar como fallido), se necesita una Saga completa con pasos de compensación explícitos por cada paso. Este proyecto tiene un solo paso externo (reservar stock), así que no hace falta esa maquinaria — se documenta la idea para cuando el flujo crezca.
