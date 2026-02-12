# BUILD STAGE
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline
COPY src src
RUN ./mvnw package -DskipTests

# RUNTIME
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/spmarket-0.0.1.jar spmarket_app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "spmarket_app.jar"]