import java.sql.*;

/**
 * Database Manager Class
 * Handles all database connections and operations
 */
public class DatabaseManager {
    
    private static Connection connection = null;
    
    /**
     * Get active database connection
     * Creates new connection if none exists
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Establish connection
                connection = DriverManager.getConnection(
                    DBConfig.DB_URL,
                    DBConfig.DB_USER,
                    DBConfig.DB_PASSWORD
                );
                
                System.out.println("✓ Database connection established!");
                
            } catch (ClassNotFoundException e) {
                System.err.println("✗ MySQL JDBC Driver not found!");
                System.err.println("  Make sure mysql-connector-java-8.x.x.jar is in lib/ folder");
                throw new SQLException("JDBC Driver not found", e);
            }
        }
        return connection;
    }
    
    /**
     * Initialize database and create tables
     * Call this once when application starts
     */
    public static void initializeDatabase() {
        System.out.println("\n========================================");
        System.out.println("Initializing Expense Tracker Database...");
        System.out.println("========================================\n");
        
        try {
            // First, connect without specifying database to create it
            String baseUrl = "jdbc:mysql://localhost:3306/";
            Connection tempConn = DriverManager.getConnection(
                baseUrl,
                DBConfig.DB_USER,
                DBConfig.DB_PASSWORD
            );
            
            Statement stmt = tempConn.createStatement();
            
            // Create database if it doesn't exist
            System.out.println("→ Creating database 'expense_tracker'...");
            stmt.executeUpdate(DBConfig.CREATE_DATABASE);
            System.out.println("✓ Database created/verified!");
            
            stmt.close();
            tempConn.close();
            
            // Now connect to the specific database
            connection = getConnection();
            stmt = connection.createStatement();
            
            // Create users table
            System.out.println("\n→ Creating 'users' table...");
            stmt.executeUpdate(DBConfig.CREATE_USERS_TABLE);
            System.out.println("✓ Users table created/verified!");
            
            // Create expenses table
            System.out.println("\n→ Creating 'expenses' table...");
            stmt.executeUpdate(DBConfig.CREATE_EXPENSES_TABLE);
            System.out.println("✓ Expenses table created/verified!");
            
            stmt.close();
            
            System.out.println("\n========================================");
            System.out.println("✓ Database initialization complete!");
            System.out.println("========================================\n");
            
        } catch (SQLException e) {
            System.err.println("\n✗ Database initialization failed!");
            System.err.println("Error: " + e.getMessage());
            System.err.println("\nPlease check:");
            System.err.println("  1. MySQL server is running");
            System.err.println("  2. DB_PASSWORD in DBConfig.java is correct");
            System.err.println("  3. MySQL JDBC driver is in lib/ folder\n");
            e.printStackTrace();
        }
    }
    
    /**
     * Execute a SELECT query
     * @param query SQL SELECT query
     * @return ResultSet with query results
     */
    public static ResultSet executeQuery(String query) throws SQLException {
        Statement stmt = getConnection().createStatement();
        return stmt.executeQuery(query);
    }
    
    /**
     * Execute an INSERT, UPDATE, or DELETE query
     * @param query SQL query
     * @return Number of rows affected
     */
    public static int executeUpdate(String query) throws SQLException {
        Statement stmt = getConnection().createStatement();
        int result = stmt.executeUpdate(query);
        stmt.close();
        return result;
    }
    
    /**
     * Get a prepared statement for parameterized queries
     * @param query SQL query with ? placeholders
     * @return PreparedStatement object
     */
    public static PreparedStatement prepareStatement(String query) throws SQLException {
        return getConnection().prepareStatement(query);
    }
    
    /**
     * Close the database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed!");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            System.out.println("✓ Database connection test successful!");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Database connection test failed!");
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }
}
