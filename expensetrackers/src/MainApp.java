import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;

public class MainApp {

    private ExpenseManager manager = new ExpenseManager();
    private UserManager userManager;
    private User currentUser;
    private DefaultTableModel tableModel;
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
    private ChartPanel chartPanel;
    private JTable table;
    private JLabel earningValueLabel;
    private JLabel expenditureValueLabel;
    private JLabel savingValueLabel;
    private JFrame frame;

    // Modern color palette
    private static final Color PRIMARY = new Color(79, 70, 229);      // Indigo
    private static final Color PRIMARY_DARK = new Color(67, 56, 202);
    private static final Color SUCCESS = new Color(16, 185, 129);     // Emerald
    private static final Color DANGER = new Color(239, 68, 68);       // Red
    private static final Color WARNING = new Color(245, 158, 11);     // Amber
    private static final Color BG_MAIN = new Color(249, 250, 251);    // Gray-50
    private static final Color BG_CARD = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);  // Gray-900
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128); // Gray-500
    private static final Color BORDER = new Color(229, 231, 235);     // Gray-200

    public MainApp(UserManager userManager) {
        this.userManager = userManager;
        this.currentUser = userManager.getCurrentUser();

        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); }
        catch (Exception ignore) {}

        manager.setCurrentUser(currentUser.getUserId());

        frame = new JFrame("Expense Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 900);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG_MAIN);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG_MAIN);

        // Header (stays fixed at top)
        JPanel header = createHeader();
        mainPanel.add(header, BorderLayout.NORTH);

        // Content area - will be scrollable
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_MAIN);
        content.setBorder(new EmptyBorder(20, 25, 25, 25));

        // Summary cards
        JPanel summaryPanel = createSummaryPanel();
        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        content.add(summaryPanel);
        content.add(Box.createVerticalStrut(20));

        // Main content split
        JPanel centerContent = new JPanel(new BorderLayout(20, 0));
        centerContent.setBackground(BG_MAIN);
        centerContent.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Left side: Input + Table
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(BG_MAIN);
        leftPanel.setPreferredSize(new Dimension(750, 600));

        JPanel inputPanel = createInputPanel();
        inputPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        
        JPanel tablePanel = createTablePanel();
        tablePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tablePanel.setPreferredSize(new Dimension(750, 350));

        leftPanel.add(inputPanel);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(tablePanel);

        // Right side: Chart
        chartPanel = new ChartPanel(manager);
        JPanel chartWrapper = createCardWrapper(chartPanel, "Analytics");

        centerContent.add(leftPanel, BorderLayout.CENTER);
        centerContent.add(chartWrapper, BorderLayout.EAST);

        content.add(centerContent);

        // Wrap content in a scroll pane for whole page scrolling
        JScrollPane mainScrollPane = new JScrollPane(content);
        mainScrollPane.setBorder(null);
        mainScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.getViewport().setBackground(BG_MAIN);

        mainPanel.add(mainScrollPane, BorderLayout.CENTER);

        frame.setContentPane(mainPanel);
        refreshTable();
        frame.setVisible(true);
    }


    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setPreferredSize(new Dimension(0, 70));
        header.setBorder(new EmptyBorder(0, 25, 0, 25));

        // Left: Logo and title
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        leftHeader.setOpaque(false);

        JLabel icon = new JLabel("\uD83D\uDCB0");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel title = new JLabel("Expense Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        leftHeader.add(icon);
        leftHeader.add(title);

        // Right: User info and logout
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        rightHeader.setOpaque(false);

        JLabel userLabel = new JLabel("Welcome, " + currentUser.getName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(new Color(255, 255, 255, 200));

        JButton logoutBtn = createModernButton("Logout", new Color(255, 255, 255, 30), Color.WHITE);
        logoutBtn.setPreferredSize(new Dimension(90, 35));
        logoutBtn.addActionListener(e -> {
            frame.dispose();
            new LoginFrame(new UserManager(), um -> new MainApp(um));
        });

        rightHeader.add(userLabel);
        rightHeader.add(logoutBtn);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        return header;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setBackground(BG_MAIN);
        panel.setPreferredSize(new Dimension(0, 120));

        // Earning Card
        JPanel earningCard = createSummaryCard("Total Earning", "Rs 0.00", SUCCESS, "\uD83D\uDCB5");
        earningValueLabel = (JLabel) ((JPanel) earningCard.getComponent(1)).getComponent(0);

        // Expenditure Card
        JPanel expenditureCard = createSummaryCard("Total Expenditure", "Rs 0.00", DANGER, "\uD83D\uDED2");
        expenditureValueLabel = (JLabel) ((JPanel) expenditureCard.getComponent(1)).getComponent(0);

        // Saving Card
        JPanel savingCard = createSummaryCard("Total Savings", "Rs 0.00", PRIMARY, "\uD83C\uDFE6");
        savingValueLabel = (JLabel) ((JPanel) savingCard.getComponent(1)).getComponent(0);

        panel.add(earningCard);
        panel.add(expenditureCard);
        panel.add(savingCard);

        return panel;
    }

    private JPanel createSummaryCard(String title, String value, Color accentColor, String emoji) {
        JPanel card = new RoundedPanel(16, BG_CARD);
        card.setLayout(new BorderLayout(15, 5));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Left: Icon
        JLabel iconLabel = new JLabel(emoji);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setPreferredSize(new Dimension(50, 50));

        // Right: Title and Value
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accentColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(TEXT_SECONDARY);

        textPanel.add(valueLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(titleLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        // Accent bar at top
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(0, 4));
        card.add(accentBar, BorderLayout.NORTH);

        return card;
    }


    private JPanel createInputPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_CARD);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(20, 25, 20, 25)
        ));

        // Title
        JLabel titleLabel = new JLabel("Add New Expense");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Category
        String[] categories = {"Electronics", "Tax", "Food", "Clothes", "Transport", "Entertainment", "Others"};
        JComboBox<String> categoryBox = createModernComboBox(categories);
        JTextField otherCatField = createModernTextField("Custom category...");
        otherCatField.setVisible(false);
        categoryBox.addActionListener(e -> otherCatField.setVisible("Others".equals(categoryBox.getSelectedItem())));

        // Amount
        JTextField amtField = createModernTextField("0.00");

        // Date
        JTextField dateField = createModernTextField("Select date");
        dateField.setEditable(false);
        JButton datePickBtn = createModernButton("📅 Pick", PRIMARY, Color.WHITE);
        datePickBtn.setPreferredSize(new Dimension(100, 38));
        datePickBtn.addActionListener(e -> {
            CalendarPopup cal = new CalendarPopup(null);
            String d = cal.pickDate();
            if (d != null) dateField.setText(d);
        });

        // Note
        JTextField noteField = createModernTextField("Add a note...");

        // Layout
        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        formPanel.add(createFieldLabel("Category"), c);
        c.gridx = 1; c.weightx = 1;
        formPanel.add(categoryBox, c);
        c.gridx = 2; c.weightx = 0.5;
        formPanel.add(otherCatField, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        formPanel.add(createFieldLabel("Amount (Rs)"), c);
        c.gridx = 1; c.weightx = 1; c.gridwidth = 2;
        formPanel.add(amtField, c);

        c.gridx = 0; c.gridy = 2; c.weightx = 0; c.gridwidth = 1;
        formPanel.add(createFieldLabel("Date"), c);
        c.gridx = 1; c.weightx = 1;
        formPanel.add(dateField, c);
        c.gridx = 2; c.weightx = 0;
        formPanel.add(datePickBtn, c);

        c.gridx = 0; c.gridy = 3; c.weightx = 0;
        formPanel.add(createFieldLabel("Note"), c);
        c.gridx = 1; c.weightx = 1; c.gridwidth = 2;
        formPanel.add(noteField, c);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        btnPanel.setOpaque(false);

        JButton addBtn = createModernButton("+ Add Expense", SUCCESS, Color.WHITE);
        JButton editBtn = createModernButton("✏ Edit", WARNING, Color.WHITE);
        JButton delBtn = createModernButton("🗑 Delete", DANGER, Color.WHITE);
        JButton saveBtn = createModernButton("💾 Save All", PRIMARY, Color.WHITE);

        addBtn.setPreferredSize(new Dimension(130, 40));
        editBtn.setPreferredSize(new Dimension(90, 40));
        delBtn.setPreferredSize(new Dimension(100, 40));
        saveBtn.setPreferredSize(new Dimension(110, 40));

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);
        btnPanel.add(saveBtn);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 3;
        formPanel.add(btnPanel, c);

        // Actions
        addBtn.addActionListener(e -> addExpense(categoryBox, otherCatField, amtField, dateField, noteField));
        delBtn.addActionListener(e -> deleteExpense());
        editBtn.addActionListener(e -> editExpense(categoryBox, otherCatField, amtField, dateField, noteField));
        saveBtn.addActionListener(e -> {
            manager.saveToFile();
            showToast("Saved successfully!", SUCCESS);
        });

        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(formPanel, BorderLayout.CENTER);

        return wrapper;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_SECONDARY);
        label.setPreferredSize(new Dimension(90, 30));
        return label;
    }


    private JPanel createTablePanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_CARD);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel titleLabel = new JLabel("Recent Transactions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        String[] columns = {"Category", "Amount", "Date", "Note"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(45);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(79, 70, 229, 30));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        // Custom cell renderer
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(10, 15, 10, 15));
                if (column == 1) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setForeground(DANGER);
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setForeground(TEXT_PRIMARY);
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? BG_CARD : new Color(249, 250, 251));
                }
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(BG_MAIN);
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(0, 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel createCardWrapper(JPanel content, String title) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_CARD);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(20, 25, 20, 25)
        ));
        wrapper.setPreferredSize(new Dimension(420, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        content.setBackground(BG_CARD);

        // Wrap chart in scroll pane
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(BG_CARD);

        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(scrollPane, BorderLayout.CENTER);

        return wrapper;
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
                    g2.drawString(placeholder, getInsets().left + 5, g.getFontMetrics().getMaxAscent() + getInsets().top + 5);
                    g2.dispose();
                }
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(200, 38));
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
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });

        return field;
    }

    private JComboBox<String> createModernComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setPreferredSize(new Dimension(200, 38));
        box.setBackground(BG_CARD);
        box.setBorder(new LineBorder(BORDER, 1, true));
        return box;
    }


    private JButton createModernButton(String text, Color bgColor, Color fgColor) {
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
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fgColor);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 38));
        return btn;
    }

    private void showToast(String message, Color color) {
        JDialog toast = new JDialog(frame);
        toast.setUndecorated(true);
        toast.setLayout(new BorderLayout());

        JPanel panel = new RoundedPanel(10, color);
        panel.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(Color.WHITE);
        panel.add(label);

        toast.add(panel);
        toast.pack();
        toast.setLocationRelativeTo(frame);

        Timer timer = new Timer(2000, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();

        toast.setVisible(true);
    }

    private void addExpense(JComboBox<String> categoryBox, JTextField otherCatField,
                           JTextField amtField, JTextField dateField, JTextField noteField) {
        try {
            String category = (String) categoryBox.getSelectedItem();
            if ("Others".equals(category)) {
                category = otherCatField.getText().trim();
                if (category.isEmpty()) {
                    showToast("Please enter a custom category", DANGER);
                    return;
                }
            }

            String amtText = amtField.getText().trim();
            String date = dateField.getText().trim();

            if (amtText.isEmpty() || date.isEmpty() || date.equals("Select date")) {
                showToast("Please enter amount and date", DANGER);
                return;
            }

            double amount = Double.parseDouble(amtText);
            String note = noteField.getText().trim();

            Expense expense = new Expense(category, amount, date, note);
            manager.addExpense(expense);
            refreshTable();

            amtField.setText("");
            dateField.setText("");
            noteField.setText("");
            otherCatField.setText("");

            showToast("Expense added successfully!", SUCCESS);
        } catch (NumberFormatException ex) {
            showToast("Invalid amount entered", DANGER);
        }
    }

    private void deleteExpense() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to delete this expense?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.removeExpense(row);
                refreshTable();
                showToast("Expense deleted", WARNING);
            }
        } else {
            showToast("Please select a row to delete", WARNING);
        }
    }

    private void editExpense(JComboBox<String> categoryBox, JTextField otherCatField,
                            JTextField amtField, JTextField dateField, JTextField noteField) {
        int row = table.getSelectedRow();
        if (row >= 0) {
            Expense exp = manager.getExpenses().get(row);
            categoryBox.setSelectedItem(exp.getCategory());
            amtField.setText(String.valueOf(exp.getAmount()));
            dateField.setText(exp.getDate());
            noteField.setText(exp.getNote());
            manager.removeExpense(row);
            refreshTable();
            showToast("Edit the details and click Add", PRIMARY);
        } else {
            showToast("Please select a row to edit", WARNING);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Expense ex : manager.getExpenses()) {
            tableModel.addRow(new Object[]{
                    ex.getCategory(),
                    "Rs " + moneyFormat.format(ex.getAmount()),
                    ex.getDate(),
                    ex.getNote()
            });
        }

        double totalExpenditure = manager.getTotal();
        double totalEarning = currentUser.getMonthlyIncome();
        double totalSaving = totalEarning - totalExpenditure;

        earningValueLabel.setText("Rs " + moneyFormat.format(Math.max(0, totalEarning)));
        expenditureValueLabel.setText("Rs " + moneyFormat.format(totalExpenditure));

        if (totalSaving >= 0) {
            savingValueLabel.setText("Rs " + moneyFormat.format(totalSaving));
            savingValueLabel.setForeground(PRIMARY);
        } else {
            savingValueLabel.setText("-Rs " + moneyFormat.format(Math.abs(totalSaving)));
            savingValueLabel.setForeground(DANGER);
        }

        if (chartPanel != null) {
            chartPanel.repaint();
        }
    }

    // Custom rounded panel
    static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Shadow
            g2.setColor(new Color(0, 0, 0, 15));
            g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, radius, radius));

            // Background
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 2, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserManager userManager = new UserManager();
            new LoginFrame(userManager, um -> new MainApp(um));
        });
    }
}
