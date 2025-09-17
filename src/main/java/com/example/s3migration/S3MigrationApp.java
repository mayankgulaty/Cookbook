package com.example.s3migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Main application class for S3 migration
 */
public class S3MigrationApp {
    
    private static final Logger logger = LoggerFactory.getLogger(S3MigrationApp.class);
    
    public static void main(String[] args) {
        logger.info("Starting S3 Migration Application");
        
        // Example configuration - replace with your actual credentials
        S3Configuration config = S3Configuration.builder()
            // IBM S3 Configuration
            .ibmAccessKey("your-ibm-access-key")
            .ibmSecretKey("your-ibm-secret-key")
            .ibmBucketName("your-ibm-bucket-name")
            .ibmEndpoint("https://s3.us-south.cloud-object-storage.appdomain.cloud") // Example IBM endpoint
            .ibmRegion("us-south")
            
            // Snowflake S3 Configuration
            .snowflakeAccessKey("your-snowflake-access-key")
            .snowflakeSecretKey("your-snowflake-secret-key")
            .snowflakeBucketName("your-snowflake-bucket-name")
            .snowflakeRegion("us-east-1") // Example AWS region
            .build();
        
        S3MigrationService migrationService = new S3MigrationService(config);
        
        try {
            // Interactive menu
            Scanner scanner = new Scanner(System.in);
            boolean running = true;
            
            while (running) {
                printMenu();
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                
                switch (choice) {
                    case 1:
                        migrateFileDirect(migrationService, scanner);
                        break;
                    case 2:
                        migrateFileWithDifferentKey(migrationService, scanner);
                        break;
                    case 3:
                        downloadFromIbm(migrationService, scanner);
                        break;
                    case 4:
                        uploadToSnowflake(migrationService, scanner);
                        break;
                    case 5:
                        migrateWithLocalStep(migrationService, scanner);
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
            
        } catch (Exception e) {
            logger.error("Error in main application: {}", e.getMessage(), e);
        } finally {
            migrationService.close();
            logger.info("S3 Migration Application closed");
        }
    }
    
    private static void printMenu() {
        System.out.println("\n=== S3 Migration Tool ===");
        System.out.println("1. Migrate file directly (same key)");
        System.out.println("2. Migrate file with different key");
        System.out.println("3. Download file from IBM S3 to local");
        System.out.println("4. Upload file from local to Snowflake S3");
        System.out.println("5. Migrate file via local step (download + upload)");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }
    
    private static void migrateFileDirect(S3MigrationService service, Scanner scanner) {
        System.out.print("Enter source file key: ");
        String sourceKey = scanner.nextLine();
        
        System.out.println("Migrating file: " + sourceKey);
        boolean success = service.migrateFile(sourceKey);
        
        if (success) {
            System.out.println("✅ Migration completed successfully!");
        } else {
            System.out.println("❌ Migration failed!");
        }
    }
    
    private static void migrateFileWithDifferentKey(S3MigrationService service, Scanner scanner) {
        System.out.print("Enter source file key: ");
        String sourceKey = scanner.nextLine();
        
        System.out.print("Enter destination file key: ");
        String destinationKey = scanner.nextLine();
        
        System.out.println("Migrating file: " + sourceKey + " to " + destinationKey);
        boolean success = service.migrateFile(sourceKey, destinationKey);
        
        if (success) {
            System.out.println("✅ Migration completed successfully!");
        } else {
            System.out.println("❌ Migration failed!");
        }
    }
    
    private static void downloadFromIbm(S3MigrationService service, Scanner scanner) {
        System.out.print("Enter source file key: ");
        String sourceKey = scanner.nextLine();
        
        System.out.print("Enter local file path: ");
        String localPath = scanner.nextLine();
        
        System.out.println("Downloading file: " + sourceKey + " to " + localPath);
        boolean success = service.downloadFromIbmS3(sourceKey, Paths.get(localPath));
        
        if (success) {
            System.out.println("✅ Download completed successfully!");
        } else {
            System.out.println("❌ Download failed!");
        }
    }
    
    private static void uploadToSnowflake(S3MigrationService service, Scanner scanner) {
        System.out.print("Enter local file path: ");
        String localPath = scanner.nextLine();
        
        System.out.print("Enter destination file key: ");
        String destinationKey = scanner.nextLine();
        
        System.out.println("Uploading file: " + localPath + " to " + destinationKey);
        boolean success = service.uploadToSnowflakeS3(Paths.get(localPath), destinationKey);
        
        if (success) {
            System.out.println("✅ Upload completed successfully!");
        } else {
            System.out.println("❌ Upload failed!");
        }
    }
    
    private static void migrateWithLocalStep(S3MigrationService service, Scanner scanner) {
        System.out.print("Enter source file key: ");
        String sourceKey = scanner.nextLine();
        
        System.out.print("Enter destination file key: ");
        String destinationKey = scanner.nextLine();
        
        System.out.print("Enter temporary local file path: ");
        String tempPath = scanner.nextLine();
        
        Path localPath = Paths.get(tempPath);
        
        System.out.println("Step 1: Downloading from IBM S3...");
        boolean downloadSuccess = service.downloadFromIbmS3(sourceKey, localPath);
        
        if (downloadSuccess) {
            System.out.println("Step 2: Uploading to Snowflake S3...");
            boolean uploadSuccess = service.uploadToSnowflakeS3(localPath, destinationKey);
            
            if (uploadSuccess) {
                System.out.println("✅ Migration completed successfully!");
                // Clean up temporary file
                try {
                    java.nio.file.Files.deleteIfExists(localPath);
                    System.out.println("Temporary file cleaned up.");
                } catch (Exception e) {
                    System.out.println("Warning: Could not delete temporary file: " + localPath);
                }
            } else {
                System.out.println("❌ Upload to Snowflake S3 failed!");
            }
        } else {
            System.out.println("❌ Download from IBM S3 failed!");
        }
    }
}