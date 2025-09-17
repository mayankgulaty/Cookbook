package com.example.s3transfer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Example class demonstrating various S3 file transfer operations
 */
public class S3TransferExample {
    
    private static final Logger logger = LoggerFactory.getLogger(S3TransferExample.class);
    
    public static void main(String[] args) {
        S3FileTransferService transferService = null;
        
        try {
            // Load configuration
            ConfigLoader configLoader = new ConfigLoader("application.properties");
            
            S3Config ibmConfig = configLoader.getIbmS3Config();
            S3Config snowflakeConfig = configLoader.getSnowflakeS3Config();
            String sourceBucket = configLoader.getSourceBucketName();
            String destinationBucket = configLoader.getDestinationBucketName();
            
            // Initialize transfer service
            transferService = new S3FileTransferService(ibmConfig, snowflakeConfig);
            
            // Example 1: Simple file copy
            logger.info("=== Example 1: Simple File Copy ===");
            boolean copySuccess = transferService.transferFile(
                "data/sample.csv",           // Source key in IBM S3
                sourceBucket,                // IBM bucket name
                "imported/sample.csv",       // Destination key in Snowflake S3
                destinationBucket            // Snowflake bucket name
            );
            logger.info("File copy result: {}", copySuccess ? "SUCCESS" : "FAILED");
            
            // Example 2: File move (copy + delete source)
            logger.info("=== Example 2: File Move ===");
            boolean moveSuccess = transferService.moveFile(
                "data/temp_file.txt",        // Source key in IBM S3
                sourceBucket,                // IBM bucket name
                "processed/temp_file.txt",   // Destination key in Snowflake S3
                destinationBucket,           // Snowflake bucket name
                true                         // Delete source after successful transfer
            );
            logger.info("File move result: {}", moveSuccess ? "SUCCESS" : "FAILED");
            
            // Example 3: Transfer with same filename
            logger.info("=== Example 3: Transfer with Same Filename ===");
            String filename = "reports/monthly_report.pdf";
            boolean sameNameSuccess = transferService.transferFile(
                filename,                    // Same key for both source and destination
                sourceBucket,
                filename,
                destinationBucket
            );
            logger.info("Same filename transfer result: {}", sameNameSuccess ? "SUCCESS" : "FAILED");
            
            // Example 4: List files in both buckets (for verification)
            logger.info("=== Example 4: List Files for Verification ===");
            logger.info("Files in IBM S3 bucket:");
            transferService.listObjects(sourceBucket, "data/", transferService.ibmS3Client);
            
            logger.info("Files in Snowflake S3 bucket:");
            transferService.listObjects(destinationBucket, "imported/", transferService.snowflakeS3Client);
            
        } catch (Exception e) {
            logger.error("Example execution failed: {}", e.getMessage(), e);
        } finally {
            if (transferService != null) {
                transferService.close();
            }
        }
    }
}