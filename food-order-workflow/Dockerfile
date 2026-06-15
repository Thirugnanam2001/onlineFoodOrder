FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY food-order-workflow/pom.xml food-order-workflow/
RUN mvn -pl food-order-workflow -am dependency:go-offline -B
COPY . .
RUN mvn -pl food-order-workflow -am package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/food-order-workflow/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
