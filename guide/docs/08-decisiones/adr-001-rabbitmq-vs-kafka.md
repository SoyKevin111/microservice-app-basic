# ADR-001: RabbitMQ en vez de Kafka para el evento order-created

## Estado
Aceptado.

## Contexto
Order Service necesita avisarle a Notification Service (y potencialmente a más consumidores futuros) que un pedido se confirmó, sin bloquear la respuesta HTTP al cliente. Se evaluaron Kafka y RabbitMQ como brokers.

## Decisión
RabbitMQ, con un exchange fanout (`order-events`) y una cola por consumidor.

## Alternativas consideradas

**Kafka**: log distribuido particionado, pensado para altos volúmenes de eventos, replay de historial, y múltiples consumer groups leyendo el mismo stream independientemente. Requiere entender particiones, offsets, consumer groups — conceptos propios que no son necesarios para el objetivo de este proyecto (enseñar desacople async, no operar una plataforma de streaming).

**RabbitMQ**: modelo de colas + exchanges con distintos patrones de routing (direct/topic/fanout). Mental model más simple: un mensaje se enruta a una o más colas, un consumidor lo procesa, listo.

## Motivo
El objetivo pedagógico es "comunicación asíncrona basada en eventos, desacoplada en el tiempo" — ese concepto se enseña igual de bien con RabbitMQ, con menos infraestructura y menos conceptos previos. Ver [`comunicacion-asincrona.md`](../02-comunicacion/comunicacion-asincrona.md).

## Consecuencias
- Si en el futuro se necesitara replay de eventos históricos, o múltiples consumer groups procesando el mismo stream de forma independiente con offsets propios, habría que migrar a Kafka — RabbitMQ no lo ofrece de forma nativa.
- La API de Quarkus (`@Incoming`/`@Outgoing`, SmallRye Reactive Messaging) es prácticamente la misma para ambos conectores, así que el código de negocio (`OrderService`, `OrderNotificationConsumer`) no tendría que cambiar mucho si se migrara — solo la configuración de conexión y algunos detalles de exchange/topic.
