# Use Eclipse Temurin for Java 17 (Alpine is lightweight)
FROM eclipse-temurin:17-jdk-alpine

# Set the working directory
WORKDIR /app

# Copy the jar file from the target folder
# Make sure to run 'mvn clean package' first
COPY target/*.jar app.jar

# Expose the application port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]