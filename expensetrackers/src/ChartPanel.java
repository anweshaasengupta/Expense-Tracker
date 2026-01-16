import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class ChartPanel extends JPanel {

    private ExpenseManager manager;
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");

    // Modern color palette
    private static final Color[] CHART_COLORS = {
        new Color(79, 70, 229),   // Indigo
        new Color(16, 185, 129),  // Emerald
        new Color(239, 68, 68),   // Red
        new Color(245, 158, 11),  // Amber
        new Color(59, 130, 246), // Blue
        new Color(168, 85, 247),  // Purple
        new Color(236, 72, 153),  // Pink
        new Color(20, 184, 166)   // Teal
    };

    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BG_CARD = new Color(249, 250, 251);

    public ChartPanel(ExpenseManager manager) {
        this.manager = manager;
        setBackground(Color.WHITE);
    }

    @Override
    public Dimension getPreferredSize() {
        // Calculate dynamic height based on number of categories
        int baseHeight = 350; // Chart + title + stats base
        int categoryCount = 0;
        for (Expense expense : manager.getExpenses()) {
            // Count unique categories
        }
        Set<String> categories = new HashSet<>();
        for (Expense expense : manager.getExpenses()) {
            categories.add(expense.getCategory());
        }
        categoryCount = categories.size();
        int dynamicHeight = baseHeight + (categoryCount * 55) + 120;
        return new Dimension(380, Math.max(500, dynamicHeight));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // Calculate category totals
        Map<String, Double> categoryTotals = new LinkedHashMap<>();
        double total = 0;

        for (Expense expense : manager.getExpenses()) {
            String category = expense.getCategory();
            double amount = expense.getAmount();
            categoryTotals.put(category, categoryTotals.getOrDefault(category, 0.0) + amount);
            total += amount;
        }

        int yOffset = 10;

        if (total == 0) {
            drawEmptyState(g2d, yOffset);
            return;
        }

        // Draw donut chart
        yOffset = drawDonutChart(g2d, categoryTotals, total, yOffset);

        // Draw legend
        yOffset = drawLegend(g2d, categoryTotals, total, yOffset + 30);

        // Draw stats
        drawStats(g2d, total, yOffset + 20);
    }

    private void drawEmptyState(Graphics2D g2d, int y) {
        g2d.setColor(TEXT_SECONDARY);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        String msg1 = "No expenses yet";
        String msg2 = "Add your first expense to see analytics";

        FontMetrics fm = g2d.getFontMetrics();
        int x1 = (getWidth() - fm.stringWidth(msg1)) / 2;
        int x2 = (getWidth() - fm.stringWidth(msg2)) / 2;

        g2d.drawString(msg1, x1, getHeight() / 2 - 20);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2d.drawString(msg2, x2, getHeight() / 2 + 10);

        // Draw empty circle
        g2d.setColor(BG_CARD);
        g2d.setStroke(new BasicStroke(20));
        int size = 150;
        int cx = (getWidth() - size) / 2;
        g2d.drawOval(cx, 80, size, size);
    }

    private int drawDonutChart(Graphics2D g2d, Map<String, Double> categoryTotals, double total, int startY) {
        int chartSize = 180;
        int chartX = (getWidth() - chartSize) / 2;
        int chartY = startY;
        int thickness = 35;

        double startAngle = 90;
        int colorIndex = 0;

        // Draw segments
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            double amount = entry.getValue();
            double arcAngle = (amount / total) * 360;

            g2d.setColor(CHART_COLORS[colorIndex % CHART_COLORS.length]);
            g2d.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));

            Arc2D arc = new Arc2D.Double(
                chartX + thickness/2, chartY + thickness/2,
                chartSize - thickness, chartSize - thickness,
                startAngle, -arcAngle, Arc2D.OPEN
            );
            g2d.draw(arc);

            startAngle -= arcAngle;
            colorIndex++;
        }

        // Draw center text
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        String totalStr = "Rs " + moneyFormat.format(total);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = chartX + (chartSize - fm.stringWidth(totalStr)) / 2;
        int textY = chartY + chartSize / 2 + 5;
        g2d.drawString(totalStr, textX, textY);

        g2d.setColor(TEXT_SECONDARY);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        String label = "Total Spent";
        fm = g2d.getFontMetrics();
        textX = chartX + (chartSize - fm.stringWidth(label)) / 2;
        g2d.drawString(label, textX, textY + 18);

        return chartY + chartSize;
    }


    private int drawLegend(Graphics2D g2d, Map<String, Double> categoryTotals, double total, int startY) {
        int y = startY;
        int colorIndex = 0;
        int padding = 20;

        // Section title
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2d.drawString("Breakdown by Category", padding, y);
        y += 25;

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            String category = entry.getKey();
            double amount = entry.getValue();
            double percentage = (amount / total) * 100;

            // Color dot
            g2d.setColor(CHART_COLORS[colorIndex % CHART_COLORS.length]);
            g2d.fillOval(padding, y - 10, 12, 12);

            // Category name
            g2d.setColor(TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2d.drawString(category, padding + 20, y);

            // Amount and percentage (right aligned)
            String amountStr = "Rs " + moneyFormat.format(amount);
            String percentStr = String.format("%.1f%%", percentage);

            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(amountStr, getWidth() - padding - fm.stringWidth(amountStr), y);

            g2d.setColor(TEXT_SECONDARY);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            fm = g2d.getFontMetrics();
            g2d.drawString(percentStr, getWidth() - padding - fm.stringWidth(percentStr), y + 15);

            // Progress bar
            int barWidth = getWidth() - 2 * padding;
            int barHeight = 6;
            int barY = y + 22;

            g2d.setColor(BG_CARD);
            g2d.fillRoundRect(padding, barY, barWidth, barHeight, 3, 3);

            g2d.setColor(CHART_COLORS[colorIndex % CHART_COLORS.length]);
            int filledWidth = (int) (barWidth * (percentage / 100));
            g2d.fillRoundRect(padding, barY, filledWidth, barHeight, 3, 3);

            y += 50;
            colorIndex++;
        }

        return y;
    }

    private void drawStats(Graphics2D g2d, double total, int startY) {
        int y = startY;
        int padding = 20;
        int expenseCount = manager.getExpenses().size();

        // Section title
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2d.drawString("Quick Stats", padding, y);
        y += 25;

        // Stats cards
        drawStatItem(g2d, "Total Transactions", String.valueOf(expenseCount), padding, y);
        y += 35;

        if (expenseCount > 0) {
            double avg = total / expenseCount;
            drawStatItem(g2d, "Average Expense", "Rs " + moneyFormat.format(avg), padding, y);
            y += 35;

            // Find highest expense
            double maxExpense = manager.getExpenses().stream()
                .mapToDouble(Expense::getAmount)
                .max()
                .orElse(0);
            drawStatItem(g2d, "Highest Expense", "Rs " + moneyFormat.format(maxExpense), padding, y);
        }
    }

    private void drawStatItem(Graphics2D g2d, String label, String value, int x, int y) {
        // Background
        g2d.setColor(BG_CARD);
        g2d.fillRoundRect(x, y - 15, getWidth() - 2 * x, 30, 8, 8);

        // Label
        g2d.setColor(TEXT_SECONDARY);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2d.drawString(label, x + 10, y + 2);

        // Value
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(value, getWidth() - x - 10 - fm.stringWidth(value), y + 2);
    }
}
