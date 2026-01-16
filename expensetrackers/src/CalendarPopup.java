import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CalendarPopup extends JDialog {

    private LocalDate currentDate;
    private final JButton[][] buttons = new JButton[6][7];
    private String selectedDate = null;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Modern colors
    private static final Color PRIMARY = new Color(79, 70, 229);
    private static final Color PRIMARY_LIGHT = new Color(99, 102, 241, 30);
    private static final Color BG_MAIN = new Color(249, 250, 251);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color TODAY_BG = new Color(79, 70, 229, 20);

    public CalendarPopup(JFrame parent) {
        super(parent, "Select Date", true);

        currentDate = LocalDate.now().withDayOfMonth(1);

        setSize(400, 420);
        setLocationRelativeTo(parent);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 20));
                g2.fill(new RoundRectangle2D.Float(5, 5, getWidth() - 5, getHeight() - 5, 20, 20));
                // Background
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 5, getHeight() - 5, 20, 20));
                g2.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 25));

        // Header with month navigation
        JPanel header = createHeader();
        mainPanel.add(header, BorderLayout.NORTH);

        // Calendar grid
        JPanel calendarPanel = createCalendarGrid();
        mainPanel.add(calendarPanel, BorderLayout.CENTER);

        // Footer with buttons
        JPanel footer = createFooter();
        mainPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        updateCalendar();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel monthLabel = new JLabel();
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        monthLabel.setForeground(TEXT_PRIMARY);
        monthLabel.setName("monthLabel");

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        navPanel.setOpaque(false);

        JButton prevBtn = createNavButton("<");
        JButton nextBtn = createNavButton(">");

        prevBtn.addActionListener(e -> {
            currentDate = currentDate.minusMonths(1);
            updateCalendar();
        });

        nextBtn.addActionListener(e -> {
            currentDate = currentDate.plusMonths(1);
            updateCalendar();
        });

        navPanel.add(prevBtn);
        navPanel.add(nextBtn);

        header.add(monthLabel, BorderLayout.WEST);
        header.add(navPanel, BorderLayout.EAST);

        return header;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(BG_MAIN);
                } else {
                    g2.setColor(BG_CARD);
                }
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(TEXT_PRIMARY);
        btn.setPreferredSize(new Dimension(36, 36));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createCalendarGrid() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        // Weekday headers
        JPanel weekdayPanel = new JPanel(new GridLayout(1, 7, 5, 0));
        weekdayPanel.setOpaque(false);
        String[] days = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        for (String d : days) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(TEXT_SECONDARY);
            weekdayPanel.add(lbl);
        }

        // Day buttons grid
        JPanel grid = new JPanel(new GridLayout(6, 7, 5, 5));
        grid.setOpaque(false);

        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 7; c++) {
                JButton btn = createDayButton();
                buttons[r][c] = btn;
                grid.add(btn);
            }
        }

        panel.add(weekdayPanel, BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);

        return panel;
    }

    private JButton createDayButton() {
        JButton btn = new JButton() {
            private boolean isToday = false;
            private boolean isSelected = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (!getText().isEmpty()) {
                    if (getModel().isRollover() || isSelected) {
                        g2.setColor(PRIMARY);
                        g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                        setForeground(Color.WHITE);
                    } else if (isToday) {
                        g2.setColor(TODAY_BG);
                        g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                        setForeground(PRIMARY);
                    } else {
                        setForeground(TEXT_PRIMARY);
                    }
                }
                g2.dispose();
                super.paintComponent(g);
            }

            public void setToday(boolean today) {
                this.isToday = today;
            }
        };

        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(TEXT_PRIMARY);
        btn.setPreferredSize(new Dimension(40, 40));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            if (!btn.getText().isEmpty()) {
                int day = Integer.parseInt(btn.getText());
                LocalDate picked = currentDate.withDayOfMonth(day);
                selectedDate = picked.format(formatter);
                dispose();
            }
        });

        return btn;
    }


    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        footer.setOpaque(false);

        JButton todayBtn = createFooterButton("Today", BG_MAIN, TEXT_PRIMARY);
        JButton cancelBtn = createFooterButton("Cancel", BG_MAIN, TEXT_SECONDARY);

        todayBtn.addActionListener(e -> {
            selectedDate = LocalDate.now().format(formatter);
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());

        footer.add(todayBtn);
        footer.add(cancelBtn);

        return footer;
    }

    private JButton createFooterButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(BORDER);
                } else {
                    g2.setColor(bgColor);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fgColor);
        btn.setPreferredSize(new Dimension(80, 32));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void updateCalendar() {
        // Update month label
        for (Component c : ((JPanel) getContentPane().getComponent(0)).getComponents()) {
            if (c instanceof JLabel && "monthLabel".equals(c.getName())) {
                ((JLabel) c).setText(currentDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
                break;
            }
        }

        // Find month label in header
        JPanel header = (JPanel) ((JPanel) getContentPane()).getComponent(0);
        for (Component c : header.getComponents()) {
            if (c instanceof JLabel) {
                ((JLabel) c).setText(currentDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
                break;
            }
        }

        // Clear all buttons
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 7; c++) {
                buttons[r][c].setText("");
                buttons[r][c].setEnabled(false);
            }
        }

        YearMonth ym = YearMonth.of(currentDate.getYear(), currentDate.getMonth());
        int days = ym.lengthOfMonth();

        LocalDate firstOfMonth = currentDate;
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;

        LocalDate today = LocalDate.now();

        int row = 0, col = firstDayOfWeek;

        for (int d = 1; d <= days; d++) {
            buttons[row][col].setText(String.valueOf(d));
            buttons[row][col].setEnabled(true);

            // Mark today
            if (d == today.getDayOfMonth() &&
                currentDate.getMonth() == today.getMonth() &&
                currentDate.getYear() == today.getYear()) {
                buttons[row][col].putClientProperty("isToday", true);
            } else {
                buttons[row][col].putClientProperty("isToday", false);
            }

            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
        }

        repaint();
    }

    public String pickDate() {
        setVisible(true);
        return selectedDate;
    }
}
