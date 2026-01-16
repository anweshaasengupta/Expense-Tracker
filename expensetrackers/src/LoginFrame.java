import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

public class LoginFrame extends JFrame {
    private UserManager userManager;
    private Consumer<UserManager> onLoginSuccess;

    // Modern color palette
    private static final Color PRIMARY = new Color(79, 70, 229);
    private static final Color PRIMARY_LIGHT = new Color(99, 102, 241);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color BG_MAIN = new Color(249, 250, 251);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);

    public LoginFrame(UserManager userManager, Consumer<UserManager> onLoginSuccess) {
        this.userManager = userManager;
        this.onLoginSuccess = onLoginSuccess;

        setTitle("Expense Tracker");
        setSize(480, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new CardLayout());
        mainPanel.setBackground(BG_MAIN);

        JPanel loginPanel = createLoginPanel();
        JPanel registerPanel = createRegisterPanel();

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(registerPanel, "Register");

        CardLayout cardLayout = (CardLayout) mainPanel.getLayout();

        // Bottom toggle panel
        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 20));
        togglePanel.setBackground(BG_MAIN);

        JLabel toggleLabel = new JLabel("Don't have an account?");
        toggleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        toggleLabel.setForeground(TEXT_SECONDARY);

        JButton toggleBtn = new JButton("Create Account");
        toggleBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        toggleBtn.setForeground(PRIMARY);
        toggleBtn.setContentAreaFilled(false);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        toggleBtn.addActionListener(e -> {
            if (toggleBtn.getText().equals("Create Account")) {
                cardLayout.show(mainPanel, "Register");
                toggleBtn.setText("Back to Login");
                toggleLabel.setText("Already have an account?");
            } else {
                cardLayout.show(mainPanel, "Login");
                toggleBtn.setText("Create Account");
                toggleLabel.setText("Don't have an account?");
            }
        });

        togglePanel.add(toggleLabel);
        togglePanel.add(toggleBtn);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(BG_MAIN);
        container.add(mainPanel, BorderLayout.CENTER);
        container.add(togglePanel, BorderLayout.SOUTH);

        setContentPane(container);
        setVisible(true);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(50, 50, 30, 50));

        // Logo/Icon
        JLabel iconLabel = new JLabel("\uD83D\uDCB0");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Title
        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Sign in to continue tracking expenses");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(iconLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(40));

        // Form card
        JPanel formCard = createRoundedCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(30, 30, 30, 30));
        formCard.setMaximumSize(new Dimension(380, 280));

        JTextField userIdField = createModernTextField("Enter your User ID");
        JTextField emailField = createModernTextField("Enter your Email");

        formCard.add(createFieldLabel("User ID"));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(userIdField);
        formCard.add(Box.createVerticalStrut(20));
        formCard.add(createFieldLabel("Email"));
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(emailField);
        formCard.add(Box.createVerticalStrut(30));

        JButton loginBtn = createModernButton("Sign In", PRIMARY);
        loginBtn.setMaximumSize(new Dimension(320, 45));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginBtn.addActionListener(e -> {
            String userId = userIdField.getText().trim();
            String email = emailField.getText().trim();

            if (userId.isEmpty() || email.isEmpty()) {
                showError("Please fill in all fields");
                return;
            }

            if (userManager.loginUser(userId, email)) {
                dispose();
                onLoginSuccess.accept(userManager);
            } else {
                showError("Invalid User ID or Email");
            }
        });

        formCard.add(loginBtn);

        panel.add(formCard);

        return panel;
    }


    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(30, 50, 20, 50));

        // Title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Start tracking your expenses today");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(25));

        // Form card
        JPanel formCard = createRoundedCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(25, 25, 25, 25));
        formCard.setMaximumSize(new Dimension(380, 450));

        JTextField nameField = createModernTextField("Full Name");
        JTextField userIdField = createModernTextField("Choose a User ID");
        JTextField emailField = createModernTextField("Email Address");
        JTextField phoneField = createModernTextField("Phone Number");
        JTextField jobField = createModernTextField("Job Title");
        JTextField incomeField = createModernTextField("Monthly Income (Rs)");

        // Two column layout for some fields
        JPanel row1 = createFieldRow("Full Name", nameField);
        JPanel row2 = createFieldRow("User ID", userIdField);
        JPanel row3 = createFieldRow("Email", emailField);
        JPanel row4 = createFieldRow("Phone", phoneField);
        JPanel row5 = createFieldRow("Job Title", jobField);
        JPanel row6 = createFieldRow("Monthly Income", incomeField);

        formCard.add(row1);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(row2);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(row3);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(row4);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(row5);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(row6);
        formCard.add(Box.createVerticalStrut(25));

        JButton registerBtn = createModernButton("Create Account", SUCCESS);
        registerBtn.setMaximumSize(new Dimension(330, 45));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String userId = userIdField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String job = jobField.getText().trim();
            String incomeStr = incomeField.getText().trim();

            if (name.isEmpty() || userId.isEmpty() || email.isEmpty() ||
                phone.isEmpty() || job.isEmpty() || incomeStr.isEmpty()) {
                showError("Please fill in all fields");
                return;
            }

            if (userManager.userExists(userId)) {
                showError("User ID already exists");
                return;
            }

            if (userManager.emailExists(email)) {
                showError("Email already registered");
                return;
            }

            try {
                double income = Double.parseDouble(incomeStr);
                if (userManager.registerUser(name, userId, email, phone, job, income)) {
                    showSuccess("Account created! You are now logged in.");
                    dispose();
                    onLoginSuccess.accept(userManager);
                } else {
                    showError("Registration failed. Please try again.");
                }
            } catch (NumberFormatException ex) {
                showError("Please enter a valid income amount");
            }
        });

        formCard.add(registerBtn);

        panel.add(formCard);

        return panel;
    }

    private JPanel createFieldRow(String labelText, JTextField field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(330, 60));

        JLabel label = createFieldLabel(labelText);
        row.add(label);
        row.add(Box.createVerticalStrut(5));
        row.add(field);

        return row;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createModernTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(156, 163, 175));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, getInsets().left + 5, g.getFontMetrics().getMaxAscent() + getInsets().top + 3);
                    g2.dispose();
                }
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(330, 40));
        field.setPreferredSize(new Dimension(330, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(BG_CARD);

        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(PRIMARY, 2, true),
                    new EmptyBorder(7, 11, 7, 11)
                ));
                field.repaint();
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(8, 12, 8, 12)
                ));
                field.repaint();
            }
        });

        return field;
    }


    private JButton createModernButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private JPanel createRoundedCard() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 3, getHeight() - 3, 16, 16));

                // Card background
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 3, 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            public boolean isOpaque() {
                return false;
            }
        };
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
