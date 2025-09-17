#!/bin/bash

echo "=== S3 Migration Tool Example ==="
echo ""

echo "1. Building the project..."
mvn clean compile package

echo ""
echo "2. Running the interactive application..."
echo "Note: Make sure to update src/main/resources/application.conf with your credentials first!"
echo ""

mvn exec:java -Dexec.mainClass="com.example.s3migration.S3MigrationApp"