package com.example.s3transfer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Enhanced application that supports both S3 file transfer and Snowflake database operations
 */
public class EnhancedS3SnowflakeApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(EnhancedS3SnowflakeApplication.class);
    
    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            System.exit(1);
        }
        
        String operation = args[0].toLowerCase();
        
        try {
            ConfigLoader configLoader = new ConfigLoader("application.properties");
            
            switch (operation) {
                case "transfer":
                    handleFileTransfer(args, configLoader);
                    break;
                case "copy-into":
                    handleCopyInto(args, configLoader);
                    break;
                case "create-stage":
                    handleCreateStage(args, configLoader);
                    break;
                case "list-stage":
                    handleListStage(args, configLoader);
                    break;
                case "test-connection":
                    handleTestConnection(configLoader);
                    break;
                case "sql":
                    handleSqlQuery(args, configLoader);
                    break;
                default:
                    logger.error("Unknown operation: {}", operation);
                    printUsage();
                    System.exit(1);
            }
            
        } catch (Exception e) {
            logger.error("Application failed: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
    
    private static void handleFileTransfer(String[] args, ConfigLoader configLoader) throws Exception {
        if (args.length < 3) {
            logger.error("Usage: java -jar app.jar transfer <source-key> <destination-key> [delete-source]");
            System.exit(1);
        }
        
        String sourceKey = args[1];
        String destinationKey = args[2];
        boolean deleteSource = args.length > 3 && "true".equalsIgnoreCase(args[3]);
        
        S3Config ibmConfig = configLoader.getIbmS3Config();
        S3Config snowflakeConfig = configLoader.getSnowflakeS3Config();
        String sourceBucket = configLoader.getSourceBucketName();
        String destinationBucket = configLoader.getDestinationBucketName();
        
        try (S3FileTransferService transferService = new S3FileTransferService(ibmConfig, snowflakeConfig)) {
            boolean success;
            if (deleteSource) {
                success = transferService.moveFile(sourceKey, sourceBucket, destinationKey, destinationBucket, true);
            } else {
                success = transferService.transferFile(sourceKey, sourceBucket, destinationKey, destinationBucket);
            }
            
            if (success) {
                logger.info("File transfer completed successfully!");
            } else {
                logger.error("File transfer failed!");
                System.exit(1);
            }
        }
    }
    
    private static void handleCopyInto(String[] args, ConfigLoader configLoader) throws SQLException {
        if (args.length < 4) {
            logger.error("Usage: java -jar app.jar copy-into <s3-path> <table-name> <file-format> [stage-name]");
            System.exit(1);
        }
        
        String s3Path = args[1];
        String tableName = args[2];
        String fileFormat = args[3];
        String stageName = args.length > 4 ? args[4] : null;
        
        SnowflakeConfig snowflakeConfig = configLoader.getSnowflakeConfig();
        SnowflakeService snowflakeService = new SnowflakeService(snowflakeConfig);
        
        int rowsLoaded = snowflakeService.copyIntoTable(s3Path, tableName, fileFormat, stageName);
        logger.info("Successfully loaded {} rows into table {}", rowsLoaded, tableName);
    }
    
    private static void handleCreateStage(String[] args, ConfigLoader configLoader) throws SQLException {
        if (args.length < 3) {
            logger.error("Usage: java -jar app.jar create-stage <stage-name> <s3-bucket-url>");
            System.exit(1);
        }
        
        String stageName = args[1];
        String s3BucketUrl = args[2];
        
        S3Config s3Config = configLoader.getSnowflakeS3Config();
        SnowflakeConfig snowflakeConfig = configLoader.getSnowflakeConfig();
        SnowflakeService snowflakeService = new SnowflakeService(snowflakeConfig);
        
        snowflakeService.createS3Stage(stageName, s3BucketUrl, s3Config.getAccessKey(), s3Config.getSecretKey());
        logger.info("Successfully created stage: {}", stageName);
    }
    
    private static void handleListStage(String[] args, ConfigLoader configLoader) throws SQLException {
        if (args.length < 2) {
            logger.error("Usage: java -jar app.jar list-stage <stage-name> [pattern]");
            System.exit(1);
        }
        
        String stageName = args[1];
        String pattern = args.length > 2 ? args[2] : null;
        
        SnowflakeConfig snowflakeConfig = configLoader.getSnowflakeConfig();
        SnowflakeService snowflakeService = new SnowflakeService(snowflakeConfig);
        
        snowflakeService.listStageFiles(stageName, pattern);
    }
    
    private static void handleTestConnection(ConfigLoader configLoader) {
        SnowflakeConfig snowflakeConfig = configLoader.getSnowflakeConfig();
        SnowflakeService snowflakeService = new SnowflakeService(snowflakeConfig);
        
        if (snowflakeService.testConnection()) {
            logger.info("Snowflake connection test successful!");
        } else {
            logger.error("Snowflake connection test failed!");
            System.exit(1);
        }
    }
    
    private static void handleSqlQuery(String[] args, ConfigLoader configLoader) throws SQLException {
        if (args.length < 2) {
            logger.error("Usage: java -jar app.jar sql \"<sql-query>\"");
            System.exit(1);
        }
        
        String sql = args[1];
        
        SnowflakeConfig snowflakeConfig = configLoader.getSnowflakeConfig();
        SnowflakeService snowflakeService = new SnowflakeService(snowflakeConfig);
        
        String result = snowflakeService.executeQuery(sql);
        System.out.println(result);
    }
    
    private static void printUsage() {
        System.out.println("Enhanced S3-Snowflake Transfer Application");
        System.out.println("Usage: java -jar s3-file-transfer-1.0.0.jar <operation> [arguments...]");
        System.out.println();
        System.out.println("Operations:");
        System.out.println("  transfer <source-key> <dest-key> [delete-source]");
        System.out.println("    Transfer file from IBM S3 to Snowflake S3");
        System.out.println();
        System.out.println("  copy-into <s3-path> <table-name> <file-format> [stage-name]");
        System.out.println("    Load data from S3 into Snowflake table");
        System.out.println("    Example: copy-into s3://bucket/data.csv my_table CSV");
        System.out.println();
        System.out.println("  create-stage <stage-name> <s3-bucket-url>");
        System.out.println("    Create Snowflake stage for S3 access");
        System.out.println("    Example: create-stage my_stage s3://my-bucket/data/");
        System.out.println();
        System.out.println("  list-stage <stage-name> [pattern]");
        System.out.println("    List files in Snowflake stage");
        System.out.println("    Example: list-stage my_stage \"*.csv\"");
        System.out.println();
        System.out.println("  test-connection");
        System.out.println("    Test connection to Snowflake database");
        System.out.println();
        System.out.println("  sql \"<sql-query>\"");
        System.out.println("    Execute custom SQL query");
        System.out.println("    Example: sql \"SELECT COUNT(*) FROM my_table\"");
    }
}