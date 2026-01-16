/**
 * Database Configuration Class
 * Contains all database connection details and SQL table schemas
 */
public class DBConfig {
    
    // ========== DATABASE CONNECTION SETTINGS ==========
    
    /**
     * Database URL
     * Format: jdbc:mysql://hostname:port/database_name
     */
    public static final String DB_URL = "jdbc:mysql://localhost:3306/expense_tracker";
    
    /**
     * Database Username
     * Default MySQL username is 'root'
     */
    public static final String DB_USER = "root";
    
    /**
     * Database Password
     * ⚠️ IMPORTANT: Change this to your MySQL root password!
     */
    public static final String DB_PASSWORD = "anwesha@Mysql1";
    
    
    // ========== TABLE NAMES ==========
    
    /**
     * Users table name
     */
    public static final String USERS_TABLE = "users";
    
    /**
     * Expenses table name
     */
    public static final String EXPENSES_TABLE = "expenses";
    
    
    // ========== SQL TABLE CREATION QUERIES ==========
    
    /**
     * SQL query to create users table
     */
    public static final String CREATE_USERS_TABLE = 
        "CREATE TABLE IF NOT EXISTS " + USERS_TABLE + " (" +
        "user_id VARCHAR(50) PRIMARY KEY, " +
        "name VARCHAR(100) NOT NULL, " +
        "email VARCHAR(100) NOT NULL UNIQUE, " +
        "phone_number VARCHAR(20), " +
        "job_name VARCHAR(100), " +
        "monthly_income DOUBLE, " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
        ")";
    
    /**
     * SQL query to create expenses table
     */
    public static final String CREATE_EXPENSES_TABLE = 
        "CREATE TABLE IF NOT EXISTS " + EXPENSES_TABLE + " (" +
        "id INT AUTO_INCREMENT PRIMARY KEY, " +
        "user_id VARCHAR(50) NOT NULL, " +
        "category VARCHAR(100) NOT NULL, " +
        "amount DOUBLE NOT NULL, " +
        "date DATE NOT NULL, " +
        "note VARCHAR(255), " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
        "FOREIGN KEY (user_id) REFERENCES " + USERS_TABLE + "(user_id) ON DELETE CASCADE, " +
        "INDEX idx_user_date (user_id, date)" +
        ")";
    
    /**
     * SQL query to create the database
     */
    public static final String CREATE_DATABASE = 
        "CREATE DATABASE IF NOT EXISTS expense_tracker";
}
