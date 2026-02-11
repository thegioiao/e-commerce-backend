# -------------------- build stage --------------------
FROM gradle:8.5-jdk21 AS builder
WORKDIR /app

COPY build.gradle settings.gradle ./
# COPY gradle gradle
COPY . .

RUN gradle :api-gateway:bootJar -x test

# ----------------- Runetime stage ----------------------------

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 7778
ENTRYPOINT [ "java", "-jar", "/app/app.jar" ]
