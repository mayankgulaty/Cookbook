package com.example.s3migration;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;

/**
 * Utility class for loading configuration from application.conf
 */
public class ConfigurationLoader {
    
    private static final String CONFIG_PREFIX = "s3-migration";
    
    /**
     * Loads S3Configuration from application.conf file
     * 
     * @return S3Configuration object
     */
    public static S3Configuration loadConfiguration() {
        Config config = ConfigFactory.load();
        
        return S3Configuration.builder()
            .ibmAccessKey(config.getString(CONFIG_PREFIX + ".ibm.access-key"))
            .ibmSecretKey(config.getString(CONFIG_PREFIX + ".ibm.secret-key"))
            .ibmBucketName(config.getString(CONFIG_PREFIX + ".ibm.bucket-name"))
            .ibmEndpoint(config.getString(CONFIG_PREFIX + ".ibm.endpoint"))
            .ibmRegion(config.getString(CONFIG_PREFIX + ".ibm.region"))
            .snowflakeAccessKey(config.getString(CONFIG_PREFIX + ".snowflake.access-key"))
            .snowflakeSecretKey(config.getString(CONFIG_PREFIX + ".snowflake.secret-key"))
            .snowflakeBucketName(config.getString(CONFIG_PREFIX + ".snowflake.bucket-name"))
            .snowflakeRegion(config.getString(CONFIG_PREFIX + ".snowflake.region"))
            .build();
    }
    
    /**
     * Loads S3Configuration from a specific config file
     * 
     * @param configPath Path to the configuration file
     * @return S3Configuration object
     */
    public static S3Configuration loadConfiguration(String configPath) {
        Config config = ConfigFactory.parseFile(new java.io.File(configPath));
        
        return S3Configuration.builder()
            .ibmAccessKey(config.getString(CONFIG_PREFIX + ".ibm.access-key"))
            .ibmSecretKey(config.getString(CONFIG_PREFIX + ".ibm.secret-key"))
            .ibmBucketName(config.getString(CONFIG_PREFIX + ".ibm.bucket-name"))
            .ibmEndpoint(config.getString(CONFIG_PREFIX + ".ibm.endpoint"))
            .ibmRegion(config.getString(CONFIG_PREFIX + ".ibm.region"))
            .snowflakeAccessKey(config.getString(CONFIG_PREFIX + ".snowflake.access-key"))
            .snowflakeSecretKey(config.getString(CONFIG_PREFIX + ".snowflake.secret-key"))
            .snowflakeBucketName(config.getString(CONFIG_PREFIX + ".snowflake.bucket-name"))
            .snowflakeRegion(config.getString(CONFIG_PREFIX + ".snowflake.region"))
            .build();
    }
}