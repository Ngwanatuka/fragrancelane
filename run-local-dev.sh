#!/bin/bash

# Port to clean up before starting
PORT=8080

echo "Checking for processes running on port $PORT..."
# Find and kill any process using port 8080
PID=$(sudo lsof -ti:$PORT)
if [ ! -z "$PID" ]; then
    echo "Killing process $PID running on port $PORT..."
    sudo kill -9 $PID
else
    echo "Port $PORT is clear."
fi

echo "Loading environment variables from .env.dev..."
# Export variables from .env.dev, ignoring comments
export $(grep -v '^#' .env.dev | xargs)

# Override the database URL to point to localhost:3307 since this script runs natively on the host
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3307/perfume_db?allowPublicKeyRetrieval=true&useSSL=false"

echo "Starting Spring Boot application in 'dev' profile..."
# Run the application
SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
