FROM gradle:8.5-jdk21-jammy

# ===== ARG =====
ARG SERVICE

# ===== WORKDIR =====
WORKDIR /app

# ===== ENV =====
ENV GRADLE_USER_HOME=/home/gradle/.gradle
ENV SPRING_PROFILES_ACTIVE=docker

ENV GRADLE_OPTS="-Dorg.gradle.vfs.watch=false"

# ===== COPY SOURCE =====
COPY . .

# ===== RUN DEV MODE =====
CMD ["sh", "-c", "gradle :${SERVICE}:bootRun --no-daemon"]
