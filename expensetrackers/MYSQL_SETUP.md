# MySQL Database Setup Guide for Expense Tracker

## Overview
The Expense Tracker application has been converted from file-based storage (CSV/TXT) to **MySQL Database** connectivity. This guide will help you set up and configure the database.

---

## Prerequisites

1. **MySQL Server** installed and running (Download from https://dev.mysql.com/downloads/mysql/)
2. **MySQL JDBC Driver** (mysql-connector-java JAR file)
3. Java 8 or higher

---

## Step 1: Install MySQL JDBC Driver

### Option A: Add JAR to lib folder (Recommended)
1. Download MySQL Connector/J from: https://dev.mysql.com/downloads/connector/j/
2. Extract the `.zip` file
3. Copy `mysql-connector-java-8.x.x.jar` to your project's `lib/` folder:
   ```
   expensetracker/lib/mysql-connector-java-8.x.x.jar
   ```

### Option B: Add to Classpath in IDE
If using Eclipse, VS Code, or IntelliJ:
- Right-click project → Build Path → Add External Archives
- Select the mysql-connector-java JAR file

---

## Step 2: Configure Database Credentials

Edit the [DBConfig.java](src/DBConfig.java) file:

```java
public static final String DB_URL = "jdbc:mysql://localhost:3306/expense_tracker";
public static final String DB_USER = "root";
public static final String DB_PASSWORD = "your_mysql_password"; // Change this!
```

**Change the password to match your MySQL root password.**

---

## Step 3: Initialize Database (First Time Only)

In your main entry point (or App.java), add this initialization code **before creating the LoginFrame**:

```java
// Initialize database and create tables
DatabaseManager.initializeDatabase();
```

**Example in App.java:**
```java
public class App {
    public static void main(String[] args) throws Exception {
        // Initialize MySQL database
        DatabaseManager.initializeDatabase();
        
        // Start the application
        UserManager userManager = new UserManager();
        new LoginFrame(userManager, um -> {
            new MainApp(um);
        }).setVisible(true);
    }
}
```

---

## Step 4: Database Schema

The application will automatically create two tables:

### Users Table
```sql
CREATE TABLE users (
    user_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    job_name VARCHAR(100),
    monthly_income DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)
```

### Expenses Table
```sql
CREATE TABLE expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    category VARCHAR(100) NOT NULL,
    amount DOUBLE NOT NULL,
    date DATE NOT NULL,
    note VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
)
```

---

## Step 5: Test the Connection

You can test the database connection by running this code:

```java
try {
    Connection conn = DatabaseManager.getConnection();
    System.out.println("✓ Database connected successfully!");
    DatabaseManager.closeConnection();
} catch (SQLException e) {
    System.err.println("✗ Database connection failed: " + e.getMessage());
    e.printStackTrace();
}
```

---

## Key Changes Made to Your Code

### 1. **DBConfig.java** (NEW)
   - Contains database configuration constants
   - SQL statements for table creation

### 2. **DatabaseManager.java** (NEW)
   - Manages database connections
   - Provides methods: `getConnection()`, `initializeDatabase()`, `closeConnection()`

### 3. **ExpenseManager.java** (UPDATED)
   - Now uses MySQL instead of CSV files
   - New method: `setCurrentUser(userId)` - loads expenses from database
   - Automatic save/delete/update to database
   - Old `loadFromFile()`/`saveToFile()` methods disabled

### 4. **UserManager.java** (UPDATED)
   - Now uses MySQL instead of text files
   - All CRUD operations connect to database
   - New method: `saveUser(User)` - saves individual user
   - Old `loadUsers()`/`saveUsers()` now use database

### 5. **MainApp.java** (UPDATED)
   - Changed from `manager.loadFromFile()` to `manager.setCurrentUser(userId)`
   - This loads user-specific expenses from database

---

## Compilation Instructions

### On Windows (Command Prompt):

```batch
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker

# Compile with MySQL driver
javac -cp "lib/mysql-connector-java-8.x.x.jar" -d bin/classes src/*.java

# Run the application
java -cp "lib/mysql-connector-java-8.x.x.jar;bin/classes" App
```

### On Mac/Linux (Terminal):

```bash
cd ~/Desktop/java/ExpenseTracker/expensetracker

# Compile with MySQL driver
javac -cp "lib/mysql-connector-java-8.x.x.jar" -d bin/classes src/*.java

# Run the application
java -cp "lib/mysql-connector-java-8.x.x.jar:bin/classes" App
```

---

## Verify MySQL Installation

### Windows Command Prompt:
```bash
mysql -u root -p
# Enter your password when prompted
mysql> SHOW DATABASES;
mysql> EXIT;
```

### Mac/Linux Terminal:
```bash
mysql -u root -p
# Enter your password when prompted
mysql> SHOW DATABASES;
mysql> EXIT;
```

---

## Troubleshooting

### Error: "MySQL JDBC Driver not found"
- **Solution:** Download and add `mysql-connector-java-8.x.x.jar` to `lib/` folder
- Ensure classpath includes the JAR file during compilation

### Error: "Access denied for user 'root'@'localhost'"
- **Solution:** Update `DB_PASSWORD` in [DBConfig.java](src/DBConfig.java) with correct MySQL password
- Verify MySQL server is running

### Error: "Database 'expense_tracker' doesn't exist"
- **Solution:** Run `DatabaseManager.initializeDatabase()` in your main method first

### Error: "Connection refused"
- **Solution:** Make sure MySQL server is running
  - Windows: Start MySQL via Services or Command Prompt
  - Mac: `mysql.server start`
  - Linux: `sudo systemctl start mysql`

---

## File Operations (DEPRECATED)

The following file-based operations are **NO LONGER USED**:
- `expenses.csv` - Replaced by `expenses` table
- `data/users.txt` - Replaced by `users` table

These files will be ignored by the application now.

---

## Benefits of Database Migration

✓ **Multi-user support** - Each user has isolated data  
✓ **Data persistence** - No manual file management  
✓ **Query flexibility** - Easy filtering, sorting, searching  
✓ **Scalability** - Handle large datasets efficiently  
✓ **Data integrity** - Foreign keys prevent orphaned records  
✓ **Concurrent access** - Multiple users at once  

---

## Next Steps

1. Install MySQL and JDBC driver
2. Update `DBConfig.java` with your credentials
3. Add database initialization code
4. Compile and test the application
5. All data will be stored in MySQL database automatically

---

## Need Help?

For issues with MySQL:
- MySQL Documentation: https://dev.mysql.com/doc/
- MySQL Connector/J: https://dev.mysql.com/doc/connector-j/8.0/en/

---

**Version:** 1.0  
**Date:** December 13, 2025  
**Status:** Ready for production
