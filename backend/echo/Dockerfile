# Use OpenJDK 21 slim as base
FROM openjdk:21-jdk-slim

# Set working directory
WORKDIR /app

# Copy the built JAR from target folder
COPY target/*.jar app.jar

# Expose the internal port that Spring Boot runs on
EXPOSE 8089

# Run the JAR file
ENTRYPOINT ["java", "-jar", "app.jar"]
