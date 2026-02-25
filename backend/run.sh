#!/bin/bash
# Force usage of specific Java 21 installation
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
echo "JAVA_HOME set to: $JAVA_HOME"
echo "Java Version:"
$JAVA_HOME/bin/java -version

echo "Starting Backend..."
./mvnw spring-boot:run
