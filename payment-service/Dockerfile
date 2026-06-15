FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY payment-service/pom.xml payment-service/
RUN mvn -pl payment-service -am dependency:go-offline -B
COPY . .
RUN mvn -pl payment-service -am package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/payment-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
