FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY delivery-service/pom.xml delivery-service/
RUN mvn -pl delivery-service -am dependency:go-offline -B
COPY . .
RUN mvn -pl delivery-service -am package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/delivery-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
