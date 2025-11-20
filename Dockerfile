FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
# Copy your POM (named auth_service_pom.xml in this repo) and rename to pom.xml for the standard Maven build
COPY auth_service_pom.xml pom.xml
COPY src ./src
RUN mvn -f pom.xml clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
