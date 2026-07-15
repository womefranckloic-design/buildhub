FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

COPY . .

RUN chmod +x mvnw || true

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/target/buildhub-backend.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]
