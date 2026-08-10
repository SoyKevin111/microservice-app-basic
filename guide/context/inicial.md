## Fase 0 — Definición tecnológica y arquitectónica previa

**Antes de comenzar cualquier implementación, NO desarrolles código todavía.**

Primero debes presentar una propuesta inicial del proyecto y realizar conmigo una sesión de definición técnica. El objetivo es que pueda entender y decidir las principales tecnologías, patrones y estrategias que definirán la arquitectura del proyecto.

No debes preguntarme por detalles menores como versiones exactas de librerías, nombres de clases, paquetes o configuraciones específicas. En esta fase solo deben discutirse las **decisiones tecnológicas y arquitectónicas que realmente cambian la forma en que funciona el sistema**.

Para cada decisión:

1. Presenta las alternativas principales.
2. Explica brevemente qué es cada alternativa.
3. Explica qué problema resuelve.
4. Indica sus ventajas y desventajas principales.
5. Explica en qué tipo de escenario sería recomendable.
6. Explica cuál recomendarías para **este proyecto educativo de microservicios y por qué**.
7. Permíteme elegir una opción o aceptar tu recomendación.

No debes asumir automáticamente que una tecnología es necesaria solamente porque sea común en microservicios. Si una herramienta no aporta un concepto relevante para el aprendizaje, debes indicarlo y considerar no utilizarla.

### Decisiones que deben consultarse

#### 1. Arquitectura interna de cada microservicio

Aunque la arquitectura general será **Microservices Architecture**, debes preguntarme cómo estructurar internamente cada servicio.

Por ejemplo:

* Arquitectura por capas.
* Arquitectura hexagonal.
* Clean Architecture.
* Otra alternativa sencilla que consideres adecuada.

Explica brevemente las diferencias y recomienda una opción teniendo en cuenta que el objetivo principal es **aprender microservicios**, no construir una arquitectura empresarial innecesariamente compleja.

También debes explicar qué nivel de abstracción es conveniente para un proyecto educativo.

---

#### 2. Comunicación entre microservicios

Determina qué mecanismos de comunicación se utilizarán:

* HTTP/REST.
* Mensajería/eventos.
* Una combinación de ambos.

Explica la diferencia entre comunicación **síncrona y asíncrona**, cuándo utilizar cada una y qué concepto de microservicios permite aprender.

Si se utilizará un broker, presenta alternativas como:

* Kafka.
* RabbitMQ.

Por ejemplo:

> **Kafka:** orientado principalmente a eventos, streams y grandes volúmenes de mensajes, con persistencia y posibilidad de que múltiples consumidores procesen los eventos.

> **RabbitMQ:** orientado principalmente a mensajería y entrega de mensajes entre productores y consumidores mediante colas y diferentes patrones de routing.

Después recomienda cuál utilizar para este proyecto y explica por qué.

No introduzcas ambos simplemente para demostrar que existen. Si uno es suficiente para enseñar el concepto, utiliza uno.

---

#### 3. Persistencia y bases de datos

Consulta qué estrategia de persistencia utilizar.

Por ejemplo:

* PostgreSQL.
* MongoDB.
* Otra alternativa relevante.

Explica qué tipo de datos y casos de uso favorecen cada opción.

También debes explicar el concepto de:

**Database per Service**

y decidir si cada microservicio tendrá su propia base de datos/esquema o si existe una razón pedagógica para utilizar otra estrategia.

La decisión debe enseñar explícitamente por qué los microservicios normalmente buscan evitar compartir directamente la misma base de datos.

---

#### 4. API Gateway

Determina si el proyecto utilizará un API Gateway.

Explica:

* Qué problema resuelve.
* Qué responsabilidades puede tener.
* Qué ventajas proporciona.
* Cuándo podría no ser necesario.

Después recomienda si debe incluirse en este proyecto y por qué.

---

#### 5. Configuración y descubrimiento de servicios

Consulta si se utilizará:

* Configuración centralizada.
* Service Discovery.
* URLs/configuración estática.
* Alguna solución propia del ecosistema Quarkus.

