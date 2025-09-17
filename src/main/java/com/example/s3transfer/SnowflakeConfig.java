package com.example.s3transfer;

/**
 * Configuration class for Snowflake database connection parameters
 */
public class SnowflakeConfig {
    private final String account;
    private final String user;
    private final String password;
    private final String warehouse;
    private final String database;
    private final String schema;
    private final String role;
    
    public SnowflakeConfig(String account, String user, String password, 
                          String warehouse, String database, String schema, String role) {
        this.account = account;
        this.user = user;
        this.password = password;
        this.warehouse = warehouse;
        this.database = database;
        this.schema = schema;
        this.role = role;
    }
    
    public String getAccount() {
        return account;
    }
    
    public String getUser() {
        return user;
    }
    
    public String getPassword() {
        return password;
    }
    
    public String getWarehouse() {
        return warehouse;
    }
    
    public String getDatabase() {
        return database;
    }
    
    public String getSchema() {
        return schema;
    }
    
    public String getRole() {
        return role;
    }
    
    @Override
    public String toString() {
        return "SnowflakeConfig{" +
                "account='" + account + '\'' +
                ", user='" + user + '\'' +
                ", password='" + (password != null ? "***" : "null") + '\'' +
                ", warehouse='" + warehouse + '\'' +
                ", database='" + database + '\'' +
                ", schema='" + schema + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}