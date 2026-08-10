# API Gateway

## El problema

Sin gateway, un cliente externo tendría que conocer las direcciones de Product Service, Order Service, etc. por separado, y manejar CORS/routing/agregación él mismo. Cada vez que se agrega o mueve un servicio, todos los clientes tendrían que actualizarse.

## Qué resuelve

Un único punto de entrada que:
- Enruta cada request al servicio interno correspondiente.
- Oculta la topología interna del ecosistema (el cliente no sabe ni le importa que existan 4 servicios).
- Es el lugar natural para poner cross-cutting concerns comunes (acá: generación/propagación del [correlation ID](correlation-id.md)).

## Por qué gateway propio en Quarkus (y no Nginx/Kong)

Ver [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md): un gateway externo (Nginx, Kong) es más simple para "solo enrutar" y es lo más común en la industria real — se documenta como alternativa válida más abajo — pero un gateway propio en el mismo stack (Quarkus) enseña el concepto sin sumar una tecnología nueva, y deja explícito en código Java qué hace cada ruta, en vez de esconderlo en un archivo de configuración de un producto externo.

## Dónde está implementado

- [`ProductGatewayResource`](../../api-gateway/src/main/java/com/microservicelab/gateway/resource/ProductGatewayResource.java) y [`OrderGatewayResource`](../../api-gateway/src/main/java/com/microservicelab/gateway/resource/OrderGatewayResource.java): reciben la request, la reenvían al servicio interno vía REST Client, y devuelven el mismo status/body que respondió el downstream (ver [`ResponseRelay`](../../api-gateway/src/main/java/com/microservicelab/gateway/resource/ResponseRelay.java)).
- El Gateway **no interpreta el negocio** de cada servicio: pasa el JSON de entrada/salida tal cual (`String`), sin mapear a DTOs de dominio. Su responsabilidad es enrutar, no entender.
- [`DownstreamUnavailableExceptionMapper`](../../api-gateway/src/main/java/com/microservicelab/gateway/exception/DownstreamUnavailableExceptionMapper.java): si un servicio interno está inalcanzable, el Gateway responde 503 explícito en vez de un 500 genérico.

## Alternativa documentada: Nginx (o cualquier gateway externo)

Un `nginx.conf` equivalente para las mismas dos rutas se vería, conceptualmente, así:

```nginx
location /api/products/ {
    proxy_pass http://product-service:8081/products/;
}
location /api/orders/ {
    proxy_pass http://order-service:8082/orders/;
}
```

Ventajas de esa alternativa: no consume un proceso JVM más, es la opción más usada en producción real, soporta features avanzadas (rate limiting, TLS termination, caching) sin escribir código. Desventaja para este proyecto: es configuración declarativa fuera del código Java, no enseña nada nuevo de Quarkus/microservicios, y esconde el "qué pasa realmente" en sintaxis de otro producto — por eso se dejó documentada como alternativa, no implementada.

## Cuándo NO hace falta

Con un solo servicio, o cuando todos los clientes pueden conocer y llamar directo a cada servicio sin problema (por ejemplo, servicios internos que se llaman entre sí, como Order → Product, que **no** pasan por el Gateway en este proyecto — el Gateway es solo la puerta de entrada externa).
