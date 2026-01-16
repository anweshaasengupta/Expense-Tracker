import java.sql.*;

/**
 * Quick test to verify database and test users
 * Run this to debug login issues
 */
public class DatabaseTest {
    public static void main(String[] args) {
        try {
            System.out.println("========================================");
            System.out.println("   DATABASE TEST - Login Verification");
            System.out.println("========================================\n");
            
            // Initialize database
            System.out.println("1. Initializing Database...");
            DatabaseManager.initializeDatabase();
            System.out.println("✓ Database initialization complete!\n");
            
            // Get connection
            System.out.println("2. Getting Database Connection...");
            Connection conn = DatabaseManager.getConnection();
            System.out.println("✓ Connected!\n");
            
            // List all users
            System.out.println("3. Checking Users in Database...");
            String query = "SELECT user_id, name, email FROM users";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            int userCount = 0;
            while (rs.next()) {
                userCount++;
                String userId = rs.getString("user_id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                System.out.println("   ✓ User: " + userId + " | Name: " + name + " | Email: " + email);
            }
            rs.close();
            stmt.close();
            
            System.out.println("\nTotal users in database: " + userCount + "\n");
            
            if (userCount > 0) {
                System.out.println("========================================");
                System.out.println("  ✓ DATABASE IS WORKING CORRECTLY!");
                System.out.println("========================================");
                System.out.println("\nYou can now login with:");
                System.out.println("  User ID: testuser");
                System.out.println("  Email: test@example.com");
                System.out.println("\nOr any of the other users listed above.");
            } else {
                System.out.println("========================================");
                System.out.println("  ✗ NO USERS FOUND IN DATABASE!");
                System.out.println("========================================");
                System.out.println("\nTroubleshooting:");
                System.out.println("1. Check MySQL is running");
                System.out.println("2. Verify password in DBConfig.java");
                System.out.println("3. Check database exists: 'expense_tracker'");
                System.out.println("4. Check users table exists");
            }
            
            System.out.println("\n");
            
        } catch (Exception e) {
            System.out.println("\n✗ ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
