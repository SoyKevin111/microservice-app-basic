# Estrategia de testing

## Los 3 niveles usados, y qué prueba cada uno

| Nivel | Herramienta | Qué prueba | Ejemplo |
|---|---|---|---|
| Unit | JUnit 5 + Mockito puro (`MockitoExtension`), sin contexto Quarkus | Lógica de negocio aislada, con dependencias mockeadas | [`ProductServiceTest`](../../product-service/src/test/java/com/microservicelab/product/service/ProductServiceTest.java), [`ProductServiceGatewayTest`](../../order-service/src/test/java/com/microservicelab/order/client/ProductServiceGatewayTest.java) |
| Integration | `@QuarkusTest` + RestAssured, contra BD real (Dev Services levanta Postgres/RabbitMQ descartables vía Testcontainers) | El flujo HTTP completo: resource → service → repository → BD | [`ProductResourceIntegrationTest`](../../product-service/src/test/java/com/microservicelab/product/resource/ProductResourceIntegrationTest.java) |
| Comunicación entre microservicios | `@QuarkusTest` + WireMock simulando el servicio downstream | Que Order Service maneje correctamente las respuestas (y fallas) de Product Service sin necesitar levantar Product Service de verdad | [`OrderResourceIntegrationTest`](../../order-service/src/test/java/com/microservicelab/order/resource/OrderResourceIntegrationTest.java) + [`WireMockProductServiceResource`](../../order-service/src/test/java/com/microservicelab/order/test/WireMockProductServiceResource.java) |

## Por qué WireMock y no levantar Product Service real en los tests de Order Service

Si los tests de Order Service dependieran de tener Product Service corriendo, dejarían de ser tests de Order Service y pasarían a ser tests de integración de todo el ecosistema — lentos, frágiles (fallan si Product Service tiene un bug no relacionado), y difíciles de usar para simular escenarios específicos como "Product Service devuelve 409" o "Product Service no responde nunca" (necesarios para probar [resiliencia](../03-patrones/resiliencia.md)). WireMock permite fijar exactamente esas respuestas por test.

## Por qué no Contract Testing (Pact)

Contract Testing verifica que las expectativas del consumidor (Order Service, sobre la forma del JSON que espera de Product Service) y las del productor (Product Service, sobre qué realmente devuelve) coincidan, sin tener que levantar ambos servicios juntos — usando un "broker" central de contratos. Es valioso cuando muchos equipos consumen la misma API y cambia seguido. Acá el contrato es chico, estable y lo mantiene la misma persona (vos) en los dos lados — agregar la infraestructura de un Pact broker no enseña un concepto nuevo que valga ese costo en este proyecto. Queda documentado como la pieza que faltaría si esto creciera a un equipo grande con muchos consumidores.

## TDD: por qué no se aplicó formalmente acá

Se decidió explícitamente no exigir TDD (rojo-verde-refactor antes de cada línea de código) durante el desarrollo — ver la fila correspondiente en [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md). Esta sección explica **cómo se habría visto** si se hubiera aplicado desde el principio, para que el aprendizaje de TDD no se pierda solo porque no se practicó en el código real.

### Qué es TDD

Un ciclo corto y repetido:
1. **Rojo**: escribir un test que describe el comportamiento deseado, que falla porque el código todavía no existe.
2. **Verde**: escribir el código mínimo necesario para que el test pase.
3. **Refactor**: mejorar el código (sin cambiar comportamiento) ahora que hay un test que lo protege.

### Cómo se habría aplicado acá — ejemplo concreto con `ProductService.reserveStock`

Antes de escribir la implementación real, el ciclo hubiera sido:

1. Rojo: escribir `reserveStock_lanzaConflict_cuandoStockInsuficiente()` esperando que, con stock=2 y se pide 5, se lance `ProductException` con status 409 — el método ni siquiera existe todavía, el test falla al compilar/ejecutar.
2. Verde: escribir la versión más simple posible de `reserveStock` que solo cubra ese caso (sin idempotencia todavía).
3. Rojo de nuevo: escribir `reserveStock_esIdempotente_cuandoOrderIdYaFueReservado()` — falla, porque la versión mínima anterior no contempla reservas repetidas.
4. Verde: agregar la consulta a `StockReservationRepository` antes de descontar stock.
5. Refactor: una vez con ambos tests en verde, limpiar el método (extraer las excepciones a factory methods como `ProductException.notFound(id)`, etc.) con la confianza de que los tests avisan si algo se rompe.

Los tests que efectivamente quedaron en [`ProductServiceTest`](../../product-service/src/test/java/com/microservicelab/product/service/ProductServiceTest.java) son, de hecho, los mismos que hubieran salido de ese proceso — solo que se escribieron después de la implementación en vez de antes.

### Dónde TDD sí hubiera aportado valor real

- **Lógica de negocio con reglas claras de antemano**: `reserveStock` (idempotencia + validación de stock), el cálculo de `totalPrice`, la traducción de errores HTTP en [`ProductServiceGateway`](../../order-service/src/main/java/com/microservicelab/order/client/ProductServiceGateway.java) (409→CONFLICT, 404→NOT_FOUND, resto→transitorio). En estos casos el comportamiento esperado se podía escribir como test **antes** de saber cómo se iba a implementar.

### Dónde TDD no hubiera aportado tanto

- **Boilerplate de configuración** (`application.properties`, anotaciones de extensiones Quarkus, `docker-compose.yml`): no hay "comportamiento" que un test unitario capture de forma útil ahí; el "test" real es levantar el contenedor y ver si conecta.
- **Exploración de una API nueva** (por ejemplo, la primera vez integrando `quarkus-messaging-rabbitmq`, donde hubo que iterar sobre cómo Quarkus serializa el payload — ver [`comunicacion-asincrona.md`](../02-comunicacion/comunicacion-asincrona.md)): acá el diseño no estaba claro de antemano, así que escribir el test antes hubiera significado adivinar una API que todavía no se entendía. Tuvo más sentido explorar primero (spike), entender cómo funciona, y recién después fijar el comportamiento en tests.

### La diferencia entre "TDD como herramienta de aprendizaje" y "TDD como requisito absoluto"

Practicar TDD en el ejemplo de `reserveStock` de arriba enseña el ciclo y por qué ayuda (tests que documentan intención, diseño que emerge de casos de uso concretos). Exigirlo para **todo** el proyecto —incluyendo config de infraestructura y código exploratorio— hubiera generado tests artificiales, escritos solo para cumplir la regla, sin valor real. La decisión acá prioriza que el tiempo se invierta en entender microservicios (el objetivo central del proyecto) sobre imponer una disciplina de testing que en varias partes del código no tendría con qué "engancharse".
