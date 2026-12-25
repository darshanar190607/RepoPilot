# Stage 1: Build Spring Boot fat JAR
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B -DskipTests package

# Stage 2: Minimal non-root runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S repomind && adduser -S repomind -G repomind
COPY --from=builder /build/target/*.jar app.jar
RUN chown -R repomind:repomind /app

USER repomind
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
