# Build multi-stage: docker-compose puede construir la imagen directamente
# con `docker compose up --build`, sin requerir un `mvn package` manual
# previo (a diferencia de los Dockerfile.jvm generados por el arquetipo
# Quarkus en src/main/docker/, que sí lo requieren). Ver docs/07-infraestructura/docker.md.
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
