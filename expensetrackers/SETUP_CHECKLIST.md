# 📋 MySQL Setup Checklist - Step by Step

Complete this checklist to set up your Expense Tracker with MySQL database.

---

## ✅ Phase 1: Prerequisites (30 mins)

### Java Installation
- [ ] Java 8 or higher is installed
  - Check: Open terminal and run `java -version`
  - Should show: `java version "1.8.x"` or higher
  
- [ ] JAVA_HOME environment variable is set
  - Windows: Check System Variables
  - Mac/Linux: Check `echo $JAVA_HOME`

### MySQL Installation
- [ ] MySQL Server downloaded from https://dev.mysql.com/downloads/mysql/
- [ ] MySQL installed successfully
  - Windows: Run installer, complete wizard
  - Mac: Use DMG installer or Homebrew
  - Linux: Use package manager (apt, yum, etc.)
  
- [ ] MySQL Server is running
  - Windows: Check Services (MySQL80)
  - Mac: Run `mysql.server start`
  - Linux: Run `sudo systemctl start mysql`
  
- [ ] MySQL Command Line works
  - Run: `mysql -u root -p`
  - Enter root password
  - Should see: `mysql>`

---

## ✅ Phase 2: JDBC Driver Setup (15 mins)

### Download MySQL Connector/J
- [ ] Visit: https://dev.mysql.com/downloads/connector/j/
- [ ] Download: mysql-connector-java-8.0.x.jar
- [ ] Save to: Downloads folder

