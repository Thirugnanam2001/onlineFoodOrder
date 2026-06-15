FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY kitchen-service/pom.xml kitchen-service/
RUN mvn -pl kitchen-service -am dependency:go-offline -B
COPY . .
RUN mvn -pl kitchen-service -am package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/kitchen-service/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
