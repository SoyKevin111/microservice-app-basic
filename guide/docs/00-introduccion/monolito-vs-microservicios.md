# Monolito vs microservicios

| | Monolito (bien modularizado) | Microservicios |
|---|---|---|
| Despliegue | Un solo artefacto, se despliega todo junto | Cada servicio se despliega solo |
| Escalado | Se escala el proceso completo aunque solo una parte lo necesite | Se escala solo el servicio que lo necesita |
| Falla de una parte | Puede tumbar el proceso completo | Puede aislarse (ver [`resiliencia.md`](../03-patrones/resiliencia.md)) |
| Comunicación entre módulos | Llamada de método en memoria (rápida, siempre "disponible") | Llamada de red (HTTP/mensajería): puede fallar, tiene latencia — ver [`rest-sincrono.md`](../02-comunicacion/rest-sincrono.md) |
| Transacciones | Una transacción de BD cubre todo | No hay una transacción que cubra dos servicios — ver [`consistencia-eventual.md`](../04-datos/consistencia-eventual.md) |
| Complejidad operacional | Baja: un proceso, una base de datos | Alta: N procesos, N bases de datos, red, observabilidad distribuida |
| Curva para el equipo | Baja | Alta: hay que razonar sobre fallas parciales, reintentos, idempotencia |

## La transición concreta que enseña este proyecto

Un caso de uso simple — "crear un pedido" — en un monolito sería:

```
crearPedido():
    validar stock          # una consulta SQL en la misma BD
    descontar stock        # un UPDATE en la misma transacción
    guardar pedido         # un INSERT en la misma transacción
    # todo o nada: si algo falla, rollback y listo
```

En microservicios (ver [`OrderService.createOrder`](../../order-service/src/main/java/com/microservicelab/order/service/OrderService.java)) el mismo caso de uso se vuelve:

```
crearPedido():
    guardar pedido PENDING           # transacción propia de Order Service
    llamar a Product Service por HTTP # puede tardar, puede fallar, puede caerse
        si responde bien -> confirmar pedido (otra transacción)
        si falla          -> marcar pedido FAILED (otra transacción)
```

No hay una única transacción que cubra "descontar stock" + "guardar pedido": son dos bases de datos distintas, de dos servicios distintos. Ese es el precio real de los microservicios, y es exactamente lo que fuerza a introducir conceptos como idempotencia, resiliencia y consistencia eventual — no están ahí por moda, están ahí porque el problema cambió de forma.
