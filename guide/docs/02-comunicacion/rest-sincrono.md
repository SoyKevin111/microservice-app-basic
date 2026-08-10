# Comunicación síncrona: REST entre Order Service y Product Service

## El problema

Order Service necesita saber, en el momento de crear un pedido, si hay stock disponible y a qué precio — y necesita descontarlo. Esa información vive en la base de datos de Product Service, a la que Order Service **no tiene acceso directo** (ver [`database-per-service.md`](../04-datos/database-per-service.md)). La única forma de conseguirla es pedírsela por red.

## Qué concepto enseña

Comunicación **síncrona**: quien llama espera la respuesta antes de continuar. Es el modelo más simple de entender (se parece a una llamada de función normal), pero trae un problema nuevo que no existe en memoria: **la llamada puede no volver nunca**, o puede tardar mucho, o el otro servicio puede estar caído. Eso es lo que fuerza a introducir [resiliencia](../03-patrones/resiliencia.md).

## Dónde está implementado

- Contrato: `POST /products/{id}/reservations` en [`ProductResource`](../../product-service/src/main/java/com/microservicelab/product/resource/ProductResource.java).
- Cliente: [`ProductServiceClient`](../../order-service/src/main/java/com/microservicelab/order/client/ProductServiceClient.java), una interfaz de MicroProfile Rest Client — Quarkus genera la implementación HTTP en tiempo de compilación, no hay código de sockets/HTTP escrito a mano.
- Quien la invoca: [`ProductServiceGateway`](../../order-service/src/main/java/com/microservicelab/order/client/ProductServiceGateway.java), envuelta en resiliencia.

## Cómo funciona el flujo

1. Order Service arma un `ReservationRequestDTO(orderId, quantity)` — nótese que es **su propia copia** del contrato, no una clase compartida con Product Service (ver la nota en [`que-es-microservicios.md`](../00-introduccion/que-es-microservicios.md)).
2. Llama a `POST /products/{productId}/reservations`.
3. Product Service responde 201 con el precio unitario, o 409 si no hay stock, o 404 si el producto no existe.
4. Order Service usa esa respuesta para confirmar o fallar el pedido.

## Qué pasaría si no existiera esta llamada

Order Service tendría que "adivinar" el precio y el stock, o Order Service y Product Service tendrían que compartir la misma base de datos (lo cual rompe la independencia de despliegue: un cambio de esquema en una tabla de productos podría romper Order Service sin que nadie lo note hasta producción).

## Alternativas consideradas

- **Mensajería asíncrona para este caso**: no sirve acá porque Order Service necesita el precio/confirmación de stock *antes* de poder decirle al usuario si el pedido se creó o no. Una respuesta que puede tardar segundos/minutos (async) no encaja con "el usuario está esperando la respuesta HTTP de POST /orders".
- **Compartir base de datos**: descartada explícitamente, ver [`database-per-service.md`](../04-datos/database-per-service.md).

## Cuándo NO usar síncrono

Cuando quien llama no necesita la respuesta para continuar (por ejemplo, "avisar que un pedido se creó" no necesita respuesta inmediata de Notification Service) — ahí conviene asíncrono, ver [`comunicacion-asincrona.md`](comunicacion-asincrona.md).
