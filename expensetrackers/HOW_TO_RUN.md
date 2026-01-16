# 🚀 How to Run Expense Tracker

## ⚡ Quick Start (Easiest Way)

### Option 1: Using PowerShell Scripts (Recommended)

1. **Open PowerShell in project directory**
2. **Compile:**
   ```powershell
   .\compile.ps1
   ```
3. **Run:**
   ```powershell
   .\run.ps1
   ```

### Option 2: Using Batch Files

1. **Double-click `compile.bat`** to compile
2. **Double-click `run.bat`** to run

---

## 📝 Manual Commands

### From PowerShell or Command Prompt:

**Navigate to project root:**

```powershell
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
```

**Compile:**

```powershell
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java
```

**Run:**

```powershell
java -cp "lib/mysql-connector-j-8.0.33.jar;bin" App
```

---

## ⚠️ Important: Always Include the JDBC Driver!

### ❌ WRONG (This causes the error you saw):

```powershell
cd src
javac MainApp.java
java MainApp
```

### ✅ CORRECT:

```powershell
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java
java -cp "lib/mysql-connector-j-8.0.33.jar;bin" App
```

---

## 🔧 What Fixed Your Error

**Your Error:**

```
MySQL JDBC Driver not found!
Make sure mysql-connector-java-8.x.x.jar is in lib/ folder
```

**The Problem:**
You were running from the `src` directory without including the MySQL JDBC driver in the classpath.

**The Solution:**
Always include `-cp "lib/mysql-connector-j-8.0.33.jar"` when compiling and running.

---

## 📂 File Structure

```
expensetracker/
├── lib/
│   └── mysql-connector-j-8.0.33.jar  ✅ MySQL driver (already there)
├── src/
│   ├── App.java                       ✅ Main entry point
│   ├── DBConfig.java                  ✅ Database config (password set)
│   ├── DatabaseManager.java           ✅ Database manager
│   └── ... (other Java files)
├── bin/
│   └── ... (compiled .class files)
├── compile.bat                        ✅ Windows batch script
├── run.bat                            ✅ Windows batch script
├── compile.ps1                        ✅ PowerShell script
└── run.ps1                            ✅ PowerShell script
```

---

## ✅ Pre-flight Checklist

Before running, make sure:

- [x] MySQL Server is installed and running
- [x] `mysql-connector-j-8.0.33.jar` is in `lib/` folder ✅
- [x] `DB_PASSWORD` in `src/DBConfig.java` is correct ✅ (set to: anwesha@Mysql1)
- [x] You're in the project root directory (not in `src/`)

---

## 🎯 Step-by-Step First Run

1. **Start MySQL Server** (if not already running)

   - Windows: Services → MySQL80 → Start
   - Or use MySQL Workbench

2. **Open PowerShell**

   ```powershell
   cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
   ```

3. **Compile the project**
   ```powershell
   .\compile.ps1
   ```
4. **Run the application**

   ```powershell
   .\run.ps1
   ```

5. **First run will:**

   - Create `expense_tracker` database
   - Create `users` table
   - Create `expenses` table
   - Show login screen

6. **Test login with:**
   - User ID: `testuser`
   - Email: `test@example.com`

---

## 🐛 Troubleshooting

### Error: "JDBC Driver not found"

**Solution:** Make sure you include the `-cp` flag with the JAR file path

### Error: "Could not find or load main class App"

**Solution:** Make sure you're running from project root, not from `src/`

### Error: "Access denied for user 'root'"

**Solution:** Check that MySQL password in `DBConfig.java` matches your actual MySQL password

### Error: "Can't connect to MySQL server"

**Solution:** Start MySQL server from Services or MySQL Workbench

---

## 💡 Pro Tips

1. **Use the scripts!** They handle all the classpath stuff for you
2. **Always run from project root** (where compile.bat and run.bat are)
3. **Check MySQL is running** before starting the app
4. **First run takes longer** because it creates the database

---

## 🎉 You're All Set!

Your configuration is correct:

- ✅ DBConfig.java has password set
- ✅ MySQL JDBC driver is in lib/
- ✅ Scripts are ready to use

**Just run: `.\run.ps1` or double-click `run.bat`** 🚀

---

## 📞 Quick Reference

| Task             | Command                                                          |
| ---------------- | ---------------------------------------------------------------- |
| Compile          | `.\compile.ps1` or `compile.bat`                                 |
| Run              | `.\run.ps1` or `run.bat`                                         |
| Compile (manual) | `javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java` |
| Run (manual)     | `java -cp "lib/mysql-connector-j-8.0.33.jar;bin" App`            |
