# Diagrama de flujo — comunicación entre microservicios

Visual de lo que ya explican [`rest-sincrono.md`](rest-sincrono.md) y [`comunicacion-asincrona.md`](comunicacion-asincrona.md), para verlo de un vistazo.

## 1. Componentes y cómo se conectan

```mermaid
graph LR
    Cliente((Cliente))

    subgraph ecosistema [" "]
        Nginx["nginx<br/>(gateway :8080)"]
        Order["order-service<br/>:8082"]
        Product["product-service<br/>:8081"]
        Notif["notification-service<br/>:8083"]
        OrderDB[(order-db)]
        ProductDB[(product-db)]
        Rabbit{{"RabbitMQ<br/>exchange: order-events (fanout)"}}
    end

    Cliente -- "HTTP /api/*" --> Nginx
    Nginx -- "HTTP sync" --> Order
    Nginx -- "HTTP sync" --> Product
    Order -- "HTTP sync<br/>POST /products/{id}/reservations" --> Product
    Order --- OrderDB
    Product --- ProductDB
    Order -- "publica evento<br/>(async, no espera)" --> Rabbit
    Rabbit -- "entrega a la única<br/>queue suscripta" --> Notif
```

**Nginx nunca toca RabbitMQ.** Solo enruta HTTP. La única pieza que habla con RabbitMQ es Order Service (productor) y Notification Service (consumidor) — Product Service no sabe que RabbitMQ existe.

## 2. Camino feliz: crear un pedido con stock disponible

```mermaid
sequenceDiagram
    participant C as Cliente
    participant N as nginx
    participant O as order-service
    participant P as product-service
    participant R as RabbitMQ
    participant Nt as notification-service

    C->>N: POST /api/orders {productId, quantity}
    N->>O: POST /orders
    O->>O: persist Order(PENDING) [tx propia]
    O->>P: POST /products/{id}/reservations {orderId, quantity}
    Note over O,P: HTTP síncrono — Order espera esta respuesta
    P->>P: valida stock, descuenta,<br/>guarda reserva (idempotente por orderId)
    P-->>O: 201 {unitPrice}
    O->>O: marca Order CONFIRMED [tx propia]
    O-->>N: 201 {id, status: CONFIRMED, totalPrice}
    N-->>C: 201 {id, status: CONFIRMED, totalPrice}
    Note over C: el cliente YA tiene su respuesta acá.<br/>Todo lo de abajo pasa después, no lo bloquea.
    O->>R: publica "order-created" (async, no espera respuesta)
    R->>Nt: entrega el mensaje
    Nt->>Nt: loguea notificación simulada
```

Punto clave: la respuesta al cliente (línea "201 CONFIRMED") sale **antes** de que Notification Service se entere de nada. El evento a RabbitMQ es un aviso interno posterior, no parte de la respuesta HTTP.

## 3. Camino de falla: Product Service no responde

```mermaid
sequenceDiagram
    participant C as Cliente
    participant O as order-service
    participant P as product-service

    C->>O: POST /orders
    O->>O: persist Order(PENDING)
    O->>P: POST /products/{id}/reservations
    Note over O,P: timeout (2s)
    O->>P: retry #1
    Note over O,P: falla
    O->>P: retry #2
    Note over O,P: falla
    O->>P: retry #3
    Note over O,P: falla
    Note over O: Circuit Breaker cuenta las fallas.<br/>Fallback se dispara.
    O->>O: marca Order FAILED [tx propia]
    O-->>C: 503 Service Unavailable
```

Acá **nunca se publica nada a RabbitMQ** — `publishOrderCreatedEvent` solo se llama si el pedido quedó `CONFIRMED` (ver [`OrderService.java:90`](../../order-service/src/main/java/com/microservicelab/order/service/OrderService.java#L90)). Notification Service ni se entera de que existió el intento.

## 4. RabbitMQ en detalle — por qué es más simple que un ejemplo típico de 3 colas

Un diagrama "de manual" muestra un exchange enrutando a varias colas (email, inventory, billing) con un consumidor cada una. **Este proyecto no hace eso** — hay un solo exchange, una sola cola, un solo consumidor:

```mermaid
graph LR
    O["order-service<br/>(productor)"] -- "Emitter&lt;String&gt;.send(json)" --> EX{{"exchange: order-events<br/>tipo: fanout"}}
    EX -- "fanout = copia el mensaje<br/>a TODAS las colas atadas" --> Q["queue:<br/>notification-service.order-events"]
    Q --> Nt["notification-service<br/>@Incoming('order-events')"]
```

- **Productor**: [`OrderService.publishOrderCreatedEvent`](../../order-service/src/main/java/com/microservicelab/order/service/OrderService.java#L102) — serializa el evento a JSON a mano y lo manda por el `Emitter`.
- **Exchange fanout**: reparte el mensaje a todas las colas atadas a él. Con una sola cola atada, en la práctica se ve como "punto a punto" — pero si mañana se agrega un segundo consumidor (por ejemplo, un servicio de analítica), alcanza con que declare **su propia cola** atada al mismo exchange `order-events`, sin tocar una línea de Order Service. Esa es la ventaja real de fanout sobre llamar directo por HTTP a cada consumidor.
- **Consumidor**: `OrderNotificationConsumer.onOrderCreated` en `notification-service`, con su propia cola `notification-service.order-events` (ver `application.properties` de ese servicio).

Si el ejemplo de 3 colas (email/inventory/billing) te sirve como referencia mental: sería el mismo patrón fanout, pero con 3 colas atadas al exchange en vez de 1 — cada consumidor con su propia cola, cada uno recibe **una copia completa** del mismo mensaje, no se lo reparten.
