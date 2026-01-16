# Expense Tracker - MySQL Architecture

## System Architecture Diagram

```
┌──────────────────────────────────────────────────────────────────┐
│                    EXPENSE TRACKER APPLICATION                   │
└──────────────────────────────────────────────────────────────────┘
                                 │
                    ┌────────────┴────────────┐
                    ▼                         ▼
            ┌──────────────────┐    ┌──────────────────┐
            │   LoginFrame     │    │   MainApp (GUI)  │
            │  (User Login)    │    │ (Main Interface) │
            └────────┬─────────┘    └────────┬─────────┘
                     │                       │
                     └───────────┬───────────┘
                                 ▼
                    ┌────────────────────────┐
                    │   UserManager          │
                    │  (User Operations)     │
                    └───────────┬────────────┘
                                 │
                    ┌────────────┴───────────────┐
                    │                            │
                    ▼                            ▼
        ┌──────────────────────┐   ┌───────────────────────┐
        │  ExpenseManager      │   │   DatabaseManager     │
        │ (Expense Operations) │   │  (DB Connection)      │
        └──────────┬───────────┘   └──────────┬────────────┘
                   │                          │
                   └──────────────┬───────────┘
                                  ▼
                    ┌──────────────────────────┐
                    │     DBConfig             │
                    │ (Database Configuration) │
                    └──────────────┬───────────┘
                                   │
                    ┌──────────────┴──────────────┐
                    │                             │
                    ▼                             ▼
        ┌────────────────────┐      ┌─────────────────────┐
        │  MySQL Database    │      │  JDBC Driver        │
        │ (expense_tracker)  │◄────►│ (Connection Bridge) │
        └────────────────────┘      └─────────────────────┘
                    │
        ┌───────────┴───────────┐
        ▼                       ▼
    ┌────────┐            ┌────────────┐
    │ users  │            │ expenses   │
    └────────┘            └────────────┘
```

---

## Data Flow Diagram

### User Registration Flow
```
User Input
    │
    ▼
LoginFrame.registerUser()
    │
    ▼
UserManager.registerUser()
    │
    ▼
UserManager.saveUser()
    │
    ▼
DatabaseManager.prepareStatement()
    │
    ▼
MySQL: INSERT INTO users
    │
    ▼
✅ User saved in database
```

### Expense Management Flow
```
User adds Expense
    │
    ▼
MainApp.addExpense()
    │
    ▼
ExpenseManager.addExpense()
    │
    ▼
ExpenseManager.saveToDatabase()
    │
    ▼
DatabaseManager.prepareStatement()
    │
    ▼
MySQL: INSERT INTO expenses
    │
    ▼
✅ Expense saved in database
```

### Data Loading Flow
```
Application Start
    │
    ▼
App.main() calls DatabaseManager.initializeDatabase()
    │
    ├─► Create database (if not exists)
    ├─► Create users table (if not exists)
    └─► Create expenses table (if not exists)
    │
    ▼
UserManager loads all users from database
    │
    ▼
User logs in
    │
    ▼
MainApp initializes
    │
    ▼
ExpenseManager.setCurrentUser(userId)
    │
    ▼
Expenses loaded from database for current user
    │
    ▼
✅ Application ready
```

---

## Class Relationships

```
App
├─► DatabaseManager (static utility)
├─► UserManager
│   ├─► User (data model)
│   └─► DatabaseManager
│
└─► LoginFrame (Swing JFrame)
    ├─► UserManager
    └─► MainApp
        ├─► ExpenseManager
        ├─► User (current user)
        ├─► MainGUI components
        ├─► ChartPanel
        ├─► CalendarPopup
        └─► DatabaseManager (via ExpenseManager)
```

---

## Database Layer

```
Application Layer
        │
        ▼
   ExpenseManager  ◄────►  UserManager
        │                       │
        └───────────┬───────────┘
                    │
    ┌───────────────▼───────────────┐
    │   DatabaseManager             │
    │  (Connection & Query Handler) │
    └───────────────┬───────────────┘
                    │
    ┌───────────────▼───────────────┐
    │   DBConfig                    │
    │  (Configuration Constants)    │
    └───────────────┬───────────────┘
                    │
    ┌───────────────▼───────────────┐
    │   JDBC Driver                 │
    │  (mysql-connector-java)       │
    └───────────────┬───────────────┘
                    │
    ┌───────────────▼───────────────┐
    │   MySQL Server                │
    │  (localhost:3306)             │
    └───────────────┬───────────────┘
                    │
    ┌───────────────┴───────────────┐
    │                               │
    ▼                               ▼
 users table                   expenses table
```

---

## Request/Response Flow

### Adding an Expense

```
User clicks "Add Expense" button
    │
    ▼
MainApp.addButtonActionListener() triggers
    │
    ├─► Get expense details from form
    ├─► Create new Expense object
    └─► Call manager.addExpense(expense)
                    │
                    ▼
            ExpenseManager.addExpense()
                    │
                    ├─► Add to ArrayList (in-memory)
                    └─► Call saveToDatabase(expense)
                                    │
                                    ▼
                        ExpenseManager.saveToDatabase()
                                    │
                                    ├─► Get user ID
                                    ├─► Create SQL INSERT statement
                                    └─► Call DatabaseManager.prepareStatement()
                                                    │
                                                    ▼
                                        DatabaseManager.prepareStatement()
                                                    │
                                                    ├─► Get connection
                                                    ├─► Create PreparedStatement
                                                    └─► Set parameters (user_id, category, amount, date, note)
                                                                    │
                                                                    ▼
                                                        connection.executeUpdate()
                                                                    │
                                                                    ▼
                                                        MySQL: INSERT INTO expenses VALUES (...)
                                                                    │
                                                                    ▼
                                                        ✅ Row inserted
                                                                    │
                                                                    ▼
                                    Close PreparedStatement
                                                    │
                                                    ▼
                    Display success message
                                    │
                                    ▼
                    Refresh table display
                                    │
                                    ▼
                    ✅ Process complete
```

