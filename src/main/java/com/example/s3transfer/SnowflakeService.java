package com.example.s3transfer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Service class for Snowflake database operations including COPY INTO commands
 */
public class SnowflakeService {
    
    private static final Logger logger = LoggerFactory.getLogger(SnowflakeService.class);
    
    private final String connectionUrl;
    private final Properties connectionProps;
    
    public SnowflakeService(SnowflakeConfig config) {
        this.connectionUrl = buildConnectionUrl(config);
        this.connectionProps = buildConnectionProperties(config);
    }
    
    /**
     * Builds Snowflake JDBC connection URL
     */
    private String buildConnectionUrl(SnowflakeConfig config) {
        return String.format("jdbc:snowflake://%s.snowflakecomputing.com/", config.getAccount());
    }
    
    /**
     * Builds connection properties
     */
    private Properties buildConnectionProperties(SnowflakeConfig config) {
        Properties props = new Properties();
        props.put("user", config.getUser());
        props.put("password", config.getPassword());
        props.put("warehouse", config.getWarehouse());
        props.put("database", config.getDatabase());
        props.put("schema", config.getSchema());
        props.put("role", config.getRole());
        return props;
    }
    
    /**
     * Creates a connection to Snowflake
     */
    public Connection getConnection() throws SQLException {
        logger.info("Establishing connection to Snowflake...");
        Connection conn = DriverManager.getConnection(connectionUrl, connectionProps);
        logger.info("Successfully connected to Snowflake");
        return conn;
    }
    
    /**
     * Loads data from S3 into a Snowflake table using COPY INTO command
     * 
     * @param s3Path Full S3 path (s3://bucket/path/file.csv)
     * @param tableName Target table name
     * @param fileFormat File format (CSV, JSON, PARQUET, etc.)
     * @param stageName Optional stage name (null for direct S3 access)
     * @return Number of rows loaded
     */
    public int copyIntoTable(String s3Path, String tableName, String fileFormat, String stageName) 
            throws SQLException {
        
        String copyCommand;
        
        if (stageName != null && !stageName.trim().isEmpty()) {
            // Use named stage
            copyCommand = String.format(
                "COPY INTO %s FROM @%s/%s FILE_FORMAT = (TYPE = %s)",
                tableName, stageName, extractFileName(s3Path), fileFormat
            );
        } else {
            // Direct S3 access
            copyCommand = String.format(
                "COPY INTO %s FROM '%s' FILE_FORMAT = (TYPE = %s)",
                tableName, s3Path, fileFormat
            );
        }
        
        logger.info("Executing COPY INTO command: {}", copyCommand);
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(copyCommand);
            int rowsLoaded = 0;
            
            while (rs.next()) {
                rowsLoaded += rs.getInt("rows_loaded");
                logger.info("Rows loaded: {}, Rows parsed: {}, Status: {}", 
                           rs.getInt("rows_loaded"),
                           rs.getInt("rows_parsed"),
                           rs.getString("status"));
            }
            
            logger.info("Successfully loaded {} rows into table {}", rowsLoaded, tableName);
            return rowsLoaded;
        }
    }
    
    /**
     * Creates a stage for S3 access
     * 
     * @param stageName Name of the stage to create
     * @param s3BucketUrl S3 bucket URL (s3://bucket-name/path/)
     * @param awsKeyId AWS access key ID
     * @param awsSecretKey AWS secret key
     */
    public void createS3Stage(String stageName, String s3BucketUrl, String awsKeyId, String awsSecretKey) 
            throws SQLException {
        
        String createStageCommand = String.format(
            "CREATE OR REPLACE STAGE %s " +
            "URL = '%s' " +
            "CREDENTIALS = (AWS_KEY_ID = '%s' AWS_SECRET_KEY = '%s')",
            stageName, s3BucketUrl, awsKeyId, awsSecretKey
        );
        
        logger.info("Creating S3 stage: {}", stageName);
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createStageCommand);
            logger.info("Successfully created stage: {}", stageName);
        }
    }
    
    /**
     * Lists files in a Snowflake stage
     * 
     * @param stageName Name of the stage
     * @param pattern Optional file pattern (e.g., "*.csv")
     */
    public void listStageFiles(String stageName, String pattern) throws SQLException {
        String listCommand = pattern != null ? 
            String.format("LIST @%s PATTERN = '%s'", stageName, pattern) :
            String.format("LIST @%s", stageName);
            
        logger.info("Listing files in stage: {}", stageName);
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(listCommand)) {
            
            logger.info("Files in stage {}:", stageName);
            while (rs.next()) {
                logger.info("  - {} (Size: {} bytes, Modified: {})", 
                           rs.getString("name"),
                           rs.getLong("size"),
                           rs.getTimestamp("last_modified"));
            }
        }
    }
    
    /**
     * Executes a custom SQL command
     * 
     * @param sql SQL command to execute
     * @return Result set as string (for SELECT queries) or update count
     */
    public String executeQuery(String sql) throws SQLException {
        logger.info("Executing SQL: {}", sql);
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            boolean isResultSet = stmt.execute(sql);
            
            if (isResultSet) {
                // Handle SELECT queries
                StringBuilder result = new StringBuilder();
                try (ResultSet rs = stmt.getResultSet()) {
                    int columnCount = rs.getMetaData().getColumnCount();
                    
                    // Add column headers
                    for (int i = 1; i <= columnCount; i++) {
                        result.append(rs.getMetaData().getColumnName(i)).append("\t");
                    }
                    result.append("\n");
                    
                    // Add data rows
                    while (rs.next()) {
                        for (int i = 1; i <= columnCount; i++) {
                            result.append(rs.getString(i)).append("\t");
                        }
                        result.append("\n");
                    }
                }
                return result.toString();
            } else {
                // Handle INSERT, UPDATE, DELETE queries
                int updateCount = stmt.getUpdateCount();
                return "Query executed successfully. Rows affected: " + updateCount;
            }
        }
    }
    
    /**
     * Tests the connection to Snowflake
     */
    public boolean testConnection() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT CURRENT_VERSION()")) {
            
            if (rs.next()) {
                logger.info("Snowflake connection test successful. Version: {}", rs.getString(1));
                return true;
            }
        } catch (SQLException e) {
            logger.error("Snowflake connection test failed: {}", e.getMessage(), e);
        }
        return false;
    }
    
    /**
     * Extracts filename from S3 path
     */
    private String extractFileName(String s3Path) {
        return s3Path.substring(s3Path.lastIndexOf('/') + 1);
    }
}