No agregues Service Discovery o un Config Server únicamente porque sean conceptos conocidos en arquitecturas de microservicios. Primero explica qué problema solucionan y determina si realmente aportan al objetivo educativo del proyecto.

---

#### 6. Resiliencia

Consulta qué mecanismos de resiliencia se desean estudiar.

Por ejemplo:

* Timeout.
* Retry.
* Circuit Breaker.
* Fallback.
* Rate Limiting.

Explica cada uno brevemente y determina cuáles son suficientemente importantes para incluirlos en el proyecto.

No implementes todos por defecto. Selecciona aquellos que permitan comprender claramente qué ocurre cuando un microservicio falla o deja de estar disponible.

---

#### 7. Testing

Antes de desarrollar, define la estrategia de pruebas.

Consulta si se utilizará:

* Unit Testing.
* Integration Testing.
* API/HTTP Testing.
* Contract Testing.
* Testing de comunicación entre microservicios.
* Otros tipos que consideres relevantes.

También debes preguntarme si quiero aplicar **TDD**.

Si se propone TDD, explica:

* Qué es.
* Cómo se aplicaría en este proyecto.
* Qué partes serían buenas candidatas para TDD.
* En qué partes no aportaría demasiado valor.
* Qué diferencia existe entre practicar TDD como herramienta de aprendizaje y utilizarlo como requisito absoluto para todo el proyecto.

No debes imponer TDD en todo el proyecto. La estrategia debe buscar tanto el aprendizaje de testing como el aprendizaje de microservicios.

---

#### 8. Observabilidad

Consulta qué nivel de observabilidad se desea implementar.

Considera conceptos como:

* Logging.
* Correlation ID.
* Health Checks.
* Métricas.
* Distributed Tracing.

Explica qué problema resuelve cada uno y cuáles son realmente necesarios para que pueda comprender cómo se observa y depura un sistema distribuido.

---

#### 9. Contenedores e infraestructura

Consulta qué tecnologías se utilizarán para ejecutar el ecosistema.

Por ejemplo:

* Docker.
* Docker Compose.
* Kubernetes.

Explica brevemente qué problema resuelve cada una.

Para este proyecto educativo, prioriza inicialmente las herramientas que permitan comprender el funcionamiento de los microservicios sin introducir complejidad operacional innecesaria.

Si Kubernetes no es necesario para la primera etapa, no lo conviertas en un requisito inicial. Puede quedar como una etapa posterior de aprendizaje.

---

### Resultado de esta fase

Una vez tomadas las decisiones, genera un documento:

`docs/00-introduccion/decisiones-iniciales.md`

que contenga una tabla similar a:

| Área                 | Alternativas                  | Decisión | Motivo |
| -------------------- | ----------------------------- | -------- | ------ |
| Arquitectura interna | Capas / Hexagonal / Clean     | ...      | ...    |
| Comunicación         | REST / Mensajería / Ambas     | ...      | ...    |
| Broker               | Kafka / RabbitMQ              | ...      | ...    |
| Base de datos        | PostgreSQL / MongoDB          | ...      | ...    |
| API Gateway          | Sí / No                       | ...      | ...    |
| Resiliencia          | ...                           | ...      | ...    |
| Testing              | ...                           | ...      | ...    |
| TDD                  | Sí / No / Parcial             | ...      | ...    |
| Observabilidad       | ...                           | ...      | ...    |
| Contenedores         | Docker / Compose / Kubernetes | ...      | ...    |

Estas decisiones deben considerarse el **contrato arquitectónico inicial del proyecto**.


UNA VEZ RECOPILADO TODO DEL COMO SE HARA EL PROYECTO DE MICROSERVICIOS, TECNOLOGIA, ARQUITECTURA, ETC, LISTAR EL PLAN DEFINITIVO PARA ACEPTAR, RECHAZAR O MODIFICAR.

No comiences el desarrollo hasta completar esta fase y obtener mi aprobación sobre las decisiones principales.