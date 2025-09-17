package com.example.s3transfer;

/**
 * Configuration class for S3 connection parameters
 */
public class S3Config {
    private final String accessKey;
    private final String secretKey;
    private final String region;
    private final String endpoint;
    
    public S3Config(String accessKey, String secretKey, String region, String endpoint) {
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.region = region;
        this.endpoint = endpoint;
    }
    
    public String getAccessKey() {
        return accessKey;
    }
    
    public String getSecretKey() {
        return secretKey;
    }
    
    public String getRegion() {
        return region;
    }
    
    public String getEndpoint() {
        return endpoint;
    }
    
    @Override
    public String toString() {
        return "S3Config{" +
                "accessKey='" + (accessKey != null ? "***" : "null") + '\'' +
                ", secretKey='" + (secretKey != null ? "***" : "null") + '\'' +
                ", region='" + region + '\'' +
                ", endpoint='" + endpoint + '\'' +
                '}';
    }
}