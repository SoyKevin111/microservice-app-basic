# Qué es (y qué no es) un microservicio

## El problema

Un sistema crece. Un único proceso empieza a mezclar catálogo de productos, pedidos, notificaciones, facturación... Cada cambio, por chico que sea, obliga a recompilar, testear y desplegar TODO el sistema. Un bug en "enviar email" puede tumbar "cobrar un pedido" porque comparten el mismo proceso y memoria.

## Qué es un microservicio

Un microservicio es un proceso independiente que:

1. **Tiene una responsabilidad de negocio acotada** (en este proyecto: Product Service solo sabe de productos y stock; Order Service solo sabe de pedidos).
2. **Se despliega de forma independiente** de los demás — se puede actualizar Product Service sin tocar Order Service.
3. **Tiene su propio almacenamiento de datos** — ver [`database-per-service.md`](../04-datos/database-per-service.md).
4. **Se comunica con otros servicios por la red** (HTTP, mensajería), no por llamadas de método en memoria.

## Dónde se ve esto en el código

- `product-service/`, `order-service/`, `notification-service/`, `api-gateway/`: cuatro proyectos Maven **completamente independientes** (cada uno con su propio `pom.xml`, su propio ciclo de vida, su propio `Dockerfile`). No hay un `pom.xml` padre que los una en un build único — a propósito: se puede compilar/testear/desplegar cada uno sin tocar los demás.
- Cada servicio solo conoce a otro a través de un contrato HTTP o de un evento (JSON), nunca importando clases Java del otro. Ver [`ReservationRequestDTO`](../../order-service/src/main/java/com/microservicelab/order/dto/ReservationRequestDTO.java) — es una copia local del contrato de Product Service, no una dependencia compartida.

## Qué pasaría si no existiera esta separación

Todo el código de Product, Order, Notification y Gateway en un solo proyecto Quarkus: un solo `pom.xml`, un solo JAR, un solo proceso. Cualquier cambio en cómo se calcula el precio de un producto obliga a recompilar y volver a desplegar el módulo de notificaciones también. Un error de memoria en el consumidor de RabbitMQ podría tumbar la API de productos. Eso es exactamente lo que la separación en microservicios evita — al costo de más piezas para operar (ver [`monolito-vs-microservicios.md`](monolito-vs-microservicios.md)).

## Cuándo NO conviene

Para un sistema chico, con un equipo chico, sin necesidad real de escalar partes por separado, un monolito bien organizado (por capas o módulos internos) es más simple de desarrollar, testear y desplegar. Los microservicios agregan complejidad operacional real (más despliegues, más redes, más lugares donde algo puede fallar) — se paga ese costo solo cuando el beneficio de independencia lo justifica.
