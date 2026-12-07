# Build: không cần cài Maven/JDK trên máy, Docker lo hết.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 sportpark
COPY --from=build /workspace/target/sportpark-backend-*.jar app.jar
USER sportpark
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
