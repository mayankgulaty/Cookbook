package com.example.s3migration;

import com.ibm.cloud.objectstorage.ClientConfiguration;
import com.ibm.cloud.objectstorage.auth.AWSCredentials;
import com.ibm.cloud.objectstorage.auth.AWSStaticCredentialsProvider;
import com.ibm.cloud.objectstorage.client.builder.AwsClientBuilder;
import com.ibm.cloud.objectstorage.services.s3.AmazonS3;
import com.ibm.cloud.objectstorage.services.s3.AmazonS3ClientBuilder;
import com.ibm.cloud.objectstorage.services.s3.model.GetObjectRequest;
import com.ibm.cloud.objectstorage.services.s3.model.S3Object;
import com.ibm.cloud.objectstorage.services.s3.model.S3ObjectInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Service for migrating files between IBM S3 and Snowflake S3 buckets
 */
public class S3MigrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(S3MigrationService.class);
    
    private final S3Configuration config;
    private final AmazonS3 ibmS3Client;
    private final S3Client snowflakeS3Client;
    
    public S3MigrationService(S3Configuration config) {
        this.config = config;
        this.ibmS3Client = createIbmS3Client();
        this.snowflakeS3Client = createSnowflakeS3Client();
    }
    
    /**
     * Migrates a file from IBM S3 bucket to Snowflake S3 bucket
     * 
     * @param sourceKey The key (path) of the file in the IBM S3 bucket
     * @param destinationKey The key (path) for the file in the Snowflake S3 bucket
     * @return true if migration was successful, false otherwise
     */
    public boolean migrateFile(String sourceKey, String destinationKey) {
        try {
            logger.info("Starting migration of file: {} from IBM S3 to Snowflake S3", sourceKey);
            
            // Download file from IBM S3
            S3Object s3Object = ibmS3Client.getObject(
                new GetObjectRequest(config.getIbmBucketName(), sourceKey)
            );
            
            try (S3ObjectInputStream inputStream = s3Object.getObjectContent()) {
                // Upload file to Snowflake S3
                PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(config.getSnowflakeBucketName())
                    .key(destinationKey)
                    .build();
                
                snowflakeS3Client.putObject(putRequest, RequestBody.fromInputStream(inputStream, s3Object.getObjectMetadata().getContentLength()));
                
                logger.info("Successfully migrated file: {} to Snowflake S3 as: {}", sourceKey, destinationKey);
                return true;
            }
            
        } catch (Exception e) {
            logger.error("Error migrating file: {} - {}", sourceKey, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Migrates a file from IBM S3 bucket to Snowflake S3 bucket with the same key
     * 
     * @param key The key (path) of the file in both buckets
     * @return true if migration was successful, false otherwise
     */
    public boolean migrateFile(String key) {
        return migrateFile(key, key);
    }
    
    /**
     * Downloads a file from IBM S3 to local filesystem
     * 
     * @param sourceKey The key (path) of the file in the IBM S3 bucket
     * @param localPath The local path where the file should be saved
     * @return true if download was successful, false otherwise
     */
    public boolean downloadFromIbmS3(String sourceKey, Path localPath) {
        try {
            logger.info("Downloading file: {} from IBM S3 to: {}", sourceKey, localPath);
            
            S3Object s3Object = ibmS3Client.getObject(
                new GetObjectRequest(config.getIbmBucketName(), sourceKey)
            );
            
            try (S3ObjectInputStream inputStream = s3Object.getObjectContent();
                 java.io.FileOutputStream outputStream = new java.io.FileOutputStream(localPath.toFile())) {
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                
                logger.info("Successfully downloaded file: {} to: {}", sourceKey, localPath);
                return true;
            }
            
        } catch (Exception e) {
            logger.error("Error downloading file: {} - {}", sourceKey, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Uploads a file from local filesystem to Snowflake S3
     * 
     * @param localPath The local path of the file to upload
     * @param destinationKey The key (path) for the file in the Snowflake S3 bucket
     * @return true if upload was successful, false otherwise
     */
    public boolean uploadToSnowflakeS3(Path localPath, String destinationKey) {
        try {
            logger.info("Uploading file: {} to Snowflake S3 as: {}", localPath, destinationKey);
            
            PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(config.getSnowflakeBucketName())
                .key(destinationKey)
                .build();
            
            snowflakeS3Client.putObject(putRequest, RequestBody.fromFile(localPath));
            
            logger.info("Successfully uploaded file: {} to Snowflake S3 as: {}", localPath, destinationKey);
            return true;
            
        } catch (Exception e) {
            logger.error("Error uploading file: {} - {}", localPath, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Creates IBM S3 client using IBM Cloud Object Storage SDK
     */
    private AmazonS3 createIbmS3Client() {
        AWSCredentials credentials = new AWSCredentials() {
            @Override
            public String getAWSAccessKeyId() {
                return config.getIbmAccessKey();
            }
            
            @Override
            public String getAWSSecretKey() {
                return config.getIbmSecretKey();
            }
        };
        
        ClientConfiguration clientConfig = new ClientConfiguration();
        clientConfig.setSignerOverride("AWSS3V4SignerType");
        
        return AmazonS3ClientBuilder.standard()
            .withCredentials(new AWSStaticCredentialsProvider(credentials))
            .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(
                config.getIbmEndpoint(), 
                config.getIbmRegion()
            ))
            .withClientConfiguration(clientConfig)
            .build();
    }
    
    /**
     * Creates Snowflake S3 client using AWS SDK v2
     */
    private S3Client createSnowflakeS3Client() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
            config.getSnowflakeAccessKey(),
            config.getSnowflakeSecretKey()
        );
        
        return S3Client.builder()
            .region(Region.of(config.getSnowflakeRegion()))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .build();
    }
    
    /**
     * Closes the S3 clients
     */
    public void close() {
        if (ibmS3Client != null) {
            ibmS3Client.shutdown();
        }
        if (snowflakeS3Client != null) {
            snowflakeS3Client.close();
        }
    }
}