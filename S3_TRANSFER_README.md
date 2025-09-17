# S3 File Transfer Application

A Java application for transferring files between IBM S3 and Snowflake S3 buckets.

## Quick Start

1. Build: `mvn clean package`
2. Configure credentials in `src/main/resources/application.properties`
3. Run: `java -jar target/s3-file-transfer-1.0.0.jar <source-key> <dest-key>`

## Configuration

Update `application.properties` with your credentials:
- IBM S3: access key, secret key, endpoint, region
- Snowflake S3: access key, secret key, endpoint, region
- Bucket names for source and destination

## Usage Examples

Copy file: `java -jar app.jar data/file.csv processed/file.csv`
Move file: `java -jar app.jar data/file.csv archive/file.csv true`