package com.fooddonation.ui.panels;

import com.fooddonation.dao.Database;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.MainFrame;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class SettingsPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final AppServices services;
    private final User user;
    private final JLabel databaseLabel = UiUtils.label("");

    public SettingsPanel(MainFrame frame, AppServices services, User user) {
        this.frame = frame;
        this.services = services;
        this.user = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        add(buildSettings(), BorderLayout.NORTH);
    }

    @Override
    public void refreshData() {
        databaseLabel.setText(Database.connectionSummary());
    }

    private JPanel buildSettings() {
        JPanel panel = UiUtils.surface();
        panel.setLayout(new BorderLayout(16, 16));
        panel.add(UiUtils.subtitle("Settings"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(0, 1, 8, 8));
        fields.setBackground(Theme.SURFACE);
        fields.add(UiUtils.label("Organization: " + user.getOrganizationName()));
        fields.add(UiUtils.label("Contact: " + user.getContactPerson()));
        fields.add(UiUtils.label("Email: " + user.getEmail()));
        fields.add(UiUtils.label("Phone: " + user.getPhone()));
        fields.add(UiUtils.label("Role: " + user.getRole()));
        fields.add(UiUtils.label("Database connection:"));
        fields.add(databaseLabel);
        panel.add(fields, BorderLayout.CENTER);

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));
        actions.setBackground(Theme.SURFACE);
        JButton markRead = UiUtils.secondaryButton("Mark notifications read");
        JButton logout = UiUtils.dangerButton("Logout");
        actions.add(markRead);
        actions.add(logout);
        panel.add(actions, BorderLayout.SOUTH);
        markRead.addActionListener(event -> markNotificationsRead());
        logout.addActionListener(event -> frame.showLogin());
        return panel;
    }

    private void markNotificationsRead() {
        try {
            services.notificationService.markRead(user.getId());
            UiUtils.showInfo(this, "Notifications marked as read.");
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }
}
