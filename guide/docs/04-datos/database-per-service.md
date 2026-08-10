# Database per Service

## El problema

Si Order Service y Product Service compartieran la misma base de datos, cualquiera de los dos podría leer o escribir directamente las tablas del otro. Parece cómodo al principio (menos llamadas de red, joins fáciles) pero acopla a los dos servicios a un nivel muy profundo: **el esquema de la base de datos se vuelve un contrato implícito entre servicios que nadie versiona ni documenta**.

## Qué concepto enseña

Cada microservicio es dueño exclusivo de su propio almacenamiento. Nadie más lee ni escribe esas tablas directamente — la única forma de que otro servicio obtenga o modifique esos datos es a través de la API pública (HTTP o eventos) de ese servicio.

## Por qué importa (el motivo real, no solo "la regla")

Si Order Service leyera directamente la tabla `product` de Product Service:
- Product Service no podría cambiar el nombre de una columna, dividir una tabla, o migrar a otro motor de base de datos sin coordinarse con Order Service y romper potencialmente su despliegue — se pierde el **despliegue independiente**, que es la razón de ser de los microservicios (ver [`que-es-microservicios.md`](../00-introduccion/que-es-microservicios.md)).
- Un bug en Order Service (un UPDATE mal escrito) podría corromper datos de Product Service sin que Product Service tenga ninguna forma de prevenirlo — se pierde el aislamiento de fallas.

## Dónde está implementado

- `product-service` tiene su propia base `product` (contenedor `product-db` en `docker-compose.yml`, puerto 5441 en dev).
- `order-service` tiene su propia base `order` (contenedor `order-db`, puerto 5442 en dev).
- `notification-service` no tiene base de datos propia — no la necesita (ver [`NotificationLog`](../../notification-service/src/main/java/com/microservicelab/notification/service/NotificationLog.java), guarda en memoria porque no hay ningún dato que este proyecto necesite persistir de forma duradera ahí).
- Ninguna cadena de conexión de un servicio apunta a la base de otro. La única forma en que Order Service obtiene datos de productos es llamando a `POST /products/{id}/reservations` (ver [`rest-sincrono.md`](../02-comunicacion/rest-sincrono.md)).

## Qué pasaría si no existiera esta separación

Volveríamos, de hecho, a tener un monolito con más pasos: dos procesos separados, pero acoplados por una base de datos compartida — lo peor de los dos mundos (la complejidad operacional de microservicios, sin el beneficio de independencia real).

## Cuándo podría no aplicar tan estrictamente

En sistemas con necesidades de reporting/analítica muy fuertes, a veces se usa una base de solo-lectura replicada (read replica, o un data warehouse alimentado por eventos) para hacer consultas que cruzan varios dominios sin acoplar los servicios transaccionales entre sí. Eso está fuera del alcance de este proyecto (no hay necesidad de analítica cross-servicio acá), pero vale mencionarlo para no dar la regla como absoluta en cualquier contexto.
