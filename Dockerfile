# syntax=docker/dockerfile:1

# --- Build stage: compile and package the Spring Boot application ---
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw mvnw.cmd ./
RUN mvn -B dependency:go-offline -DskipTests

COPY src src
RUN mvn -B -DskipTests package -q

# --- Runtime stage: minimal Temurin JRE on Alpine ---
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN apk add --no-cache curl \
    && addgroup -S -g 10001 copelandos \
    && adduser -S -u 10001 -G copelandos copelandos \
    && rm -rf /var/cache/apk/*

COPY --from=build --chown=copelandos:copelandos /app/target/*.jar app.jar

USER copelandos

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
    CMD curl -fsS http://127.0.0.1:8080/actuator/health >/dev/null || exit 1

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
