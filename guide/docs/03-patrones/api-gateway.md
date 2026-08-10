# API Gateway

## El problema

Sin gateway, un cliente externo tendría que conocer las direcciones de Product Service, Order Service, etc. por separado, y manejar CORS/routing/agregación él mismo. Cada vez que se agrega o mueve un servicio, todos los clientes tendrían que actualizarse.

## Qué resuelve

Un único punto de entrada que:
- Enruta cada request al servicio interno correspondiente.
- Oculta la topología interna del ecosistema (el cliente no sabe ni le importa cuántos servicios hay atrás).
- Es el lugar natural para poner cross-cutting concerns comunes (acá: generación/propagación del [correlation ID](correlation-id.md)).

## Implementación actual: Nginx

El gateway es **Nginx**, corriendo como reverse proxy externo — no un microservicio propio. Ver [`nginx/nginx.conf`](../../nginx/nginx.conf) y el servicio `nginx` en [`docker-compose.yml`](../../docker-compose.yml).

Esto reemplaza a una primera versión del proyecto donde el gateway era un microservicio Quarkus propio (`api-gateway/`). Ver [`adr-004-migracion-a-nginx.md`](../08-decisiones/adr-004-migracion-a-nginx.md) para el porqué del cambio — en resumen: Nginx como reverse proxy externo es la forma más realista y estándar de resolver este problema en la industria, y el gateway propio ya había cumplido su propósito pedagógico (mostrar el concepto en código explícito) durante la primera etapa del proyecto.

## Cómo funciona el ruteo

```nginx
location ~ ^/api/products(/.*)?$ {
    proxy_pass http://product-service:8081/products$1$is_args$args;
    ...
}
location ~ ^/api/orders(/.*)?$ {
    proxy_pass http://order-service:8082/orders$1$is_args$args;
    ...
}
```

`/api/products/1` → `product-service:8081/products/1`. El prefijo `/api` es solo el namespace público, no existe en los servicios internos.

## Correlation ID

Nginx no tiene un CDI/filtro como el gateway en Quarkus, pero el mismo comportamiento se logra con una directiva `map`: si el cliente no manda `X-Correlation-Id`, se usa el `$request_id` interno de nginx (un id único por request, generado automáticamente) como reemplazo, y se propaga a los servicios internos y de vuelta en la respuesta. Ver [`correlation-id.md`](correlation-id.md).

## Manejo de errores downstream

Si Product Service u Order Service no responden, nginx devuelve 502/504 por defecto. Se interceptan con `proxy_intercept_errors` y se traducen a un 503 con el mismo formato JSON que usaba el gateway en Quarkus, para no romper el contrato que ya consumían los clientes.

## Cuándo NO hace falta

Con un solo servicio, o cuando todos los clientes pueden conocer y llamar directo a cada servicio sin problema (por ejemplo, servicios internos que se llaman entre sí, como Order → Product, que **no** pasan por el gateway en este proyecto — es solo la puerta de entrada externa).
