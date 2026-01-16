# Quick Reference: MySQL Database Integration

## New Files Created

### 1. **DBConfig.java**
Database configuration constants and SQL statements.

**Key Constants:**
```java
DBConfig.DB_URL         // MySQL connection URL
DBConfig.DB_USER        // MySQL username (default: "root")
DBConfig.DB_PASSWORD    // MySQL password (CHANGE THIS!)
DBConfig.USERS_TABLE    // "users"
DBConfig.EXPENSES_TABLE // "expenses"
```

---

### 2. **DatabaseManager.java**
Manages all database connections and operations.

**Key Methods:**
```java
// Get database connection
Connection conn = DatabaseManager.getConnection();

// Initialize database (creates tables)
DatabaseManager.initializeDatabase();

// Close connection
DatabaseManager.closeConnection();

// Execute SELECT query
ResultSet rs = DatabaseManager.executeQuery(sql);

// Execute INSERT/UPDATE/DELETE
int rows = DatabaseManager.executeUpdate(sql);

// Use prepared statements (safe from SQL injection)
PreparedStatement pstmt = DatabaseManager.prepareStatement(sql);
```

---

## Modified Files

### 3. **ExpenseManager.java**
Converted from CSV file storage to MySQL database.

**Changes:**
```java
// OLD: manager.loadFromFile();
// NEW: manager.setCurrentUser(userId);

// All expenses now stored in database
addExpense()        // Inserts into DB
removeExpense()     // Deletes from DB
updateExpense()     // Updates in DB
loadFromDatabase()  // Loads user's expenses from DB
```

---

### 4. **UserManager.java**
Converted from text file storage to MySQL database.

**Changes:**
```java
// All users now stored in database
loginUser()         // Validates against database
registerUser()      // Saves new user to database
loadUsers()         // Loads from database
saveUser()          // NEW method to save individual user
userExists()        // Checks database
```

---

### 5. **App.java**
Updated main entry point with database initialization.

```java
public class App {
    public static void main(String[] args) throws Exception {
        // Initialize database
        DatabaseManager.initializeDatabase();
        
        // Start application
        UserManager userManager = new UserManager();
        new LoginFrame(userManager, um -> {
            new MainApp(um);
        }).setVisible(true);
    }
}
```

---

### 6. **MainApp.java**
Updated to use database instead of files.

```java
// OLD: manager.loadFromFile();
// NEW: manager.setCurrentUser(currentUser.getUserId());
```

---

## Setup Checklist

- [ ] Download MySQL Server (https://dev.mysql.com/downloads/mysql/)
- [ ] Download MySQL Connector/J (https://dev.mysql.com/downloads/connector/j/)
- [ ] Add `mysql-connector-java-8.x.x.jar` to `lib/` folder
- [ ] Update password in [DBConfig.java](src/DBConfig.java)
- [ ] Verify MySQL is running
- [ ] Compile with: `javac -cp "lib/mysql-connector-java-8.x.x.jar" -d bin/classes src/*.java`
- [ ] Run with: `java -cp "lib/mysql-connector-java-8.x.x.jar;bin/classes" App`

---

## Database Tables

### users
```
user_id (PK)      | VARCHAR(50)
name              | VARCHAR(100)
email             | VARCHAR(100) UNIQUE
phone_number      | VARCHAR(20)
job_name          | VARCHAR(100)
monthly_income    | DOUBLE
created_at        | TIMESTAMP
```

### expenses
```
id (PK)           | INT AUTO_INCREMENT
user_id (FK)      | VARCHAR(50)
category          | VARCHAR(100)
amount            | DOUBLE
date              | DATE
note              | VARCHAR(255)
created_at        | TIMESTAMP
```

---

## Common Operations

### Get All Expenses for User
```java
manager.setCurrentUser(userId);
List<Expense> expenses = manager.getExpenses();
```

### Add Expense
```java
Expense e = new Expense("Food", 500, "2025-12-13", "Lunch");
manager.addExpense(e);  // Automatically saved to database
```

### Remove Expense
```java
manager.removeExpense(0);  // Automatically deleted from database
```

### Login User
```java
UserManager userManager = new UserManager();
boolean success = userManager.loginUser("user123", "user@email.com");
if (success) {
    User user = userManager.getCurrentUser();
}
```

### Register User
```java
boolean success = userManager.registerUser(
    "John Doe",
    "john123",
    "john@example.com",
    "9876543210",
    "Engineer",
    50000
);
```

---

## Error Handling

### Connection Error
```
Error: MySQL JDBC Driver not found
→ Add mysql-connector-java JAR to lib/ folder
```

### Authentication Error
```
Error: Access denied for user 'root'
→ Update DB_PASSWORD in DBConfig.java
```

### Database Not Found
```
Error: Database 'expense_tracker' doesn't exist
→ Run DatabaseManager.initializeDatabase() first
```

---

## Important Notes

⚠️ **Security:**
- Change default password in DBConfig.java
- Never commit credentials to version control
- Consider using environment variables for production

⚠️ **Backward Compatibility:**
- Old CSV/TXT files are no longer used
- First run will create tables automatically
- No migration from old files is automatic

✓ **Advantages:**
- Multi-user support
- Persistent data storage
- Query flexibility
- Better performance for large datasets
- Automatic backups possible

---

**Last Updated:** December 13, 2025
