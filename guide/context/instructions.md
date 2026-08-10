La instrucción debería obligar al agente a seguir una filosofía muy concreta:

Primero enseñar el concepto → luego implementarlo → luego documentar exactamente dónde y por qué se aplicó.

Y evitar el típico proyecto de Internet que mete Kubernetes, Service Mesh, OAuth, Kafka, Redis, API Gateway, Eureka, tracing, Docker, etc., todo de golpe y termina siendo imposible saber qué problema resuelve cada cosa.

Yo estructuraría el prompt en dos grandes partes, exactamente como dices:

1. Aplicación de microservicios

El agente debe construir una aplicación pequeña pero real, usando Quarkus, donde se puedan observar progresivamente:

Qué es un microservicio.
Separación de responsabilidades.
Comunicación HTTP/REST síncrona.
Comunicación asíncrona mediante mensajería.
Kafka/RabbitMQ y cuándo tiene sentido usarlo.
Base de datos por servicio.
API Gateway.
Configuración.
Service discovery, solo si realmente aporta al aprendizaje.
Resiliencia.
Timeouts/retries.
Manejo de errores entre servicios.
Idempotencia.
Transacciones distribuidas y por qué son diferentes.
Consistencia eventual.
Observabilidad.
Logs.
Correlation ID.
Health checks.
Testing de microservicios.
Docker.
Configuración por ambiente.
Despliegue independiente.

Pero sin introducir una tecnología solamente porque "es de microservicios". Cada pieza debe existir porque enseña un concepto.

2. docs/ como "libro de aprendizaje"

Esto me parece incluso más importante que el código.

No sería una documentación tipo:

README.md: ejecuta Docker Compose y luego mvn quarkus:dev.

Sino algo más parecido a un curso construido alrededor del proyecto.

Por ejemplo:

docs/
├── 00-introduccion/
│   ├── que-es-microservicios.md
│   ├── monolito-vs-microservicios.md
│   ├── cuando-usar-microservicios.md
│   └── conceptos-fundamentales.md
│
├── 01-arquitectura/
│   ├── arquitectura-general.md
│   ├── bounded-contexts.md
│   ├── comunicacion-entre-servicios.md
│   ├── bases-de-datos-por-servicio.md
│   └── decisiones-arquitectonicas.md
│
├── 02-comunicacion/
│   ├── rest-sincrono.md
│   ├── comunicacion-asincrona.md
│   ├── kafka.md
│   ├── eventos.md
│   └── cuando-usar-cada-uno.md
│
├── 03-patrones/
│   ├── api-gateway.md
│   ├── saga.md
│   ├── retry.md
│   ├── timeout.md
│   ├── circuit-breaker.md
│   ├── idempotencia.md
│   └── correlation-id.md
│
├── 04-datos/
│   ├── database-per-service.md
│   ├── consistencia-eventual.md
│   ├── transacciones-distribuidas.md
│   └── migraciones.md
│
├── 05-quarkus/
│   ├── estructura-del-proyecto.md
│   ├── configuracion.md
│   ├── rest-client.md
│   ├── messaging.md
│   └── observabilidad.md
│
├── 06-testing/
│   ├── unit-testing.md
│   ├── integration-testing.md
│   ├── contract-testing.md
│   └── testing-entre-servicios.md
│
├── 07-infraestructura/
│   ├── docker.md
│   ├── docker-compose.md
│   └── despliegue.md
│
└── 08-decisiones/
    ├── adr-001-...
    ├── adr-002-...
    └── adr-003-...

Y cada documento debería responder cosas como:

¿Qué problema existe?
¿Qué concepto de microservicios resuelve esto?
¿Por qué se decidió utilizar esta solución?
¿Dónde está implementada en el código?
¿Cómo funciona el flujo?
¿Qué pasaría si no existiera?
¿Qué alternativas existen?
¿Cuándo NO debería utilizarse?

Eso convierte el proyecto en algo mucho más útil para ti.

Y hay algo que yo agregaría al prompt

Que el agente tenga prohibido sobrearquitecturar.

Por ejemplo:

"No introduzcas una tecnología, patrón o componente únicamente porque sea común en arquitecturas empresariales de microservicios. Si una tecnología no aporta un objetivo pedagógico claro, no la agregues."

Y también:

"No ocultes la complejidad detrás de abstracciones innecesarias. Prefiere implementaciones explícitas y fáciles de seguir para un desarrollador que está aprendiendo microservicios."

Incluso podría exigir que cada componente tenga una razón pedagógica:

Componente: Kafka
Concepto que enseña: comunicación asíncrona mediante eventos
Problema que resuelve: desacoplamiento temporal entre servicios
Dónde se usa: Order Service → Notification Service
Por qué está aquí: demostrar comunicación asíncrona

Así, cuando tú abras el proyecto, no tendrás que preguntarte:

"¿Por qué demonios hay Kafka aquí?"

El propio proyecto te lo explica.

Y también haría que el agente construya el proyecto por etapas, no todo de una vez:

Etapa 1 → Microservicios independientes
Etapa 2 → Comunicación REST
Etapa 3 → API Gateway
Etapa 4 → Bases de datos independientes
Etapa 5 → Eventos / Kafka
Etapa 6 → Resiliencia
Etapa 7 → Observabilidad
Etapa 8 → Testing
Etapa 9 → Docker
Etapa 10 → Despliegue

De esa forma puedes estudiar cada evolución y entender por qué la arquitectura fue creciendo.

Sí: entendí exactamente el propósito. Lo que quieres construir es básicamente un "microservices learning laboratory" con Quarkus, donde el proyecto sea pequeño, progresivo, explícito y completamente documentado desde el punto de vista conceptual.

Si quieres, en el siguiente paso puedo armarte el prompt maestro completo, listo para copiar y pegar en un agente de código, incluyendo sus reglas, estructura del repositorio, metodología de desarrollo, documentación, restricciones de complejidad y criterios que debe cumplir cada microservicio.