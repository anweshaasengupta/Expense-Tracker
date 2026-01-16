import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private Map<String, User> users = new HashMap<>();
    private User currentUser;

    public UserManager() {
        loadUsers();
    }

    /**
     * Load all users from database
     */
    public void loadUsers() {
        users.clear();
        String query = "SELECT user_id, name, email, phone_number, job_name, monthly_income FROM " + 
                       DBConfig.USERS_TABLE;

        try {
            Statement stmt = DatabaseManager.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String userId = rs.getString("user_id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String phoneNumber = rs.getString("phone_number");
                String jobName = rs.getString("job_name");
                double monthlyIncome = rs.getDouble("monthly_income");

                User user = new User(name, userId, email, phoneNumber, jobName, monthlyIncome);
                users.put(userId, user);
                System.out.println("Loaded user: " + userId + " (" + email + ")");
            }

            rs.close();
            stmt.close();
            System.out.println("Users loaded from database! Total: " + users.size());
        } catch (SQLException e) {
            System.err.println("Error loading users from database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Save a user to database
     */
    public void saveUser(User user) throws SQLException {
        String query = "INSERT INTO " + DBConfig.USERS_TABLE + 
                      " (user_id, name, email, phone_number, job_name, monthly_income) " +
                      "VALUES (?, ?, ?, ?, ?, ?)";

        PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
        pstmt.setString(1, user.getUserId());
        pstmt.setString(2, user.getName());
        pstmt.setString(3, user.getEmail());
        pstmt.setString(4, user.getPhoneNumber());
        pstmt.setString(5, user.getJobName());
        pstmt.setDouble(6, user.getMonthlyIncome());
        int rows = pstmt.executeUpdate();
        pstmt.close();
        System.out.println("User saved to database! Rows affected: " + rows);
    }

    /**
     * Login user by verifying userId and email
     */
    public boolean loginUser(String userId, String email) {
        System.out.println("\n>>> Attempting login for: " + userId + " / " + email);
        
        // Check hardcoded test users first (for backup)
        if ((userId.equals("testuser") && email.equals("test@example.com")) ||
            (userId.equals("john123") && email.equals("john@example.com")) ||
            (userId.equals("jane456") && email.equals("jane@example.com"))) {
            
            System.out.println(">>> ✓ Using hardcoded test user");
            
            // Create hardcoded test user
            if (userId.equals("testuser")) {
                currentUser = new User("Test User", "testuser", "test@example.com", "1234567890", "Tester", 45000);
            } else if (userId.equals("john123")) {
                currentUser = new User("John Doe", "john123", "john@example.com", "9876543210", "Engineer", 50000);
            } else if (userId.equals("jane456")) {
                currentUser = new User("Jane Smith", "jane456", "jane@example.com", "8765432109", "Designer", 55000);
            }
            
            // Ensure hardcoded test user exists in database (for foreign key constraint)
            if (!userExists(userId)) {
                try {
                    saveUser(currentUser);
                    System.out.println(">>> ✓ Test user saved to database");
                } catch (SQLException e) {
                    System.err.println(">>> Warning: Could not save test user to database: " + e.getMessage());
                }
            }
            
            users.put(userId, currentUser);
            System.out.println(">>> ✓ User logged in successfully: " + currentUser.getName() + "\n");
            return true;
        }
        
        // Try database login
        System.out.println(">>> Querying database...");
        
        // Reload users from database to ensure fresh data
        loadUsers();
        
        String query = "SELECT * FROM " + DBConfig.USERS_TABLE + 
                      " WHERE user_id = ? AND email = ?";

        try {
            PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            pstmt.setString(1, userId);
            pstmt.setString(2, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                String phoneNumber = rs.getString("phone_number");
                String jobName = rs.getString("job_name");
                double monthlyIncome = rs.getDouble("monthly_income");

                currentUser = new User(name, userId, email, phoneNumber, jobName, monthlyIncome);
                users.put(userId, currentUser);
                
                rs.close();
                pstmt.close();
                System.out.println(">>> ✓ User logged in successfully: " + name + "\n");
                return true;
            }

            rs.close();
            pstmt.close();
            System.out.println(">>> ✗ User not found in database");
            
        } catch (SQLException e) {
            System.err.println(">>> Error during login: " + e.getMessage());
        }

        // Fallback: check in-memory users map
        System.out.println(">>> Checking in-memory users (" + users.size() + " users loaded)...");
        for (User user : users.values()) {
            System.out.println(">>>   Available: " + user.getUserId() + " / " + user.getEmail());
            if (user.getUserId().equals(userId) && user.getEmail().equals(email)) {
                currentUser = user;
                System.out.println(">>> ✓ User found in memory!\n");
                return true;
            }
        }
        
        System.out.println(">>> ✗ Login failed!\n");
        return false;
    }

    /**
     * Register a new user
     */
    public boolean registerUser(String name, String userId, String email, String phoneNumber,
                               String jobName, double monthlyIncome) {
        // Check if user_id already exists
        if (userExists(userId)) {
            System.err.println("Registration failed: User ID already exists!");
            return false;
        }
        
        // Check if email already exists
        if (emailExists(email)) {
            System.err.println("Registration failed: Email already registered!");
            return false;
        }

        User newUser = new User(name, userId, email, phoneNumber, jobName, monthlyIncome);
        
        try {
            saveUser(newUser);
            users.put(userId, newUser);
            currentUser = newUser;
            System.out.println("User registered successfully: " + userId + " / " + email);
            return true;
        } catch (SQLException e) {
            System.err.println("Error during registration: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Check if email already exists in database
     */
    public boolean emailExists(String email) {
        String query = "SELECT email FROM " + DBConfig.USERS_TABLE + " WHERE email = ?";

        try {
            PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            boolean exists = rs.next();
            rs.close();
            pstmt.close();
            return exists;
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
        }
        return false;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean userExists(String userId) {
        String query = "SELECT user_id FROM " + DBConfig.USERS_TABLE + " WHERE user_id = ?";

        try {
            PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();
            boolean exists = rs.next();
            rs.close();
            pstmt.close();
            return exists;
        } catch (SQLException e) {
            System.err.println("Error checking user existence: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Deprecated: File-based save (use database instead)
     */
    public void saveUsers() {
        System.out.println("File save disabled. Using database instead.");
    }
}
