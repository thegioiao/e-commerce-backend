# ----------------- build stage ----------------------
FROM gradle:8.5-jdk21 AS builder
WORKDIR /app

COPY . .

RUN ./gradlew :order-service:build -x test

# ---------------- Runtime stage -------------------
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /app/order-service/build/libs/*.jar app.jar

ENTRYPOINT [ "java", "-jar", "/app/app.jar" ]