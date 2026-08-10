# Docker y Docker Compose

## El problema

Este ecosistema son 3 procesos Java + Nginx + 2 Postgres + RabbitMQ = 7 piezas que tienen que correr al mismo tiempo, en la misma red, resolviéndose por nombre entre sí. Levantar eso a mano (7 terminales, configurando puertos y variables una por una) es tedioso y no reproducible entre máquinas.

## Qué resuelve Docker

Empaqueta cada servicio con **todo lo que necesita para correr** (JRE incluido) en una imagen — "funciona en mi máquina" deja de depender de qué versión de Java tiene instalada esa máquina. Nginx no necesita build propio: se usa la imagen oficial `nginx:1.27-alpine` tal cual, montando [`nginx/nginx.conf`](../../nginx/nginx.conf) como configuración.

## Qué resuelve Docker Compose

Define **las 7 piezas y cómo se conectan entre sí** en un solo archivo ([`docker-compose.yml`](../../docker-compose.yml)): red compartida, variables de entorno por servicio, orden de arranque (`depends_on` + healthchecks), y las levanta/baja todas juntas con un comando.

## Cómo resuelven los servicios las direcciones entre sí

Sin Service Discovery (ver [`arquitectura-general.md`](../01-arquitectura/arquitectura-general.md)): Docker Compose crea una red donde **el nombre del servicio es también su hostname**. Por eso `order-service` se conecta a Product Service usando `http://product-service:8081` — `product-service` resuelve, vía el DNS interno de Docker, al contenedor correspondiente. Es exactamente la misma idea que en dev local (`http://localhost:8081`), cambiando `localhost` por el nombre del servicio.

## El Dockerfile: multi-stage, sin build previo manual

A diferencia de los `Dockerfile.jvm` que genera el arquetipo Quarkus en `src/main/docker/` (que asumen que ya corriste `mvnw package` antes, y solo copian el `target/` resultante), el [`Dockerfile`](../../product-service/Dockerfile) en la raíz de cada servicio es multi-stage:

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/quarkus-app/ ./
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
```

La primera etapa compila el proyecto **dentro** del contenedor de build (necesita Maven + JDK completo); la segunda copia solo el resultado (`target/quarkus-app/`, el "fast-jar" de Quarkus) a una imagen liviana que solo tiene el JRE. Esto permite `docker compose up --build` sin ningún paso manual previo — más simple para alguien aprendiendo, al costo de una imagen de build más pesada temporalmente durante el build (se descarta, no queda en la imagen final).

## Por qué no build nativo (GraalVM)

Un ejecutable nativo arranca en milisegundos y usa menos memoria — importante en serverless/escalado agresivo. Acá no hay ninguno de esos requisitos, y compilar nativo agrega minutos al build y complejidad (GraalVM, memoria de build) sin enseñar ningún concepto nuevo de microservicios. Se deja fuera del alcance (ver [`decisiones-iniciales.md`](../00-introduccion/decisiones-iniciales.md)).

## Nota sobre el esquema de base de datos en docker-compose

`docker-compose.yml` fuerza `QUARKUS_HIBERNATE_ORM_DATABASE_GENERATION=update` para product-service y order-service. Esto **pisa** el valor de `%prod` definido en cada `application.properties` (`validate`). La razón: `validate` asume que el esquema ya existe (creado por una herramienta de migraciones como Flyway/Liquibase, corrida antes de desplegar) — y ese tooling está fuera del alcance de este proyecto. `update` le permite a Hibernate crear el esquema solo la primera vez que se levanta el compose, para poder correr el ecosistema completo sin pasos manuales. En un despliegue productivo real, se sacaría ese override y se agregaría una herramienta de migraciones versionadas.

## Comandos

```bash
docker compose build       # construye las 3 imágenes propias (nginx usa la oficial, sin build)
docker compose up -d       # levanta todo en segundo plano
docker compose ps          # ver estado/healthchecks
docker compose logs -f order-service   # seguir logs de un servicio
docker compose down        # bajar todo (agregar -v para borrar también los volúmenes de BD)
```

## Puertos expuestos

| Servicio | Puerto |
|---|---|
| nginx (gateway) | 8080 |
| product-service | 8081 |
| order-service | 8082 |
| notification-service | 8083 |
| product-db (Postgres) | 5441 |
| order-db (Postgres) | 5442 |
| rabbitmq (AMQP / management UI) | 5672 / 15672 |
