# ----------------- build stage ----------------------
FROM gradle:8.5-jdk21 AS builder
WORKDIR /app

COPY . .

RUN ./gradlew :inventory-service:build -x test

# ---------------- Runtime stage -------------------
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /app/inventory-service/build/libs/*.jar app.jar

ENTRYPOINT [ "java", "-jar", "/app/app.jar" ]