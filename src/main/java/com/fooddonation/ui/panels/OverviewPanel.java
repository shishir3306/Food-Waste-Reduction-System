package com.fooddonation.ui.panels;

import com.fooddonation.model.DashboardStats;
import com.fooddonation.model.Notification;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;
import com.fooddonation.ui.components.DashboardCard;
import com.fooddonation.util.DateTimeUtil;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class OverviewPanel extends JPanel implements Refreshable {
    private final AppServices services;
    private final User user;
    private final DashboardCard totalDonations = new DashboardCard("Total donations", "0");
    private final DashboardCard activeDonations = new DashboardCard("Active donations", "0");
    private final DashboardCard foodSaved = new DashboardCard("Food rescued kg", "0");
    private final DashboardCard pickups = new DashboardCard("Completed pickups", "0");
    private final DashboardCard pending = new DashboardCard("Pending pickups", "0");
    private final DashboardCard expired = new DashboardCard("Expired donations", "0");
    private final DefaultListModel<String> notificationModel = new DefaultListModel<>();

    public OverviewPanel(AppServices services, User user) {
        this.services = services;
        this.user = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        add(buildCards(), BorderLayout.NORTH);
        add(buildNotifications(), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            DashboardStats stats = services.reportService.stats(user);
            totalDonations.setValue(String.valueOf(stats.getTotalDonations()));
            activeDonations.setValue(String.valueOf(stats.getActiveDonations()));
            foodSaved.setValue(String.format("%.1f", stats.getFoodRescuedKg()));
            pickups.setValue(String.valueOf(stats.getCompletedPickups()));
            pending.setValue(String.valueOf(stats.getPendingPickups()));
            expired.setValue(String.valueOf(stats.getExpiredDonations()));
            loadNotifications();
        } catch (Exception ex) {
            notificationModel.clear();
            notificationModel.addElement("Database unavailable: " + ex.getMessage());
        }
    }

    private JPanel buildCards() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setBackground(Theme.BACKGROUND);
        grid.add(totalDonations);
        grid.add(activeDonations);
        grid.add(foodSaved);
        grid.add(pickups);
        grid.add(pending);
        grid.add(expired);
        return grid;
    }

    private JPanel buildNotifications() {
        JPanel panel = UiUtils.surface();
        panel.add(UiUtils.subtitle("Notifications and Expiry Warnings"), BorderLayout.NORTH);
        JList<String> list = new JList<>(notificationModel);
        list.setBackground(Theme.SURFACE);
        list.setForeground(Theme.TEXT);
        list.setFont(Theme.BODY);
        panel.add(UiUtils.scroll(list), BorderLayout.CENTER);
        return panel;
    }

    private void loadNotifications() throws Exception {
        notificationModel.clear();
        List<Notification> notifications = services.notificationService.recent(user.getId());
        if (notifications.isEmpty()) {
            notificationModel.addElement("No new notifications.");
            return;
        }
        for (Notification notification : notifications) {
            notificationModel.addElement(DateTimeUtil.format(notification.getCreatedAt()) + " - "
                    + notification.getTitle() + ": " + notification.getMessage());
        }
    }
}
