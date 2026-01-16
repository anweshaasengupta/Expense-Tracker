# Expense Tracker - MySQL Database Version

## 📊 Overview

This is an enhanced version of the Expense Tracker application with **MySQL Database Integration**. The application now stores all user and expense data in a MySQL database instead of local CSV/TXT files, providing better scalability, multi-user support, and data persistence.

---

## ✨ Key Features

- ✅ **Multi-user Support** - Each user has isolated expense data
- ✅ **MySQL Database** - Persistent, reliable data storage
- ✅ **User Authentication** - Login and registration system
- ✅ **Expense Management** - Add, view, delete, and filter expenses
- ✅ **Financial Analytics** - Charts and summaries
- ✅ **Data Integrity** - Foreign keys prevent data inconsistencies
- ✅ **Easy Setup** - Automatic database initialization

---

## 📁 Project Structure

```
expensetracker/
├── src/
│   ├── App.java                 (Main entry point)
│   ├── MainApp.java             (GUI main window)
│   ├── LoginFrame.java          (Login & Registration)
│   ├── MainGUI_old.java         (Legacy)
│   ├── ExpenseManager.java       (Database operations)
│   ├── UserManager.java          (User database operations)
│   ├── DatabaseManager.java      (NEW - Connection management)
│   ├── DBConfig.java             (NEW - Configuration)
│   ├── Expense.java              (Data model)
│   ├── User.java                 (Data model)
│   ├── ChartPanel.java           (Charts & visualization)
│   └── CalendarPopup.java        (Calendar UI)
├── lib/
│   └── mysql-connector-java-8.x.x.jar    (NEW - Required)
├── bin/
│   ├── classes/
│   └── expenses.csv              (Legacy - no longer used)
├── data/
│   └── users.txt                 (Legacy - no longer used)
├── MYSQL_SETUP.md                (NEW - Detailed setup guide)
├── MYSQL_QUICK_REFERENCE.md      (NEW - Quick reference)
├── setup.sql                      (NEW - SQL script)
└── README.md                      (This file)
```

---

## 🚀 Quick Start

### Prerequisites
- Java 8 or higher
- MySQL Server (5.7+)
- MySQL Connector/J JAR file

### Installation

1. **Download MySQL JDBC Driver**
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Extract and copy `mysql-connector-java-8.x.x.jar` to `lib/` folder

2. **Configure Database Credentials**
   - Edit `src/DBConfig.java`
   - Update `DB_PASSWORD` with your MySQL password

3. **Compile**
   ```bash
   javac -cp "lib/mysql-connector-java-8.x.x.jar" -d bin/classes src/*.java
   ```

4. **Run**
   ```bash
   java -cp "lib/mysql-connector-java-8.x.x.jar;bin/classes" App
   ```

The application will automatically create the database and tables on first run!

---

## 📋 Database Schema

### Users Table
Stores user information with authentication details.

| Column | Type | Constraints |
|--------|------|-------------|
| `user_id` | VARCHAR(50) | PRIMARY KEY |
| `name` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(100) | NOT NULL, UNIQUE |
| `phone_number` | VARCHAR(20) | - |
| `job_name` | VARCHAR(100) | - |
| `monthly_income` | DOUBLE | - |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

### Expenses Table
Stores expense records linked to users.

| Column | Type | Constraints |
|--------|------|-------------|
| `id` | INT | PRIMARY KEY, AUTO_INCREMENT |
| `user_id` | VARCHAR(50) | FOREIGN KEY → users.user_id |
| `category` | VARCHAR(100) | NOT NULL |
| `amount` | DOUBLE | NOT NULL |
| `date` | DATE | NOT NULL |
| `note` | VARCHAR(255) | - |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

---

## 🔧 New Classes

### **DBConfig.java**
Configuration class for database connection details.

```java
// Database credentials
DBConfig.DB_URL = "jdbc:mysql://localhost:3306/expense_tracker"
DBConfig.DB_USER = "root"
DBConfig.DB_PASSWORD = "your_password"

// Table names
DBConfig.USERS_TABLE = "users"
DBConfig.EXPENSES_TABLE = "expenses"
```

### **DatabaseManager.java**
Manages all database connections and operations.

**Key Methods:**
```java
// Get active connection
Connection getConnection()

// Initialize database and create tables
void initializeDatabase()

// Execute SELECT query
ResultSet executeQuery(String query)

// Execute INSERT/UPDATE/DELETE
int executeUpdate(String query)

// Get prepared statement
PreparedStatement prepareStatement(String query)

// Close connection
void closeConnection()
```

---

## 📝 Code Changes Summary

