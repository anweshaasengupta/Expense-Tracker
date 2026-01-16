import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class User {
    private String name;
    private String userId;
    private String email;
    private String phoneNumber;
    private String jobName;
    private double monthlyIncome;

    public User(String name, String userId, String email, String phoneNumber, String jobName, double monthlyIncome) {
        this.name = name;
        this.userId = userId;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.jobName = jobName;
        this.monthlyIncome = monthlyIncome;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public double getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(double monthlyIncome) { this.monthlyIncome = monthlyIncome; }

    @Override
    public String toString() {
        return name + "|" + userId + "|" + email + "|" + phoneNumber + "|" + jobName + "|" + monthlyIncome;
    }

    public static User fromString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 6) {
            return new User(parts[0], parts[1], parts[2], parts[3], parts[4], Double.parseDouble(parts[5]));
        }
        return null;
    }
}
