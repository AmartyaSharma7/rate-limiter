# Build the jar first:  mvn -pl limiter-service -am package -DskipTests
# Then:                 docker build -t limiter-service:0.1.0 limiter-service
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/limiter-service-*.jar app.jar
EXPOSE 8080 9090
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
