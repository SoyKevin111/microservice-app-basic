# ADR-002: Gateway propio en Quarkus, con Nginx documentado como alternativa

## Estado
**Superseded por [ADR-004](adr-004-migracion-a-nginx.md).** El microservicio `api-gateway` fue reemplazado por Nginx. Este documento queda como registro histórico de por qué se empezó con un gateway propio.

## Contexto
Se necesita un punto de entrada único para el ecosistema (ver [`api-gateway.md`](../03-patrones/api-gateway.md)). Las opciones típicas son un gateway externo (Nginx, Kong, Traefik) o un servicio propio.

## Decisión
Gateway propio, escrito en Quarkus, como componente principal. Se documenta un equivalente en Nginx como alternativa válida, sin implementarla.

## Motivo
Un gateway externo es la opción más común en producción real y no consume un proceso JVM extra — pero es configuración declarativa en otro lenguaje/producto, y no enseña nada nuevo sobre Quarkus ni sobre cómo se resuelve el ruteo a nivel de código. Un gateway propio, en el mismo stack que el resto del proyecto, deja el "qué hace cada ruta" explícito en Java, consistente con la regla del proyecto de preferir implementaciones explícitas sobre abstracciones ocultas detrás de configuración de un tercero.

## Consecuencias
- El Gateway es un componente más para mantener y desplegar (otro `Dockerfile`, otro proceso) en vez de una config declarativa.
- No se obtienen gratis features avanzadas de un gateway maduro (rate limiting, cacheo, TLS termination) — si se necesitaran, habría que implementarlas a mano o reconsiderar esta decisión.
- Queda documentado en [`api-gateway.md`](../03-patrones/api-gateway.md) cómo se vería la alternativa con Nginx, para quien quiera comparar ambos enfoques.
