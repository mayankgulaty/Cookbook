package com.example.s3migration;

/**
 * Configuration class for S3 migration settings
 */
public class S3Configuration {
    
    // IBM S3 Configuration
    private final String ibmAccessKey;
    private final String ibmSecretKey;
    private final String ibmBucketName;
    private final String ibmEndpoint;
    private final String ibmRegion;
    
    // Snowflake S3 Configuration
    private final String snowflakeAccessKey;
    private final String snowflakeSecretKey;
    private final String snowflakeBucketName;
    private final String snowflakeRegion;
    
    public S3Configuration(Builder builder) {
        this.ibmAccessKey = builder.ibmAccessKey;
        this.ibmSecretKey = builder.ibmSecretKey;
        this.ibmBucketName = builder.ibmBucketName;
        this.ibmEndpoint = builder.ibmEndpoint;
        this.ibmRegion = builder.ibmRegion;
        this.snowflakeAccessKey = builder.snowflakeAccessKey;
        this.snowflakeSecretKey = builder.snowflakeSecretKey;
        this.snowflakeBucketName = builder.snowflakeBucketName;
        this.snowflakeRegion = builder.snowflakeRegion;
    }
    
    // Getters
    public String getIbmAccessKey() { return ibmAccessKey; }
    public String getIbmSecretKey() { return ibmSecretKey; }
    public String getIbmBucketName() { return ibmBucketName; }
    public String getIbmEndpoint() { return ibmEndpoint; }
    public String getIbmRegion() { return ibmRegion; }
    public String getSnowflakeAccessKey() { return snowflakeAccessKey; }
    public String getSnowflakeSecretKey() { return snowflakeSecretKey; }
    public String getSnowflakeBucketName() { return snowflakeBucketName; }
    public String getSnowflakeRegion() { return snowflakeRegion; }
    
    /**
     * Builder pattern for S3Configuration
     */
    public static class Builder {
        private String ibmAccessKey;
        private String ibmSecretKey;
        private String ibmBucketName;
        private String ibmEndpoint;
        private String ibmRegion;
        private String snowflakeAccessKey;
        private String snowflakeSecretKey;
        private String snowflakeBucketName;
        private String snowflakeRegion;
        
        public Builder ibmAccessKey(String ibmAccessKey) {
            this.ibmAccessKey = ibmAccessKey;
            return this;
        }
        
        public Builder ibmSecretKey(String ibmSecretKey) {
            this.ibmSecretKey = ibmSecretKey;
            return this;
        }
        
        public Builder ibmBucketName(String ibmBucketName) {
            this.ibmBucketName = ibmBucketName;
            return this;
        }
        
        public Builder ibmEndpoint(String ibmEndpoint) {
            this.ibmEndpoint = ibmEndpoint;
            return this;
        }
        
        public Builder ibmRegion(String ibmRegion) {
            this.ibmRegion = ibmRegion;
            return this;
        }
        
        public Builder snowflakeAccessKey(String snowflakeAccessKey) {
            this.snowflakeAccessKey = snowflakeAccessKey;
            return this;
        }
        
        public Builder snowflakeSecretKey(String snowflakeSecretKey) {
            this.snowflakeSecretKey = snowflakeSecretKey;
            return this;
        }
        
        public Builder snowflakeBucketName(String snowflakeBucketName) {
            this.snowflakeBucketName = snowflakeBucketName;
            return this;
        }
        
        public Builder snowflakeRegion(String snowflakeRegion) {
            this.snowflakeRegion = snowflakeRegion;
            return this;
        }
        
        public S3Configuration build() {
            return new S3Configuration(this);
        }
    }
    
    /**
     * Creates a builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
}