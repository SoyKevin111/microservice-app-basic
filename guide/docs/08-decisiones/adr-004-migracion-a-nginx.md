# ADR-004: Migración del API Gateway de Quarkus a Nginx

## Estado
Aceptado. Reemplaza a [ADR-002](adr-002-gateway-propio-vs-nginx.md).

## Contexto
El proyecto arrancó con un gateway propio en Quarkus (`api-gateway/`, ver ADR-002) para enseñar el concepto de API Gateway con código explícito, sin sumar una tecnología nueva. Ya cumplido ese objetivo pedagógico, se decidió reemplazarlo por la forma más realista y estándar de resolver ruteo de tráfico en microservicios: un reverse proxy externo.

## Decisión
Se elimina el microservicio `api-gateway` (Quarkus) y se reemplaza por **Nginx** como reverse proxy, corriendo como contenedor aparte (`nginx:1.27-alpine`), configurado por [`nginx/nginx.conf`](../../nginx/nginx.conf).

## Motivo
- Nginx es la opción más usada en la industria real para este problema — no tiene sentido seguir manteniendo una reimplementación propia una vez entendido el concepto.
- No consume un proceso JVM más: menos memoria, arranque instantáneo, un binario liviano dedicado a una sola cosa (rutear).
- El comportamiento observable para el cliente externo **no cambia**: mismas rutas (`/api/products`, `/api/orders`), mismo puerto (8080), mismo contrato de error (503 explícito si un servicio downstream no responde), mismo correlation ID propagado.

## Qué se pierde
- El "qué hace cada ruta" ya no está en código Java explícito, sino en sintaxis de configuración de Nginx (`nginx.conf`) — hay que conocer esa sintaxis para entender/modificar el ruteo.
- Se pierde la posibilidad de agregar lógica de negocio en el gateway sin escribir un módulo de Nginx (Lua/OpenResty) o volver a un gateway programable.

## Consecuencias
- Se borra por completo la carpeta `api-gateway/` (código, tests, Dockerfile) — no queda como referencia en el repo, solo documentado en ADR-002 y en este ADR.
- `docker-compose.yml`: el servicio `api-gateway` se reemplaza por `nginx`, montando `nginx.conf` como volumen de solo lectura en vez de buildear una imagen propia.
- Documentación actualizada: [`api-gateway.md`](../03-patrones/api-gateway.md), [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md), [`stack-tecnologico.md`](../00-introduccion/stack-tecnologico.md).
