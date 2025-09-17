# S3 to Snowflake Transfer Solution

## 🎯 Two Approaches Explained

### **Approach 1: Direct S3-to-S3 Transfer (Current Default)**
```
IBM S3 Bucket → Snowflake S3 Bucket
```
- **Use Case**: Moving files between cloud storage buckets
- **Dependencies**: AWS SDK only
- **When to Use**: File archival, data lake operations, pre-processing

### **Approach 2: S3 Transfer + Snowflake Database Loading**
```
IBM S3 → Snowflake S3 → Snowflake Database Tables
```
- **Use Case**: Complete ETL pipeline with data loading
- **Dependencies**: AWS SDK + Snowflake JDBC
- **When to Use**: Data warehousing, analytics, reporting

## 🚀 Quick Start

### Option 1: File Transfer Only
```bash
# Transfer file between S3 buckets
java -jar target/s3-file-transfer-1.0.0.jar transfer data/sales.csv processed/sales.csv

# Move file (delete from source)
java -jar target/s3-file-transfer-1.0.0.jar transfer data/temp.csv archive/temp.csv true
```

### Option 2: Complete ETL Workflow
```bash
# Transfer file AND load into Snowflake table
java -jar target/s3-file-transfer-1.0.0.jar copy-into s3://bucket/data.csv SALES_TABLE CSV

# Create Snowflake stage for S3 access
java -jar target/s3-file-transfer-1.0.0.jar create-stage MY_STAGE s3://my-bucket/data/

# Test Snowflake connection
java -jar target/s3-file-transfer-1.0.0.jar test-connection
```

## 📋 Configuration

### Basic S3 Transfer Configuration
```properties
# IBM S3 Configuration
ibm.s3.access.key=YOUR_IBM_ACCESS_KEY
ibm.s3.secret.key=YOUR_IBM_SECRET_KEY
ibm.s3.region=us-south
ibm.s3.endpoint=https://s3.us-south.cloud-object-storage.appdomain.cloud

# Snowflake S3 Configuration
snowflake.s3.access.key=YOUR_SNOWFLAKE_ACCESS_KEY
snowflake.s3.secret.key=YOUR_SNOWFLAKE_SECRET_KEY
snowflake.s3.region=us-east-1
snowflake.s3.endpoint=https://s3.amazonaws.com

# Bucket Names
source.bucket.name=your-ibm-bucket-name
destination.bucket.name=your-snowflake-bucket-name
```

### Additional Snowflake Database Configuration
```properties
# Snowflake Database Configuration (for JDBC operations)
snowflake.account=YOUR_ACCOUNT_NAME
snowflake.user=YOUR_SNOWFLAKE_USERNAME
snowflake.password=YOUR_SNOWFLAKE_PASSWORD
snowflake.warehouse=YOUR_WAREHOUSE
snowflake.database=YOUR_DATABASE
snowflake.schema=YOUR_SCHEMA
snowflake.role=YOUR_ROLE
```

## 🛠️ Available Operations

### File Transfer Operations
| Command | Description | Example |
|---------|-------------|---------|
| `transfer` | Copy/move files between S3 buckets | `transfer data.csv processed.csv` |

### Snowflake Database Operations
| Command | Description | Example |
|---------|-------------|---------|
| `copy-into` | Load S3 data into Snowflake table | `copy-into s3://bucket/data.csv MY_TABLE CSV` |
| `create-stage` | Create external stage for S3 | `create-stage MY_STAGE s3://bucket/data/` |
| `list-stage` | List files in Snowflake stage | `list-stage MY_STAGE "*.csv"` |
| `test-connection` | Test Snowflake DB connection | `test-connection` |
| `sql` | Execute custom SQL query | `sql "SELECT COUNT(*) FROM MY_TABLE"` |

## 💡 When to Use Snowflake JDBC