### Add to Project
- [ ] Extract ZIP file (if downloaded as ZIP)
- [ ] Locate: `mysql-connector-java-8.0.x.jar`
- [ ] Copy to: `lib/` folder in your project
  - Path: `c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker\lib\`
- [ ] Verify file exists: `lib/mysql-connector-java-8.0.x.jar`

---

## ✅ Phase 3: Configuration (10 mins)

### Update DBConfig.java
- [ ] Open: `src/DBConfig.java`
- [ ] Find line: `public static final String DB_PASSWORD = "password";`
- [ ] Replace `"password"` with your MySQL root password
- [ ] Save file
- [ ] Example:
  ```java
  public static final String DB_PASSWORD = "your_actual_password";
  ```

### Verify Configuration
- [ ] Check DB_URL: `"jdbc:mysql://localhost:3306/expense_tracker"`
- [ ] Check DB_USER: `"root"` (or your MySQL username)
- [ ] Check DB_PASSWORD: Your actual MySQL password
- [ ] Check tables are configured: `USERS_TABLE`, `EXPENSES_TABLE`

---

## ✅ Phase 4: Compilation (20 mins)

### Open Command Prompt / Terminal
- [ ] Navigate to project folder:
  ```bash
  cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
  ```

### Create Output Directory
- [ ] Create `bin/classes` folder (if not exists):
  ```bash
  mkdir bin\classes
  ```

### Compile All Java Files
- [ ] Run compile command:
  
  **Windows (Command Prompt):**
  ```batch
  javac -cp "lib/mysql-connector-java-8.0.x.jar" -d bin\classes src\*.java
  ```
  
  **Mac/Linux (Terminal):**
  ```bash
  javac -cp "lib/mysql-connector-java-8.0.x.jar" -d bin/classes src/*.java
  ```

- [ ] Check for compilation errors
  - No output = Success ✓
  - Error messages = Fix issues before proceeding

### Verify Compilation
- [ ] Check `bin/classes/` folder has `.class` files
- [ ] Should contain files like: `App.class`, `DatabaseManager.class`, etc.

---

## ✅ Phase 5: Run & Initialize Database (15 mins)

### Run Application
- [ ] Run the application:
  
  **Windows (Command Prompt):**
  ```batch
  java -cp "lib/mysql-connector-java-8.0.x.jar;bin/classes" App
  ```
  
  **Mac/Linux (Terminal):**
  ```bash
  java -cp "lib/mysql-connector-java-8.0.x.jar:bin/classes" App
  ```

### Watch for Initialization
- [ ] Console output should show:
  ```
  Initializing database...
  Database created or already exists!
  Users table created or already exists!
  Expenses table created or already exists!
  Database connection established!
  ```

- [ ] If successful: Login window appears ✓
- [ ] If error: Go to "Troubleshooting" section

---

## ✅ Phase 6: Test Application (20 mins)

### Register New User
- [ ] Click "Create Account" button
- [ ] Fill in registration form:
  - Name: John Doe
  - User ID: john123
  - Email: john@example.com
  - Phone: 9876543210
  - Job: Engineer
  - Monthly Income: 50000
- [ ] Click "Register" button
- [ ] Should see: Success message and login
- [ ] User should appear in database

### Login
- [ ] Enter credentials:
  - User ID: john123
  - Email: john@example.com
- [ ] Click "Login" button
- [ ] Should load Main App

### Add Expense
- [ ] Fill in expense form:
  - Category: Food
  - Amount: 500
  - Date: Select from calendar
  - Note: Lunch
- [ ] Click "Add" button
- [ ] Expense should appear in table
- [ ] Database should be updated

### Verify Data Persistence
- [ ] Close application
- [ ] Run application again:
  ```batch
  java -cp "lib/mysql-connector-java-8.0.x.jar;bin/classes" App
  ```
- [ ] Login with same credentials
- [ ] Old expense should still be there ✓

---

## ✅ Phase 7: Verify Database (15 mins)

### Connect to MySQL
- [ ] Open terminal/command prompt
- [ ] Run: `mysql -u root -p`
- [ ] Enter root password

### Check Database
```sql
-- Check database exists
SHOW DATABASES;
-- Should see: expense_tracker ✓

-- Use the database
USE expense_tracker;

-- Check tables
SHOW TABLES;
-- Should see: expenses, users ✓

-- Check users table
SELECT * FROM users;
-- Should see: john123, John Doe, etc. ✓

-- Check expenses table
SELECT * FROM expenses;
-- Should see: Food, 500, etc. ✓

-- Exit
EXIT;
```

---

## 🚨 Troubleshooting Checklist

### Compilation Errors

**Error: "cannot find symbol: class DatabaseManager"**
- [ ] Check all .java files are in `src/` folder
- [ ] Verify new files exist:
  - `src/DBConfig.java`
  - `src/DatabaseManager.java`
- [ ] Try deleting `bin/classes` folder and recompiling

**Error: "package javax.swing does not exist"**
- [ ] Java installation issue
- [ ] Reinstall Java JDK (not JRE)

### Runtime Errors

**Error: "MySQL JDBC Driver not found"**
- [ ] Check JAR file is in `lib/` folder
- [ ] Verify classpath includes the JAR:
  ```
  "lib/mysql-connector-java-8.0.x.jar"
  ```
- [ ] Check exact filename matches

**Error: "Access denied for user 'root'@'localhost'"**
- [ ] Verify MySQL password in `DBConfig.java` is correct
- [ ] Test MySQL connection manually:
  ```bash
  mysql -u root -p
  # Enter password
  ```
- [ ] If manual connection fails, reset MySQL password

**Error: "Communications link failure"**
- [ ] MySQL server is not running
- [ ] Start MySQL:
  - Windows: `net start MySQL80`
  - Mac: `mysql.server start`
  - Linux: `sudo systemctl start mysql`
- [ ] Verify it's running on localhost:3306

**Error: "Database 'expense_tracker' doesn't exist"**
- [ ] This error should not occur - DatabaseManager creates it
- [ ] Check Application.out for initialization messages
- [ ] Try running: `DatabaseManager.initializeDatabase()` again
- [ ] Or manually run: `setup.sql`

### Database Errors

**Can't connect to MySQL server**
- [ ] Is MySQL running? Check services/processes
- [ ] Is it listening on localhost:3306?
- [ ] Is there a firewall blocking connections?

**Database is empty after adding expenses**
- [ ] Close application (forces commit)
- [ ] Close and reopen application
- [ ] Check database manually with `SELECT` queries

---

## ✅ Final Verification

### Success Indicators
- [ ] Application starts without errors
- [ ] Can register new user
- [ ] User data saved to database
- [ ] Can login with registered credentials
- [ ] Can add expenses
- [ ] Expenses appear in table
- [ ] Can delete expenses
- [ ] Data persists after restart
- [ ] Database has users and expenses tables
- [ ] Multiple users can use the application

### Console Output Should Show
```
Initializing database...
Database connection established!
Users table created or already exists!
Expenses table created or already exists!
Database connection closed!
Users loaded from database! Total: 1
Expense saved to database!
```

---

## 📱 File Locations Reference

| Component | Path |
|-----------|------|
| Project Root | `c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker` |
| Source Files | `src\` |
| Compiled Classes | `bin\classes\` |
| JDBC Driver | `lib\mysql-connector-java-8.0.x.jar` |
| Configuration | `src\DBConfig.java` |
| Database Manager | `src\DatabaseManager.java` |
| Database Script | `setup.sql` |

---

## 🔧 Useful Commands

### Windows (Command Prompt)

Navigate to project:
```batch
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
```

Compile:
```batch
javac -cp "lib/mysql-connector-java-8.0.x.jar" -d bin\classes src\*.java
```

Run:
```batch
java -cp "lib/mysql-connector-java-8.0.x.jar;bin\classes" App
```

Connect to MySQL:
```batch
mysql -u root -p
```

### Mac/Linux (Terminal)

Navigate to project:
```bash
cd ~/Desktop/java/ExpenseTracker/expensetracker
```

Compile:
```bash
javac -cp "lib/mysql-connector-java-8.0.x.jar" -d bin/classes src/*.java
```

Run:
```bash
java -cp "lib/mysql-connector-java-8.0.x.jar:bin/classes" App
```

Connect to MySQL:
```bash
mysql -u root -p
```

---

## 📞 Getting Help

### Documentation Files
- [MYSQL_SETUP.md](MYSQL_SETUP.md) - Detailed setup guide
- [MYSQL_QUICK_REFERENCE.md](MYSQL_QUICK_REFERENCE.md) - API reference
- [CONVERSION_SUMMARY.md](CONVERSION_SUMMARY.md) - What changed
- [ARCHITECTURE.md](ARCHITECTURE.md) - System architecture
- [README_MySQL.md](README_MySQL.md) - Project overview

### External Resources
- MySQL: https://dev.mysql.com/doc/
- JDBC: https://dev.mysql.com/doc/connector-j/8.0/en/
- Java: https://www.oracle.com/java/technologies/javase-downloads.html

---

## ✨ Next Steps

After successful setup:

1. **Explore the Application**
   - Try different features
   - Add multiple expenses
   - View charts and analytics

2. **Understand the Code**
   - Read through DatabaseManager.java
   - Review how ExpenseManager uses database
   - Check UserManager for user operations

3. **Customize** (Optional)
   - Add more expense categories
   - Enhance UI
   - Add reporting features

4. **Backup Your Data**
   - Backup MySQL database regularly
   - Export data to CSV if needed

---

**Congratulations!** 🎉

Your Expense Tracker is now running with MySQL database connectivity!

---

**Checklist Version:** 1.0  
**Last Updated:** December 13, 2025
