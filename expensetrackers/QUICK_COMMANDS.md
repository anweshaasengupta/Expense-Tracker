# 🚀 Quick Commands Reference

## ✅ Easy Way (Recommended)

### Compile:

```batch
compile.bat
```

### Run:

```batch
run.bat
```

---

## 📝 Manual Commands

### From Project Root Directory:

**Compile:**

```batch
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java
```

**Run:**

```batch
java -cp "lib/mysql-connector-j-8.0.33.jar;bin" App
```

---

## ⚠️ Common Mistakes to Avoid

### ❌ DON'T compile from src directory:

```batch
cd src
javac MainApp.java    # This won't include the JDBC driver!
```

### ✅ DO compile from project root:

```batch
cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java
```

---

## 🔧 What the Commands Do

### Compile Command Breakdown:

```batch
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java
```

- `-cp "lib/mysql-connector-j-8.0.33.jar"` → Include MySQL driver in classpath
- `-d bin` → Put compiled .class files in bin directory
- `src/*.java` → Compile all Java files in src directory

### Run Command Breakdown:

```batch
java -cp "lib/mysql-connector-j-8.0.33.jar;bin" App
```

- `-cp "lib/mysql-connector-j-8.0.33.jar;bin"` → Include both MySQL driver AND compiled classes
- `App` → Run the App class (main entry point)

---

## 📂 Directory Structure

```
expensetracker/
├── lib/
│   └── mysql-connector-j-8.0.33.jar  ← JDBC driver
├── src/
│   ├── App.java                       ← Main entry point
│   ├── DBConfig.java                  ← Database config
│   ├── DatabaseManager.java           ← Database manager
│   └── ... (other .java files)
├── bin/
│   └── ... (compiled .class files)
├── compile.bat                        ← Easy compile script
└── run.bat                            ← Easy run script
```

---

## 🎯 Step-by-Step Usage

1. **Open Command Prompt**
2. **Navigate to project root:**
   ```batch
   cd c:\Users\ANWESHA\Desktop\java\ExpenseTracker\expensetracker
   ```
3. **Compile:**
   ```batch
   compile.bat
   ```
4. **Run:**
   ```batch
   run.bat
   ```

---

## 🐛 Troubleshooting

### Error: "JDBC Driver not found"

**Cause:** MySQL driver not in classpath
**Solution:** Use the commands above with `-cp` flag

### Error: "Could not find or load main class App"

**Cause:** Running from wrong directory or bin folder missing
**Solution:** Run from project root, ensure bin directory exists

### Error: "Access denied for user 'root'"

**Cause:** Wrong MySQL password in DBConfig.java
**Solution:** Update `DB_PASSWORD` in `src/DBConfig.java`

---

## ✨ Pro Tips

1. Always compile from project root directory
2. Use the batch scripts for convenience
3. Make sure MySQL server is running before starting the app
4. Check that `DB_PASSWORD` in `DBConfig.java` matches your MySQL password

---

**Ready to go! Just run `compile.bat` then `run.bat`** 🚀
