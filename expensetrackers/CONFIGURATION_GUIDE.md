# 🔧 DBConfig.java Configuration Guide

## ✅ Files Created

I've successfully created the following files for your Expense Tracker project:

1. **src/DBConfig.java** - Database configuration constants
2. **src/DatabaseManager.java** - Database connection manager

---

## ⚙️ Configuration Steps

### Step 1: Update Your MySQL Password

Open `src/DBConfig.java` and change this line:

```java
public static final String DB_PASSWORD = "your_mysql_password";
```

**Replace with your actual MySQL password:**

```java
public static final String DB_PASSWORD = "MyActualPassword123";
```

### Step 2: Verify Other Settings (Optional)

If your MySQL setup is different, you may need to adjust:

```java
// Change port if MySQL runs on different port (default is 3306)
public static final String DB_URL = "jdbc:mysql://localhost:3306/expense_tracker";

// Change username if not using 'root'
public static final String DB_USER = "root";
```

---

## 📋 What's in DBConfig.java

### Connection Settings

- **DB_URL**: `jdbc:mysql://localhost:3306/expense_tracker`
- **DB_USER**: `root`
- **DB_PASSWORD**: `your_mysql_password` ⚠️ **CHANGE THIS!**

### Table Names

- **USERS_TABLE**: `users`
- **EXPENSES_TABLE**: `expenses`

### SQL Schemas

- **CREATE_USERS_TABLE**: SQL to create users table
- **CREATE_EXPENSES_TABLE**: SQL to create expenses table
- **CREATE_DATABASE**: SQL to create database

---

## 🚀 Next Steps

### 1. Install MySQL JDBC Driver

Download from: https://dev.mysql.com/downloads/connector/j/

Extract and copy `mysql-connector-java-8.x.x.jar` to your `lib/` folder:

```
expensetracker/lib/mysql-connector-java-8.x.x.jar
```

### 2. Update DBConfig.java Password

Edit `src/DBConfig.java` and change the password.

### 3. Compile Your Project

**Windows (Command Prompt):**

```batch
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/*.java
```

**Mac/Linux:**

```bash
javac -cp "lib/mysql-connector-java-8.0.33.jar" -d bin src/*.java
```

### 4. Run Your Application

**Windows:**

```batch
java -cp "lib/mysql-connector-java-8.0.33.jar;bin" App
```

**Mac/Linux:**

```bash
java -cp "lib/mysql-connector-java-8.0.33.jar:bin" App
```

---

## 🔍 How It Works

### DatabaseManager.java Features

1. **getConnection()** - Gets/creates database connection
2. **initializeDatabase()** - Creates database and tables automatically
3. **executeQuery()** - Runs SELECT queries
4. **executeUpdate()** - Runs INSERT/UPDATE/DELETE queries
5. **prepareStatement()** - Creates prepared statements (used by your code)
6. **closeConnection()** - Closes database connection
7. **testConnection()** - Tests if connection works

### Automatic Initialization

When you run your app, it will:

1. Connect to MySQL server
2. Create `expense_tracker` database (if doesn't exist)
3. Create `users` table (if doesn't exist)
4. Create `expenses` table (if doesn't exist)
5. Ready to use!

---

## 🧪 Test Your Configuration

Create a test file to verify everything works:

**TestConnection.java:**

```java
public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...\n");

        // Test connection
        if (DatabaseManager.testConnection()) {
            System.out.println("\n✓ Configuration is correct!");

            // Initialize database
            DatabaseManager.initializeDatabase();

            System.out.println("\n✓ Database is ready to use!");
        } else {
            System.out.println("\n✗ Configuration needs fixing!");
            System.out.println("Check DBConfig.java settings.");
        }
    }
}
```

**Compile and run:**

```batch
javac -cp "lib/mysql-connector-java-8.0.33.jar" TestConnection.java
java -cp "lib/mysql-connector-java-8.0.33.jar;." TestConnection
```

---

## ⚠️ Common Issues

### Issue 1: "JDBC Driver not found"

**Solution:** Download and add `mysql-connector-java-8.x.x.jar` to `lib/` folder

### Issue 2: "Access denied for user 'root'"

**Solution:** Update `DB_PASSWORD` in `DBConfig.java` with correct password

### Issue 3: "Connection refused"

**Solution:** Start MySQL server

- Windows: Services → MySQL80
- Mac: `mysql.server start`
- Linux: `sudo systemctl start mysql`

### Issue 4: "Unknown database"

**Solution:** Run `DatabaseManager.initializeDatabase()` - it creates the database automatically

---

## 📚 Additional Resources

- [MYSQL_SETUP.md](MYSQL_SETUP.md) - Complete setup guide
- [MYSQL_QUICK_REFERENCE.md](MYSQL_QUICK_REFERENCE.md) - API reference
- [setup.sql](setup.sql) - Manual SQL setup script
- [00_START_HERE.md](00_START_HERE.md) - Project overview

---

## ✅ Checklist

- [ ] MySQL Server installed and running
- [ ] `mysql-connector-java-8.x.x.jar` in `lib/` folder
- [ ] Updated `DB_PASSWORD` in `src/DBConfig.java`
- [ ] Compiled project successfully
- [ ] Application starts without errors
- [ ] Database and tables created automatically

---

## 🎯 Summary

Your `DBConfig.java` is now configured with:

- Database URL: `jdbc:mysql://localhost:3306/expense_tracker`
- Username: `root`
- Password: **You need to change this!**
- Table schemas for users and expenses

**Just update the password and you're ready to go!** 🚀
