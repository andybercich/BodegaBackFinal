# Stage 1: Build the application
FROM eclipse-temurin:17-jdk AS builder

# Set the working directory
WORKDIR /app

# Copy Gradle wrapper and build files
COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle settings.gradle ./

# Copy the source code
COPY src src

# Give permissions to gradlew
RUN chmod +x gradlew

# Build the application (skip tests si querés)
RUN ./gradlew build -x test

# Stage 2: Run the application
FROM eclipse-temurin:17-jre

# Set the working directory
WORKDIR /app

# Copy the JAR from builder stage
COPY --from=builder /app/build/libs/BodegaGuerrero-1.0-SNAPSHOT.jar app.jar

# Expose the port your app uses
EXPOSE 8080

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]