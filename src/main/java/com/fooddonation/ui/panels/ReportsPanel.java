package com.fooddonation.ui.panels;

import com.fooddonation.model.DashboardStats;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;
import com.fooddonation.ui.components.DashboardCard;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ReportsPanel extends JPanel implements Refreshable {
    private final AppServices services;
    private final User user;
    private final DashboardCard totalUsers = new DashboardCard("Total users", "0");
    private final DashboardCard ngos = new DashboardCard("Active NGOs", "0");
    private final DashboardCard success = new DashboardCard("Pickup success", "0%");
    private final DashboardCard foodSaved = new DashboardCard("Food rescued kg", "0");
    private final JTable table = UiUtils.table();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Month", "Donations", "Food saved kg", "Completed"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final MonthlyChart chart = new MonthlyChart();

    public ReportsPanel(AppServices services, User user) {
        this.services = services;
        this.user = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        table.setModel(model);
        add(buildHeader(), BorderLayout.NORTH);
        JPanel center = new JPanel(new GridLayout(1, 2, 16, 16));
        center.setBackground(Theme.BACKGROUND);
        center.add(UiUtils.scroll(table));
        center.add(chart);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            DashboardStats stats = services.reportService.stats(user);
            totalUsers.setValue(String.valueOf(stats.getTotalUsers()));
            ngos.setValue(String.valueOf(stats.getActiveNgos()));
            success.setValue(String.format("%.1f%%", stats.getPickupSuccessRate()));
            foodSaved.setValue(String.format("%.1f", stats.getFoodRescuedKg()));
            List<String[]> rows = services.reportService.monthlyAnalytics(user);
            model.setRowCount(0);
            List<String[]> chartRows = new ArrayList<>();
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                model.addRow(row);
                chartRows.add(row);
            }
            chart.setRows(chartRows);
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private JPanel buildHeader() {
        JPanel panel = UiUtils.surface();
        panel.setLayout(new BorderLayout(12, 12));
        panel.add(UiUtils.subtitle("Reports and Analytics"), BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setBackground(Theme.SURFACE);
        cards.add(totalUsers);
        cards.add(ngos);
        cards.add(success);
        cards.add(foodSaved);
        panel.add(cards, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actions.setBackground(Theme.SURFACE);
        JButton csv = UiUtils.primaryButton("Export CSV");
        JButton pdf = UiUtils.secondaryButton("Export PDF");
        actions.add(csv);
        actions.add(pdf);
        panel.add(actions, BorderLayout.SOUTH);
        csv.addActionListener(event -> exportCsv());
        pdf.addActionListener(event -> exportPdf());
        return panel;
    }

    private void exportCsv() {
        try {
            Path file = services.reportService.exportCsv(user);
            UiUtils.showInfo(this, "CSV exported to:\n" + file);
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void exportPdf() {
        try {
            Path file = services.reportService.exportPdf(user);
            UiUtils.showInfo(this, "PDF exported to:\n" + file);
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private static class MonthlyChart extends JPanel {
        private List<String[]> rows = List.of();

        MonthlyChart() {
            setBackground(Theme.SURFACE);
            setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(Theme.BORDER),
                    new javax.swing.border.EmptyBorder(16, 16, 16, 16)));
            setPreferredSize(new Dimension(320, 320));
        }

        void setRows(List<String[]> rows) {
            this.rows = rows;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.SUBTITLE);
            g2.drawString("Monthly donation volume", 18, 30);
            if (rows.isEmpty()) {
                g2.setColor(Theme.MUTED);
                g2.drawString("No analytics yet.", 18, 70);
                g2.dispose();
                return;
            }
            int width = getWidth() - 54;
            int height = getHeight() - 90;
            int x = 28;
            int yBase = getHeight() - 38;
            int max = rows.stream().mapToInt(row -> parseInt(row[1])).max().orElse(1);
            int barWidth = Math.max(18, width / Math.max(1, rows.size()) - 8);
            for (int i = rows.size() - 1; i >= 0; i--) {
                String[] row = rows.get(i);
                int value = parseInt(row[1]);
                int barHeight = (int) (height * (value / (double) max));
                g2.setColor(Theme.PRIMARY);
                g2.fillRect(x, yBase - barHeight, barWidth, barHeight);
                g2.setColor(Color.WHITE);
                g2.drawString(String.valueOf(value), x + 2, yBase - barHeight - 6);
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.SMALL);
                g2.drawString(row[0], x - 2, yBase + 18);
                x += barWidth + 8;
            }
            g2.dispose();
        }

        private static int parseInt(String value) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                return 0;
            }
        }
    }
}
