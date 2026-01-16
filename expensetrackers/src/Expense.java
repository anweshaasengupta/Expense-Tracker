public class Expense {
    private String category;
    private String date;      // keep as string "YYYY-MM-DD"
    private String note;
    private double amount;

    public Expense(String category, double amount, String date, String note) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.note = note;
    }

    public String getCategory() { return category; }
    public double getAmount()     { return amount; }
    public String getDate()      { return date; }
    public String getNote()      { return note; }

    @Override
    public String toString() {
        return category + "," + amount + "," + date + "," + note;
    }
}
