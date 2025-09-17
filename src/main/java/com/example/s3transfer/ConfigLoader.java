package com.example.s3transfer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class to load configuration from properties file
 */
public class ConfigLoader {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigLoader.class);
    private final Properties properties;
    
    public ConfigLoader(String configFile) throws IOException {
        properties = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(configFile)) {
            if (inputStream == null) {
                throw new IOException("Configuration file '" + configFile + "' not found in classpath");
            }
            properties.load(inputStream);
            logger.info("Successfully loaded configuration from {}", configFile);
        }
    }
    
    /**
     * Creates IBM S3 configuration from properties
     * 
     * @return S3Config for IBM S3
     */
    public S3Config getIbmS3Config() {
        return new S3Config(
            getProperty("ibm.s3.access.key"),
            getProperty("ibm.s3.secret.key"),
            getProperty("ibm.s3.region"),
            getProperty("ibm.s3.endpoint")
        );
    }
    
    /**
     * Creates Snowflake S3 configuration from properties
     * 
     * @return S3Config for Snowflake S3
     */
    public S3Config getSnowflakeS3Config() {
        return new S3Config(
            getProperty("snowflake.s3.access.key"),
            getProperty("snowflake.s3.secret.key"),
            getProperty("snowflake.s3.region"),
            getProperty("snowflake.s3.endpoint")
        );
    }
    
    /**
     * Gets source bucket name from properties
     * 
     * @return Source bucket name
     */
    public String getSourceBucketName() {
        return getProperty("source.bucket.name");
    }
    
    /**
     * Gets destination bucket name from properties
     * 
     * @return Destination bucket name
     */
    public String getDestinationBucketName() {
        return getProperty("destination.bucket.name");
    }
    
    /**
     * Gets a property value with validation
     * 
     * @param key Property key
     * @return Property value
     * @throws IllegalArgumentException if property is missing or empty
     */
    private String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Property '" + key + "' is missing or empty in configuration");
        }
        return value.trim();
    }
    
    /**
     * Creates Snowflake database configuration from properties
     * 
     * @return SnowflakeConfig for database operations
     */
    public SnowflakeConfig getSnowflakeConfig() {
        return new SnowflakeConfig(
            getProperty("snowflake.account"),
            getProperty("snowflake.user"),
            getProperty("snowflake.password"),
            getProperty("snowflake.warehouse"),
            getProperty("snowflake.database"),
            getProperty("snowflake.schema"),
            getProperty("snowflake.role", "PUBLIC")
        );
    }
    
    /**
     * Gets a property value with default fallback
     * 
     * @param key Property key
     * @param defaultValue Default value if property is missing
     * @return Property value or default
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }
}