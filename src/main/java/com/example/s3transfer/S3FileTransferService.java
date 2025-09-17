package com.example.s3transfer;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

/**
 * Service class for transferring files between IBM S3 and Snowflake S3 buckets
 */
public class S3FileTransferService implements AutoCloseable {
    
    private static final Logger logger = LoggerFactory.getLogger(S3FileTransferService.class);
    
    final S3Client ibmS3Client;
    final S3Client snowflakeS3Client;
    
    /**
     * Constructor to initialize S3 clients for IBM and Snowflake
     * 
     * @param ibmConfig IBM S3 configuration
     * @param snowflakeConfig Snowflake S3 configuration
     */
    public S3FileTransferService(S3Config ibmConfig, S3Config snowflakeConfig) {
        this.ibmS3Client = createS3Client(ibmConfig);
        this.snowflakeS3Client = createS3Client(snowflakeConfig);
    }
    
    /**
     * Creates an S3 client with the provided configuration
     * 
     * @param config S3 configuration
     * @return S3Client instance
     */
    private S3Client createS3Client(S3Config config) {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
            config.getAccessKey(), 
            config.getSecretKey()
        );
        
        return S3Client.builder()
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .region(Region.of(config.getRegion()))
            .endpointOverride(URI.create(config.getEndpoint()))
            .build();
    }
    
    /**
     * Transfers a file from IBM S3 bucket to Snowflake S3 bucket
     * 
     * @param sourceKey The key of the file in IBM S3 bucket
     * @param sourceBucket The IBM S3 bucket name
     * @param destinationKey The key for the file in Snowflake S3 bucket
     * @param destinationBucket The Snowflake S3 bucket name
     * @return true if transfer is successful, false otherwise
     */
    public boolean transferFile(String sourceKey, String sourceBucket, 
                               String destinationKey, String destinationBucket) {
        try {
            logger.info("Starting file transfer from IBM S3 bucket '{}' key '{}' to Snowflake S3 bucket '{}' key '{}'",
                       sourceBucket, sourceKey, destinationBucket, destinationKey);
            
            // Step 1: Download file from IBM S3
            logger.info("Downloading file from IBM S3...");
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(sourceBucket)
                .key(sourceKey)
                .build();
            
            ResponseInputStream<GetObjectResponse> s3Object = ibmS3Client.getObject(getObjectRequest);
            GetObjectResponse objectResponse = s3Object.response();
            
            logger.info("Successfully downloaded file. Size: {} bytes, Content-Type: {}", 
                       objectResponse.contentLength(), objectResponse.contentType());
            
            // Step 2: Upload file to Snowflake S3
            logger.info("Uploading file to Snowflake S3...");
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(destinationBucket)
                .key(destinationKey)
                .contentType(objectResponse.contentType())
                .contentLength(objectResponse.contentLength())
                .build();
            
            PutObjectResponse putResponse = snowflakeS3Client.putObject(
                putObjectRequest, 
                RequestBody.fromInputStream(s3Object, objectResponse.contentLength())
            );
            
            logger.info("Successfully uploaded file to Snowflake S3. ETag: {}", putResponse.eTag());
            
            // Step 3: Verify the upload
            if (verifyFileExists(destinationBucket, destinationKey, snowflakeS3Client)) {
                logger.info("File transfer completed successfully!");
                return true;
            } else {
                logger.error("File verification failed after upload");
                return false;
            }
            
        } catch (S3Exception e) {
            logger.error("S3 operation failed: {}", e.getMessage(), e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during file transfer: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Transfers a file and optionally deletes it from the source bucket
     * 
     * @param sourceKey The key of the file in IBM S3 bucket
     * @param sourceBucket The IBM S3 bucket name
     * @param destinationKey The key for the file in Snowflake S3 bucket
     * @param destinationBucket The Snowflake S3 bucket name
     * @param deleteSource Whether to delete the file from source bucket after successful transfer
     * @return true if transfer (and optional deletion) is successful, false otherwise
     */
    public boolean moveFile(String sourceKey, String sourceBucket, 
                           String destinationKey, String destinationBucket, 
                           boolean deleteSource) {
        boolean transferSuccess = transferFile(sourceKey, sourceBucket, destinationKey, destinationBucket);
        
        if (transferSuccess && deleteSource) {
            try {
                logger.info("Deleting source file from IBM S3...");
                DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(sourceBucket)
                    .key(sourceKey)
                    .build();
                
                ibmS3Client.deleteObject(deleteRequest);
                logger.info("Successfully deleted source file from IBM S3");
                return true;
            } catch (S3Exception e) {
                logger.error("Failed to delete source file: {}", e.getMessage(), e);
                return false;
            }
        }
        
        return transferSuccess;
    }
    
    /**
     * Verifies if a file exists in the specified bucket
     * 
     * @param bucket The bucket name
     * @param key The object key
     * @param s3Client The S3 client to use
     * @return true if file exists, false otherwise
     */
    private boolean verifyFileExists(String bucket, String key, S3Client s3Client) {
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();
            
            s3Client.headObject(headObjectRequest);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            logger.warn("Error verifying file existence: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Lists objects in a bucket with optional prefix
     * 
     * @param bucket The bucket name
     * @param prefix Optional prefix to filter objects
     * @param s3Client The S3 client to use
     */
    public void listObjects(String bucket, String prefix, S3Client s3Client) {
        try {
            ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
                .bucket(bucket);
            
            if (prefix != null && !prefix.isEmpty()) {
                requestBuilder.prefix(prefix);
            }
            
            ListObjectsV2Request listRequest = requestBuilder.build();
            ListObjectsV2Response listResponse = s3Client.listObjectsV2(listRequest);
            
            logger.info("Objects in bucket '{}' with prefix '{}':", bucket, prefix != null ? prefix : "");
            for (S3Object object : listResponse.contents()) {
                logger.info("  - Key: {}, Size: {} bytes, Last Modified: {}", 
                           object.key(), object.size(), object.lastModified());
            }
        } catch (S3Exception e) {
            logger.error("Failed to list objects: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Closes the S3 clients
     */
    @Override
    public void close() {
        if (ibmS3Client != null) {
            ibmS3Client.close();
        }
        if (snowflakeS3Client != null) {
            snowflakeS3Client.close();
        }
    }
}