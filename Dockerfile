# -------- BUILD STAGE --------
FROM gradle:8.5-jdk21-jammy AS builder
WORKDIR /app

# Copy root project
COPY . .

# Build user-service (Gradle multi-module)
ARG SERVICE
RUN gradle :${SERVICE}:bootJar -x test

# -------- RUNTIME STAGE --------
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

ARG SERVICE
COPY --from=builder /app/${SERVICE}/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
