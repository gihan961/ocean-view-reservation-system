#!/bin/bash

# Ocean View Reservation System - Build Script for Linux/Mac

set -e

echo ""
echo "========================================"
echo "Ocean View Reservation System Build"
echo "========================================"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven from: https://maven.apache.org/download.cgi"
    echo "Or run: brew install maven (macOS) or apt-get install maven (Ubuntu)"
    exit 1
fi

# Get Maven version
echo "Maven Version:"
mvn --version
echo ""

# Navigate to project root
cd "$(dirname "$0")"
echo "Building in: $(pwd)"

# Clean and build
echo ""
echo "Step 1: Cleaning previous builds..."
mvn clean

echo ""
echo "Step 2: Building application (skipping tests)..."
mvn package -DskipTests

# Find JAR file
JAR_FILE=$(find backend/target -name "ocean-view-*.jar" 2>/dev/null | head -1)

if [ -f "$JAR_FILE" ]; then
    echo ""
    echo "========================================"
    echo "BUILD SUCCESSFUL!"
    echo "========================================"
    echo ""
    echo "JAR File: $JAR_FILE"
    echo "Location: $(pwd)/$JAR_FILE"
    echo "Size: $(du -h "$JAR_FILE" | cut -f1)"
    echo ""
    echo "To run the application:"
    echo "java -jar $JAR_FILE"
    echo ""
    echo "With environment variables:"
    echo "export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/ocean_view_db"
    echo "export SPRING_DATASOURCE_USERNAME=root"
    echo "export SPRING_DATASOURCE_PASSWORD=root"
    echo "export SPRING_PROFILES_ACTIVE=dev"
    echo "java -jar $JAR_FILE"
    echo ""
else
    echo "ERROR: JAR file not found"
    exit 1
fi