---

## Configuration & Initialization

```
Start Application
    │
    ▼
App.main()
    │
    ├─► System.out.println("Initializing database...")
    │
    ├─► DatabaseManager.initializeDatabase()
    │   │
    │   ├─► Connect to MySQL server (no database specified)
    │   ├─► Execute: CREATE DATABASE IF NOT EXISTS expense_tracker
    │   │
    │   ├─► Connect to expense_tracker database
    │   ├─► Execute: CREATE TABLE IF NOT EXISTS users (...)
    │   ├─► Execute: CREATE TABLE IF NOT EXISTS expenses (...)
    │   │
    │   └─► Close connection
    │
    ├─► Create UserManager instance
    │   │
    │   └─► UserManager.loadUsers()
    │       └─► Load all users from database
    │
    ├─► Create LoginFrame instance
    │   │
    │   └─► Display login/register UI
    │
    └─► setVisible(true)
                    │
                    ▼
        User interaction begins
```

---

## Error Handling Flow

```
Operation fails
    │
    ▼
Catch SQLException
    │
    ├─► Log error message
    ├─► Print stack trace
    └─► Display error to user (if UI)
                    │
                    ▼
        Application continues (or terminates)
```

---

## Multi-User Scenario

```
User 1 (john123)           User 2 (jane456)
       │                           │
       │                           │
       ├─────────┬─────────────────┤
       │         │                 │
       ▼         ▼                 ▼
   LoginFrame ──→ Database ←── LoginFrame
       │                           │
       ├─► Query: users            │
       │   WHERE user_id='john123' │
       │                           │
       └─────────┬─────────────────┤
               MySQL              │
                 │                │
       john123's data  jane456's data
                 │                │
       ┌─────────┴──────────┬─────┴──────────┐
       ▼                    ▼                ▼
   MainApp                MainApp         MainApp
   (john's)               (jane's)        (other user)
       │                    │
       ▼                    ▼
   ExpenseManager      ExpenseManager
   (john's expenses)   (jane's expenses)
       │                    │
       └────────┬───────────┘
               │
               ▼
          Database
       john's expenses ◄─► Separate rows
       jane's expenses ◄─► (isolated by user_id)
```

---

## State Management

```
Application States:

1. STARTUP
   ├─► Load database configuration
   ├─► Initialize database connection
   └─► Create tables (if needed)
        │
        ▼
2. LOGIN_SCREEN
   ├─► Display LoginFrame
   ├─► Waiting for user input
   ├─► Options: Login or Register
        │
        ▼
3. AUTHENTICATED
   ├─► Load current user's data
   ├─► Initialize ExpenseManager
   ├─► Display MainApp (GUI)
   ├─► Waiting for user actions
        │
        ▼
4. USER_INTERACTION
   ├─► Add/View/Delete Expenses
   ├─► View Charts & Analytics
   ├─► All changes saved to database
        │
        ▼
5. LOGOUT/EXIT
   ├─► Save pending changes
   ├─► Close database connection
   └─► Exit application
```

---

## Component Communication

```
┌─────────────────────────────────────────────┐
│            GUI COMPONENTS                   │
│  (LoginFrame, MainApp, ChartPanel, etc.)    │
└────────────────────┬────────────────────────┘
                     │
                     ▼
    ┌────────────────────────────────┐
    │     BUSINESS LOGIC             │
    │ (ExpenseManager, UserManager)  │
    └────────────────────┬───────────┘
                         │
                         ▼
        ┌────────────────────────────────┐
        │     DATA ACCESS LAYER          │
        │ (DatabaseManager, DBConfig)    │
        └────────────────────┬───────────┘
                             │
                             ▼
            ┌────────────────────────────────┐
            │     PERSISTENCE LAYER          │
            │  (MySQL Database with JDBC)    │
            └────────────────────────────────┘
```

---

## File Organization

```
expensetracker/
│
├─ src/
│  ├─ App.java                    Entry point
│  ├─ MainApp.java               Main UI
│  ├─ LoginFrame.java            Login/Register UI
│  ├─ ExpenseManager.java        Expense operations (DATABASE)
│  ├─ UserManager.java           User operations (DATABASE)
│  ├─ DatabaseManager.java       Connection manager (NEW)
│  ├─ DBConfig.java              Configuration (NEW)
│  ├─ Expense.java               Data model
│  ├─ User.java                  Data model
│  ├─ ChartPanel.java            Charts & graphs
│  └─ CalendarPopup.java         Calendar widget
│
├─ lib/
│  └─ mysql-connector-java-8.x.x.jar  (NEW - REQUIRED)
│
├─ bin/classes/                   Compiled .class files
│
├─ Documentation/
│  ├─ MYSQL_SETUP.md             Setup guide
│  ├─ MYSQL_QUICK_REFERENCE.md   API reference
│  ├─ README_MySQL.md            Project documentation
│  ├─ CONVERSION_SUMMARY.md      Conversion details
│  └─ ARCHITECTURE.md            This file
│
├─ Database/
│  └─ setup.sql                  SQL initialization script
│
└─ Legacy/ (no longer used)
   ├─ expenses.csv               Old file storage
   └─ data/users.txt             Old file storage
```

---

## Technology Stack

```
Frontend:
  • Java Swing (GUI)

Business Logic:
  • Pure Java

Database:
  • MySQL 5.7+
  • JDBC (Connection Bridge)

Build & Execution:
  • Java Compiler (javac)
  • JVM (Runtime)
```

---

**Last Updated: December 13, 2025**
