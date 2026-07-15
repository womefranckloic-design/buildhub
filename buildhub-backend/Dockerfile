# Étape 1 : Build avec Maven + Java 21
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Étape 2 : Image légère d'exécution
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/target/buildhub-backend.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
