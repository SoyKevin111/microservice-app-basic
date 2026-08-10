# Arquitectura interna: capas simples

## La decisión

Cada microservicio (menos notification-service, que es más chico) sigue el mismo patrón interno de capas. El gateway (nginx) no es un microservicio Quarkus, así que no aplica acá — ver [`api-gateway.md`](../03-patrones/api-gateway.md).

```
resource/   → JAX-RS: recibe HTTP, valida entrada, delega, arma la respuesta
service/    → lógica de negocio, transacciones
repository/ → Panache: acceso a datos
model/      → entidades JPA
dto/        → forma de entrada/salida por HTTP (nunca se expone la entidad directamente)
mapper/     → MapStruct: entidad ↔ DTO
exception/  → excepciones de negocio + ExceptionMapper que las traduce a HTTP
```

Ver ejemplo completo en [`product-service/src/main/java/com/microservicelab/product/`](../../product-service/src/main/java/com/microservicelab/product/).

## Por qué no Hexagonal ni Clean Architecture

Hexagonal (ports/adapters) y Clean Architecture separan el dominio de la infraestructura con interfaces explícitas (`ProductRepositoryPort`, adaptadores, etc.), para que el dominio no dependa de ningún framework. Es valioso cuando el dominio es complejo y se necesita poder testearlo/reemplazar infraestructura sin tocarlo.

Acá el dominio es deliberadamente simple (un Product con stock, un Order con estado) — el foco de aprendizaje del proyecto es la comunicación **entre** servicios, no la arquitectura **dentro** de cada uno. Meter Hexagonal hubiera significado más interfaces y más archivos por cada concepto sin ganar nada que se pueda observar o aprender en este contexto. Ver la fila correspondiente en [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md).

## DTO nunca es la entidad

Un detalle a propósito, corrigiendo un anti-patrón visto en el proyecto de referencia (`EP-JAVA-SASF-002`, donde un endpoint de actualización recibía y validaba la **entidad** JPA directamente como body): acá **todo** endpoint recibe/devuelve un DTO (`ProductRequestDTO`/`ProductResponseDTO`), nunca `Product`. Esto evita que un cliente pueda, sin querer, setear campos internos (como `active`) que no debería controlar, y desacopla el contrato HTTP de cómo está modelada la tabla.
