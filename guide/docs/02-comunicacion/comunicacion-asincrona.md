# Comunicación asíncrona: RabbitMQ entre Order Service y Notification Service

## El problema

Cuando un pedido se confirma, hay que avisarle a alguien (simulado: Notification Service) para que mande un email/SMS. Pero Order Service **no debería esperar** a que ese aviso se procese para responderle al cliente que su pedido fue creado — enviar una notificación no es parte de "crear el pedido", es una consecuencia de que el pedido se creó.

## Qué concepto enseña

Comunicación **asíncrona basada en eventos**: el productor (Order Service) publica un hecho que ya ocurrió ("order-created") y sigue con lo suyo sin esperar a que nadie lo procese. El/los consumidores (Notification Service) lo procesan cuando pueden, a su propio ritmo. Esto **desacopla en el tiempo** a los dos servicios: si Notification Service está caído, Order Service igual puede seguir creando pedidos (el mensaje queda en la cola de RabbitMQ esperando).

Esto es lo opuesto al acoplamiento temporal de [REST síncrono](rest-sincrono.md): ahí, si Product Service está caído, Order Service literalmente no puede confirmar el pedido. Acá, si Notification Service está caído, Order Service ni se entera.

## Por qué RabbitMQ (y no Kafka)

Ver la fila "Broker" en [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md): el objetivo es enseñar el concepto de desacople async, no operar una plataforma de streaming de eventos. RabbitMQ (colas + exchange) tiene menos conceptos previos que Kafka (particiones, offsets, consumer groups) para llegar al mismo aprendizaje.

## Dónde está implementado

- Productor: [`OrderService.publishOrderCreatedEvent`](../../order-service/src/main/java/com/microservicelab/order/service/OrderService.java), usando un `Emitter<OrderCreatedEvent>` inyectado por canal (`@Channel("order-events")`).
- Configuración del canal saliente: `order-service/src/main/resources/application.properties` (`mp.messaging.outgoing.order-events.*`), exchange tipo **fanout** llamado `order-events`.
- Consumidor: [`OrderNotificationConsumer`](../../notification-service/src/main/java/com/microservicelab/notification/messaging/OrderNotificationConsumer.java), un método anotado `@Incoming("order-events")` — Quarkus lo invoca automáticamente por cada mensaje.

## Por qué el evento se duplica como clase en ambos servicios

`OrderCreatedEvent` existe como código Java **en los dos servicios**, con los mismos campos. No se comparte una librería. El contrato real entre los dos servicios es el **JSON que viaja por RabbitMQ**, no una clase Java — compartir una librería de eventos acoplaría el build de ambos servicios (un cambio en la librería obligaría a recompilar y redesplegar los dos juntos), justo lo que la separación en microservicios busca evitar.

## Qué pasaría si esto fuera síncrono

Order Service tendría que llamar por HTTP a Notification Service (y a cualquier otro futuro consumidor) antes de responderle al cliente. Si mañana se agrega un tercer consumidor (por ejemplo, un servicio de analítica), Order Service tendría que conocerlo y llamarlo también — cada nuevo consumidor acopla más al productor. Con eventos, Order Service no sabe (ni le importa) cuántos consumidores hay.

## Cuándo NO usar asíncrono

Cuando quien llama necesita el resultado para decidir qué responderle al cliente (ver [`rest-sincrono.md`](rest-sincrono.md)), o cuando la simplicidad de depurar un flujo síncrono pesa más que el desacople (los sistemas basados en eventos son más difíciles de rastrear end-to-end — por eso importa tanto el [correlation ID](../03-patrones/correlation-id.md)).
