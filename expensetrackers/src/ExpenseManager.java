import java.sql.*;
import java.util.*;

public class ExpenseManager {
    private final ArrayList<Expense> expenses = new ArrayList<>();
    private String currentUserId;

    public ExpenseManager() {
    }

    public void setCurrentUser(String userId) {
        this.currentUserId = userId;
        loadFromDatabase();
    }

    public void addExpense(Expense e) {
        expenses.add(e);
        saveToDatabase(e);
    }

    public void removeExpense(int index) {
        if (index >= 0 && index < expenses.size()) {
            Expense expense = expenses.get(index);
            expenses.remove(index);
            deleteFromDatabase(expense);
        }
    }

    public List<Expense> getExpenses() {
        return Collections.unmodifiableList(expenses);
    }

    public double getTotal() {
        double sum = 0;
        for (Expense e : expenses) sum += e.getAmount();
        return sum;
    }

    /**
     * Save a single expense to database
     */
    private void saveToDatabase(Expense e) {
        if (currentUserId == null) {
            System.err.println("No user selected. Cannot save expense.");
            return;
        }

        String query = "INSERT INTO " + DBConfig.EXPENSES_TABLE + 
                      " (user_id, category, amount, date, note) VALUES (?, ?, ?, ?, ?)";

        try {
            PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            pstmt.setString(1, currentUserId);
            pstmt.setString(2, e.getCategory());
            pstmt.setDouble(3, e.getAmount());
            // Convert string date to SQL Date
            java.sql.Date sqlDate = java.sql.Date.valueOf(e.getDate());
            pstmt.setDate(4, sqlDate);
            pstmt.setString(5, e.getNote());
            int rows = pstmt.executeUpdate();
            pstmt.close();
            System.out.println("Expense saved to database! Rows affected: " + rows);
        } catch (SQLException ex) {
            System.err.println("Error saving expense to database: " + ex.getMessage());
            ex.printStackTrace();
        } catch (IllegalArgumentException ex) {
            System.err.println("Invalid date format: " + e.getDate() + " - " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Load all expenses for current user from database
     */
    public void loadFromDatabase() {
        if (currentUserId == null) {
            System.err.println("No user selected. Cannot load expenses.");
            return;
        }

        expenses.clear();
        String query = "SELECT category, amount, date, note FROM " + DBConfig.EXPENSES_TABLE + 
                      " WHERE user_id = ? ORDER BY date DESC";

        try {
            PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            pstmt.setString(1, currentUserId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String category = rs.getString("category");
                double amount = rs.getDouble("amount");
                String date = rs.getString("date");
                String note = rs.getString("note");
                expenses.add(new Expense(category, amount, date, note));
            }

            rs.close();
            pstmt.close();
            System.out.println("Expenses loaded from database! Total: " + expenses.size());
        } catch (SQLException ex) {
            System.err.println("Error loading expenses from database: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Delete an expense from database
     */
    private void deleteFromDatabase(Expense e) {
        if (currentUserId == null) {
            System.err.println("No user selected. Cannot delete expense.");
            return;
        }

        String query = "DELETE FROM " + DBConfig.EXPENSES_TABLE + 
                      " WHERE user_id = ? AND category = ? AND amount = ? AND date = ?";

        try {
            PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
            pstmt.setString(1, currentUserId);
            pstmt.setString(2, e.getCategory());
            pstmt.setDouble(3, e.getAmount());
            java.sql.Date sqlDate = java.sql.Date.valueOf(e.getDate());
            pstmt.setDate(4, sqlDate);
            pstmt.executeUpdate();
            pstmt.close();
            System.out.println("Expense deleted from database!");
        } catch (SQLException ex) {
            System.err.println("Error deleting expense from database: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Update an expense in database
     */
    public void updateExpense(int index, Expense updatedExpense) {
        if (index >= 0 && index < expenses.size()) {
            Expense oldExpense = expenses.get(index);
            expenses.set(index, updatedExpense);
            
            String query = "UPDATE " + DBConfig.EXPENSES_TABLE + 
                          " SET category = ?, amount = ?, date = ?, note = ? " +
                          " WHERE user_id = ? AND category = ? AND amount = ? AND date = ?";
            
            try {
                PreparedStatement pstmt = DatabaseManager.prepareStatement(query);
                pstmt.setString(1, updatedExpense.getCategory());
                pstmt.setDouble(2, updatedExpense.getAmount());
                java.sql.Date newSqlDate = java.sql.Date.valueOf(updatedExpense.getDate());
                pstmt.setDate(3, newSqlDate);
                pstmt.setString(4, updatedExpense.getNote());
                pstmt.setString(5, currentUserId);
                pstmt.setString(6, oldExpense.getCategory());
                pstmt.setDouble(7, oldExpense.getAmount());
                java.sql.Date oldSqlDate = java.sql.Date.valueOf(oldExpense.getDate());
                pstmt.setDate(8, oldSqlDate);
                pstmt.executeUpdate();
                pstmt.close();
                System.out.println("Expense updated in database!");
            } catch (SQLException ex) {
                System.err.println("Error updating expense in database: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    // Keep old file methods for backward compatibility (optional)
    public void saveToFile() {
        System.out.println("File save disabled. Using database instead.");
    }

    public void loadFromFile() {
        System.out.println("File load disabled. Using database instead.");
    }
}
