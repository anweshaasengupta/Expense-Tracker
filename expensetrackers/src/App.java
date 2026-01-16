public class App {
    public static void main(String[] args) throws Exception {
        // Initialize MySQL database and create tables
        System.out.println("Initializing database...");
        DatabaseManager.initializeDatabase();
        
        // Create UserManager and start Login Frame
        UserManager userManager = new UserManager();
        new LoginFrame(userManager, um -> {
            new MainApp(um);
        }).setVisible(true);
    }
}
