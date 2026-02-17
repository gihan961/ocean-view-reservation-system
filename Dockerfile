# Multi-stage build for Ocean View Reservation System

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy the entire project
COPY . .

# Build the application
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="Ocean View Development Team <dev@oceanview.com>"
LABEL description="Ocean View Reservation System - Hotel Management API"
LABEL version="1.0.0"

WORKDIR /app

# Copy built JAR from builder stage
COPY --from=builder /build/backend/target/ocean-view-*.jar app.jar

# Create a non-root user for security
RUN addgroup -S appuser && adduser -S appuser -G appuser

# Create logs directory
RUN mkdir -p /var/log/ocean-view && chown -R appuser:appuser /var/log/ocean-view

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/api/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

# Default spring profile
ENV SPRING_PROFILES_ACTIVE=prod
