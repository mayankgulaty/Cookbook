package com.example.s3transfer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class to demonstrate S3 file transfer between IBM and Snowflake buckets
 */
public class S3FileTransferApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(S3FileTransferApplication.class);
    
    public static void main(String[] args) {
        logger.info("Starting S3 File Transfer Application");
        
        if (args.length < 2) {
            logger.error("Usage: java -jar s3-file-transfer.jar <source-file-key> <destination-file-key> [delete-source:true/false]");
            logger.error("Example: java -jar s3-file-transfer.jar data/input.csv data/processed/input.csv true");
            System.exit(1);
        }
        
        String sourceFileKey = args[0];
        String destinationFileKey = args[1];
        boolean deleteSource = args.length > 2 && "true".equalsIgnoreCase(args[2]);
        
        S3FileTransferService transferService = null;
        
        try {
            // Load configuration
            logger.info("Loading configuration...");
            ConfigLoader configLoader = new ConfigLoader("application.properties");
            
            S3Config ibmConfig = configLoader.getIbmS3Config();
            S3Config snowflakeConfig = configLoader.getSnowflakeS3Config();
            String sourceBucket = configLoader.getSourceBucketName();
            String destinationBucket = configLoader.getDestinationBucketName();
            
            logger.info("IBM S3 Config: {}", ibmConfig);
            logger.info("Snowflake S3 Config: {}", snowflakeConfig);
            logger.info("Source Bucket: {}", sourceBucket);
            logger.info("Destination Bucket: {}", destinationBucket);
            
            // Initialize transfer service
            logger.info("Initializing S3 transfer service...");
            transferService = new S3FileTransferService(ibmConfig, snowflakeConfig);
            
            // Perform file transfer
            logger.info("Starting file transfer...");
            logger.info("Source: s3://{}/{}", sourceBucket, sourceFileKey);
            logger.info("Destination: s3://{}/{}", destinationBucket, destinationFileKey);
            logger.info("Delete source after transfer: {}", deleteSource);
            
            boolean success;
            if (deleteSource) {
                success = transferService.moveFile(sourceFileKey, sourceBucket, 
                                                 destinationFileKey, destinationBucket, true);
            } else {
                success = transferService.transferFile(sourceFileKey, sourceBucket, 
                                                     destinationFileKey, destinationBucket);
            }
            
            if (success) {
                logger.info("File transfer completed successfully!");
                System.exit(0);
            } else {
                logger.error("File transfer failed!");
                System.exit(1);
            }
            
        } catch (Exception e) {
            logger.error("Application failed with error: {}", e.getMessage(), e);
            System.exit(1);
        } finally {
            if (transferService != null) {
                transferService.close();
            }
        }
    }
}