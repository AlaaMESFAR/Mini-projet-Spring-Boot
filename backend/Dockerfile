# Stage 1: build the jar with Maven
FROM maven:3.10.3-eclipse-temurin-17 AS build
WORKDIR /app
# The libraries are downloaded again only when pom.xml changes
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# The tests need MySQL, so they run outside Docker
RUN mvn -B package -DskipTests

# Stage 2: only Java and the jar
FROM eclipse-temurin:17.0.21.1_2-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# A simple user instead of root
RUN adduser -D spring
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
