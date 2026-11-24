FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/limiter-gateway-*.jar app.jar
EXPOSE 8090
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
