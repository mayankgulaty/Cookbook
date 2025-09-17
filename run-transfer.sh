#!/bin/bash

# S3 File Transfer Script
# Usage: ./run-transfer.sh <source-key> <destination-key> [delete-source]

if [ $# -lt 2 ]; then
    echo "Usage: $0 <source-key> <destination-key> [delete-source]"
    echo "Example: $0 data/input.csv processed/input.csv true"
    echo ""
    echo "Parameters:"
    echo "  source-key      : Key/path of the file in IBM S3 bucket"
    echo "  destination-key : Key/path for the file in Snowflake S3 bucket"
    echo "  delete-source   : Optional. Set to 'true' to delete source after transfer (default: false)"
    exit 1
fi

SOURCE_KEY="$1"
DEST_KEY="$2"
DELETE_SOURCE="${3:-false}"

echo "Starting S3 file transfer..."
echo "Source: $SOURCE_KEY"
echo "Destination: $DEST_KEY"
echo "Delete source: $DELETE_SOURCE"
echo ""

# Run the Java application
java -jar target/s3-file-transfer-1.0.0.jar "$SOURCE_KEY" "$DEST_KEY" "$DELETE_SOURCE"