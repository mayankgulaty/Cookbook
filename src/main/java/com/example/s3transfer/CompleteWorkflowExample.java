package com.example.s3transfer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Complete workflow example showing both S3 transfer and Snowflake database operations
 */
public class CompleteWorkflowExample {
    
    private static final Logger logger = LoggerFactory.getLogger(CompleteWorkflowExample.class);
    
    public static void main(String[] args) {
        try {
            // Load configuration
            ConfigLoader configLoader = new ConfigLoader("application.properties");
            
            // Example: Complete ETL workflow
            completeETLWorkflow(configLoader);
            
        } catch (Exception e) {
            logger.error("Workflow failed: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Demonstrates a complete ETL workflow:
     * 1. Transfer file from IBM S3 to Snowflake S3
     * 2. Create Snowflake stage
     * 3. Load data into Snowflake table using COPY INTO
     */
    public static void completeETLWorkflow(ConfigLoader configLoader) throws Exception {
        logger.info("=== Starting Complete ETL Workflow ===");
        
        // Configuration
        S3Config ibmConfig = configLoader.getIbmS3Config();
        S3Config snowflakeS3Config = configLoader.getSnowflakeS3Config();
        SnowflakeConfig snowflakeDbConfig = configLoader.getSnowflakeConfig();
        
        String sourceBucket = configLoader.getSourceBucketName();
        String destinationBucket = configLoader.getDestinationBucketName();
        
        // File details
        String sourceFile = "raw-data/sales_data.csv";
        String destinationFile = "processed-data/sales_data.csv";
        String tableName = "SALES_DATA";
        String stageName = "SALES_STAGE";
        
        // Step 1: Transfer file from IBM S3 to Snowflake S3
        logger.info("Step 1: Transferring file from IBM S3 to Snowflake S3...");
        try (S3FileTransferService transferService = new S3FileTransferService(ibmConfig, snowflakeS3Config)) {
            boolean transferSuccess = transferService.transferFile(
                sourceFile, sourceBucket, 
                destinationFile, destinationBucket
            );
            
            if (!transferSuccess) {
                throw new RuntimeException("File transfer failed");
            }
            logger.info("✓ File transfer completed successfully");
        }
        
        // Step 2: Initialize Snowflake service and test connection
        logger.info("Step 2: Connecting to Snowflake database...");
        SnowflakeService snowflakeService = new SnowflakeService(snowflakeDbConfig);
        
        if (!snowflakeService.testConnection()) {
            throw new RuntimeException("Snowflake connection failed");
        }
        logger.info("✓ Snowflake connection successful");
        
        // Step 3: Create Snowflake stage for S3 access
        logger.info("Step 3: Creating Snowflake stage...");
        String s3BucketUrl = String.format("s3://%s/processed-data/", destinationBucket);
        
        try {
            snowflakeService.createS3Stage(stageName, s3BucketUrl, 
                snowflakeS3Config.getAccessKey(), snowflakeS3Config.getSecretKey());
            logger.info("✓ Stage '{}' created successfully", stageName);
        } catch (SQLException e) {
            if (e.getMessage().contains("already exists")) {
                logger.info("✓ Stage '{}' already exists", stageName);
            } else {
                throw e;
            }
        }
        
        // Step 4: List files in stage to verify
        logger.info("Step 4: Verifying files in stage...");
        snowflakeService.listStageFiles(stageName, "*.csv");
        
        // Step 5: Create table if it doesn't exist
        logger.info("Step 5: Creating table if not exists...");
        String createTableSQL = String.format(
            "CREATE TABLE IF NOT EXISTS %s (" +
            "    id INTEGER," +
            "    product_name VARCHAR(100)," +
            "    sales_amount DECIMAL(10,2)," +
            "    sale_date DATE," +
            "    region VARCHAR(50)" +
            ")", tableName
        );
        
        snowflakeService.executeQuery(createTableSQL);
        logger.info("✓ Table '{}' ready", tableName);
        
        // Step 6: Load data using COPY INTO
        logger.info("Step 6: Loading data into Snowflake table...");
        String s3FilePath = String.format("s3://%s/%s", destinationBucket, destinationFile);
        
        try {
            int rowsLoaded = snowflakeService.copyIntoTable(s3FilePath, tableName, "CSV", null);
            logger.info("✓ Successfully loaded {} rows into table '{}'", rowsLoaded, tableName);
        } catch (SQLException e) {
            logger.warn("COPY INTO failed with direct S3 access, trying with stage...");
            // Fallback: Use stage-based loading
            int rowsLoaded = snowflakeService.copyIntoTable("sales_data.csv", tableName, "CSV", stageName);
            logger.info("✓ Successfully loaded {} rows into table '{}' using stage", rowsLoaded, tableName);
        }
        
        // Step 7: Verify data was loaded
        logger.info("Step 7: Verifying loaded data...");
        String countSQL = String.format("SELECT COUNT(*) as row_count FROM %s", tableName);
        String result = snowflakeService.executeQuery(countSQL);
        logger.info("Data verification result:\n{}", result);
        
        logger.info("=== ETL Workflow Completed Successfully ===");
    }
    
    /**
     * Example showing different file transfer scenarios
     */
    public static void fileTransferExamples(ConfigLoader configLoader) throws Exception {
        logger.info("=== File Transfer Examples ===");
        
        S3Config ibmConfig = configLoader.getIbmS3Config();
        S3Config snowflakeConfig = configLoader.getSnowflakeS3Config();
        String sourceBucket = configLoader.getSourceBucketName();
        String destinationBucket = configLoader.getDestinationBucketName();
        
        try (S3FileTransferService transferService = new S3FileTransferService(ibmConfig, snowflakeConfig)) {
            
            // Example 1: Transfer CSV file
            logger.info("Example 1: Transferring CSV file...");
            transferService.transferFile("data/customers.csv", sourceBucket, 
                                       "import/customers.csv", destinationBucket);
            
            // Example 2: Transfer JSON file
            logger.info("Example 2: Transferring JSON file...");
            transferService.transferFile("logs/events.json", sourceBucket,
                                       "import/events.json", destinationBucket);
            
            // Example 3: Move (transfer + delete) Parquet file
            logger.info("Example 3: Moving Parquet file...");
            transferService.moveFile("archive/old_data.parquet", sourceBucket,
                                   "import/historical_data.parquet", destinationBucket, true);
        }
    }
    
    /**
     * Example showing various Snowflake database operations
     */
    public static void snowflakeExamples(ConfigLoader configLoader) throws SQLException {
        logger.info("=== Snowflake Database Examples ===");
        
        SnowflakeConfig config = configLoader.getSnowflakeConfig();
        SnowflakeService snowflakeService = new SnowflakeService(config);
        
        // Test connection
        logger.info("Testing Snowflake connection...");
        snowflakeService.testConnection();
        
        // Execute various SQL commands
        logger.info("Creating sample table...");
        snowflakeService.executeQuery(
            "CREATE OR REPLACE TABLE sample_table (id INT, name VARCHAR(50), created_at TIMESTAMP)"
        );
        
        logger.info("Inserting sample data...");
        snowflakeService.executeQuery(
            "INSERT INTO sample_table VALUES (1, 'Test Record', CURRENT_TIMESTAMP())"
        );
        
        logger.info("Querying data...");
        String result = snowflakeService.executeQuery("SELECT * FROM sample_table");
        logger.info("Query result:\n{}", result);
        
        // Stage operations
        logger.info("Creating external stage...");
        S3Config s3Config = configLoader.getSnowflakeS3Config();
        snowflakeService.createS3Stage("example_stage", "s3://my-bucket/data/",
                                     s3Config.getAccessKey(), s3Config.getSecretKey());
        
        logger.info("Listing stage files...");
        snowflakeService.listStageFiles("example_stage", null);
    }
}