### **You NEED Snowflake JDBC if:**
- ✅ Loading data into Snowflake **tables**
- ✅ Running SQL queries against Snowflake
- ✅ Creating/managing Snowflake stages
- ✅ Complete ETL pipelines with transformation
- ✅ Data validation and quality checks

### **You DON'T NEED Snowflake JDBC if:**
- ❌ Just moving files between S3 buckets
- ❌ File archival or backup operations
- ❌ Pre-processing before manual loading
- ❌ Using external tools for Snowflake loading

## 🔄 Complete ETL Workflow Example

```java
// 1. Transfer file from IBM S3 to Snowflake S3
transferService.transferFile("raw/sales.csv", ibmBucket, "processed/sales.csv", snowflakeBucket);

// 2. Create Snowflake stage
snowflakeService.createS3Stage("SALES_STAGE", "s3://snowflake-bucket/processed/", accessKey, secretKey);

// 3. Load data into Snowflake table
int rows = snowflakeService.copyIntoTable("s3://snowflake-bucket/processed/sales.csv", "SALES_TABLE", "CSV", null);

// 4. Verify data
String result = snowflakeService.executeQuery("SELECT COUNT(*) FROM SALES_TABLE");
```

## 📁 Project Structure

```
/workspace/
├── src/main/java/com/example/s3transfer/
│   ├── S3FileTransferService.java      # S3 file transfer operations
│   ├── SnowflakeService.java           # Snowflake database operations
│   ├── S3Config.java                   # S3 configuration model
│   ├── SnowflakeConfig.java           # Snowflake configuration model
│   ├── ConfigLoader.java              # Configuration loader
│   ├── S3FileTransferApplication.java # Basic file transfer app
│   ├── EnhancedS3SnowflakeApplication.java # Full-featured app
│   └── CompleteWorkflowExample.java   # Complete ETL examples
├── src/main/resources/
│   ├── application.properties          # Configuration file
│   └── logback.xml                    # Logging configuration
├── target/
│   └── s3-file-transfer-1.0.0.jar    # Executable JAR with all dependencies
└── pom.xml                            # Maven configuration
```

## 🏗️ Dependencies

### Core Dependencies (Always Included)
- AWS SDK for Java v2 (S3 operations)
- SLF4J + Logback (Logging)
- Apache Commons IO (File utilities)

### Optional Dependencies
- **Snowflake JDBC Driver** (for database operations)
  - Only needed if you're loading data into Snowflake tables
  - Automatically included in the JAR

## 🚦 Usage Patterns

### Pattern 1: Simple File Migration
```bash
# Just move files from IBM S3 to Snowflake S3
java -jar app.jar transfer old-data/file.csv new-data/file.csv
```

### Pattern 2: ETL Pipeline
```bash
# Transfer + Load into database
java -jar app.jar transfer raw/data.csv processed/data.csv
java -jar app.jar copy-into s3://bucket/processed/data.csv MY_TABLE CSV
```

### Pattern 3: Staged Loading
```bash
# Create stage once
java -jar app.jar create-stage DATA_STAGE s3://bucket/data/

# Transfer files
java -jar app.jar transfer source.csv target.csv

# Load using stage
java -jar app.jar copy-into target.csv MY_TABLE CSV DATA_STAGE
```

## 🔧 Build and Run

```bash
# Build the project
mvn clean package

# The executable JAR includes all dependencies
ls -la target/s3-file-transfer-1.0.0.jar

# Run with different operations
java -jar target/s3-file-transfer-1.0.0.jar [operation] [arguments...]
```

## ✅ Summary

**You now have a flexible solution that supports:**

1. **Basic S3 Transfer**: Move files between IBM S3 and Snowflake S3
2. **Database Loading**: Load S3 data into Snowflake tables using COPY INTO
3. **Stage Management**: Create and manage Snowflake external stages
4. **SQL Operations**: Execute custom SQL queries
5. **Complete ETL**: End-to-end data pipeline automation

Choose the approach that fits your specific use case! 🎯