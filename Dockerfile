# Single multi-stage Dockerfile shared by every service module.
# The build stage is identical across services, so Docker caches it; only the final
# COPY differs per MODULE build-arg, keeping image builds fast.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY common-events common-events
COPY legacy-core legacy-core
COPY ledger-service ledger-service
COPY settlement-orchestrator settlement-orchestrator
COPY strangler-gateway strangler-gateway
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre AS run
ARG MODULE
WORKDIR /app
COPY --from=build /src/${MODULE}/target/*.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
