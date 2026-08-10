# ADR-003: Sin Service Discovery ni Config Server

## Estado
Aceptado.

## Contexto
Las arquitecturas de microservicios suelen incluir Service Discovery (Eureka/Consul) y un Config Server centralizado. Había que decidir si este proyecto los necesitaba.

## Decisión
No se incluyen. Cada servicio se ubica por nombre de contenedor (Docker Compose) o `localhost:puerto` fijo (dev), y la configuración vive en `application.properties` por servicio, con prefijos de perfil (`%dev`/`%test`/`%prod`).

## Motivo
- **Service Discovery** resuelve "¿en qué IP:puerto está la instancia N de este servicio ahora?" — un problema que existe cuando hay múltiples instancias que aparecen/desaparecen dinámicamente (escalado horizontal, orquestador reasignando contenedores). Este proyecto corre **una instancia fija por servicio**; esa pregunta no existe acá.
- **Config Server centralizado** resuelve "muchos servicios necesitan la misma config y cambia seguido en runtime, sin poder redesplegar cada uno". Con 4 servicios y config que cambia solo al desplegar (no en runtime), un archivo de properties por servicio es más simple y no menos correcto.

Agregar cualquiera de los dos hubiera sido infraestructura sin un problema real que resolver en este contexto — exactamente lo que el proyecto se propuso evitar (ver `context/inicial.md`, regla de no sobre-arquitecturar).

## Consecuencias
- Si el proyecto creciera a múltiples instancias por servicio con escalado dinámico, esta decisión habría que revisarla — ahí Service Discovery sí resolvería un problema real.
- Cambiar una URL de configuración hoy requiere editar `application.properties` (o la variable de entorno en `docker-compose.yml`) y redesplegar ese servicio — aceptable a esta escala, no lo sería con decenas de servicios cambiando config seguido.
