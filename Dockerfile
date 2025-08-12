# Use an official OpenJDK image as the base image
FROM openjdk:21

# Set the working directory inside the container
WORKDIR /app

# Copy the built JAR file into the container
COPY target/screenplay-0.0.1-SNAPSHOT.jar app.jar

# Expose the application port (same as in application.properties)
EXPOSE 9090

# Command to run the application inside the container
ENTRYPOINT ["java", "-jar", "app.jar"]
