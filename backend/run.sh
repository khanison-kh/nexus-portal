#!/bin/bash
# Force usage of Java 21 to avoid Lombok/Java 24 incompatibility issues
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
echo "Starting Backend with Java 21..."
./mvnw spring-boot:run