### ExpenseManager.java
**Before (File-based):**
```java
manager.loadFromFile();   // Load from CSV
manager.saveToFile();     // Save to CSV
```

**After (Database):**
```java
manager.setCurrentUser(userId);     // Load from database
manager.addExpense(expense);        // Save to database
manager.loadFromDatabase();         // Reload from database
```

### UserManager.java
**Before (File-based):**
```java
loadUsers();    // Load from text file
saveUsers();    // Save to text file
```

**After (Database):**
```java
loadUsers();              // Load from database
saveUser(user);           // Save individual user
loginUser(id, email);     // Validate against database
registerUser(...);        // Register new user
```

### App.java
**Before:**
```java
System.out.println("Hello, World!");
```

**After:**
```java
DatabaseManager.initializeDatabase();
UserManager userManager = new UserManager();
new LoginFrame(userManager, um -> new MainApp(um)).setVisible(true);
```

---

## 🔐 Security Notes

⚠️ **Important:**
- Change the default MySQL password in `DBConfig.java`
- Never commit credentials to version control
- For production, use environment variables:
  ```java
  String password = System.getenv("DB_PASSWORD");
  ```

---

## 📊 Usage Example

### Register a User
```java
UserManager userManager = new UserManager();
userManager.registerUser(
    "John Doe",           // name
    "john123",            // userId
    "john@example.com",   // email
    "9876543210",         // phoneNumber
    "Software Engineer",  // jobName
    50000.00              // monthlyIncome
);
```

### Add an Expense
```java
ExpenseManager manager = new ExpenseManager();
manager.setCurrentUser("john123");

Expense expense = new Expense(
    "Food",               // category
    500.00,              // amount
    "2025-12-13",        // date
    "Lunch at restaurant" // note
);
manager.addExpense(expense);  // Automatically saved to database
```

### Login User
```java
UserManager userManager = new UserManager();
boolean success = userManager.loginUser("john123", "john@example.com");

if (success) {
    User user = userManager.getCurrentUser();
    System.out.println("Welcome " + user.getName());
}
```

---

## 🛠️ Troubleshooting

### Error: "MySQL JDBC Driver not found"
```
Solution: Add mysql-connector-java-8.x.x.jar to lib/ folder
```

### Error: "Access denied for user 'root'@'localhost'"
```
Solution: Update DB_PASSWORD in DBConfig.java with correct password
```

### Error: "Communications link failure"
```
Solution: Make sure MySQL server is running
  Windows: Services → MySQL80 (or your version)
  Mac: mysql.server start
  Linux: sudo systemctl start mysql
```

### Error: "Database doesn't exist"
```
Solution: Run DatabaseManager.initializeDatabase() first
          The database will be created automatically
```

---

## 🔄 Migration from Old Version

The application **automatically handles** the transition from file-based storage to database:

1. Old CSV/TXT files are no longer used
2. First run creates the MySQL database
3. Users must re-register with the new system
4. All new data is stored in MySQL

---

## 📚 Documentation

- [MYSQL_SETUP.md](MYSQL_SETUP.md) - Detailed setup instructions
- [MYSQL_QUICK_REFERENCE.md](MYSQL_QUICK_REFERENCE.md) - Quick API reference
- [setup.sql](setup.sql) - SQL script for manual database setup

---

## 📦 Dependencies

- **Java 8+**
- **MySQL Server 5.7+**
- **MySQL Connector/J 8.0+** (included in lib/)
- **Swing** (included in Java)

---

## 🎯 Future Enhancements

- [ ] Password encryption for user authentication
- [ ] Advanced expense filtering and search
- [ ] Budget alerts and notifications
- [ ] Expense categories with custom names
- [ ] CSV export functionality
- [ ] Monthly/yearly reports
- [ ] Cloud database support
- [ ] Mobile app integration

---

## 📄 License

This project is open source and free to use.

---

## 👨‍💻 Developer

**Updated:** December 13, 2025  
**Version:** 2.0 (MySQL Integration)  

For questions or issues, refer to [MYSQL_SETUP.md](MYSQL_SETUP.md) or [MYSQL_QUICK_REFERENCE.md](MYSQL_QUICK_REFERENCE.md).

---

## ✅ Verification Checklist

- [ ] MySQL Server installed and running
- [ ] `mysql-connector-java-8.x.x.jar` in `lib/` folder
- [ ] `DBConfig.java` updated with correct password
- [ ] Code compiles without errors
- [ ] Application starts successfully
- [ ] Database tables created automatically
- [ ] Can register new user
- [ ] Can login with registered user
- [ ] Can add/view expenses
- [ ] Data persists after restart

---

**Happy Expense Tracking! 💰**
