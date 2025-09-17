package com.example.s3migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simple example of how to use the S3MigrationService
 */
public class SimpleMigrationExample {
    
    private static final Logger logger = LoggerFactory.getLogger(SimpleMigrationExample.class);
    
    public static void main(String[] args) {
        // Example 1: Using hardcoded configuration
        exampleWithHardcodedConfig();
        
        // Example 2: Using configuration file
        exampleWithConfigFile();
    }
    
    /**
     * Example using hardcoded configuration
     */
    public static void exampleWithHardcodedConfig() {
        logger.info("=== Example 1: Hardcoded Configuration ===");
        
        // Create configuration
        S3Configuration config = S3Configuration.builder()
            .ibmAccessKey("your-ibm-access-key")
            .ibmSecretKey("your-ibm-secret-key")
            .ibmBucketName("your-ibm-bucket")
            .ibmEndpoint("https://s3.us-south.cloud-object-storage.appdomain.cloud")
            .ibmRegion("us-south")
            .snowflakeAccessKey("your-snowflake-access-key")
            .snowflakeSecretKey("your-snowflake-secret-key")
            .snowflakeBucketName("your-snowflake-bucket")
            .snowflakeRegion("us-east-1")
            .build();
        
        // Create migration service
        S3MigrationService migrationService = new S3MigrationService(config);
        
        try {
            // Migrate a file with the same key
            String fileKey = "data/sample-file.csv";
            boolean success = migrationService.migrateFile(fileKey);
            
            if (success) {
                logger.info("File {} migrated successfully!", fileKey);
            } else {
                logger.error("Failed to migrate file: {}", fileKey);
            }
            
            // Migrate a file with different key
            String sourceKey = "data/source-file.csv";
            String destinationKey = "migrated/source-file.csv";
            success = migrationService.migrateFile(sourceKey, destinationKey);
            
            if (success) {
                logger.info("File {} migrated to {} successfully!", sourceKey, destinationKey);
            } else {
                logger.error("Failed to migrate file: {} to {}", sourceKey, destinationKey);
            }
            
        } finally {
            migrationService.close();
        }
    }
    
    /**
     * Example using configuration file
     */
    public static void exampleWithConfigFile() {
        logger.info("=== Example 2: Configuration File ===");
        
        try {
            // Load configuration from application.conf
            S3Configuration config = ConfigurationLoader.loadConfiguration();
            
            // Create migration service
            S3MigrationService migrationService = new S3MigrationService(config);
            
            try {
                // Migrate multiple files
                String[] filesToMigrate = {
                    "data/file1.csv",
                    "data/file2.json",
                    "data/file3.parquet"
                };
                
                for (String fileKey : filesToMigrate) {
                    boolean success = migrationService.migrateFile(fileKey);
                    if (success) {
                        logger.info("✅ Migrated: {}", fileKey);
                    } else {
                        logger.error("❌ Failed to migrate: {}", fileKey);
                    }
                }
                
            } finally {
                migrationService.close();
            }
            
        } catch (Exception e) {
            logger.error("Error in configuration file example: {}", e.getMessage(), e);
        }
    }
}