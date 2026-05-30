package com.fooddonation.ui.panels;

import com.fooddonation.model.Role;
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
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final MainFrame frame;
    private final AppServices services;
    private final User currentUser;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private final Map<String, JPanel> views = new LinkedHashMap<>();

    public DashboardPanel(MainFrame frame, AppServices services, User currentUser) {
        this.frame = frame;
        this.services = services;
        this.currentUser = currentUser;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        content.setBackground(Theme.BACKGROUND);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMain(), BorderLayout.CENTER);
        showView("Dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(Theme.SURFACE);
        sidebar.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        JPanel top = new JPanel(new BorderLayout(8, 4));
        top.setBackground(Theme.SURFACE);
        top.setBorder(new javax.swing.border.EmptyBorder(22, 18, 18, 18));
        JLabel title = UiUtils.subtitle("Food Rescue");
        JLabel role = UiUtils.label(currentUser.getRole().name() + " workspace");
        top.add(title, BorderLayout.NORTH);
        top.add(role, BorderLayout.CENTER);
        sidebar.add(top, BorderLayout.NORTH);

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 8));
        nav.setBackground(Theme.SURFACE);
        nav.setBorder(new javax.swing.border.EmptyBorder(8, 12, 8, 12));
        addNav(nav, "Dashboard", new OverviewPanel(services, currentUser));
        if (currentUser.getRole() == Role.DONOR) {
            addNav(nav, "Donations", new DonationManagementPanel(services, currentUser));
            addNav(nav, "Pickups", new PickupTrackingPanel(services, currentUser));
            addNav(nav, "Reports", new ReportsPanel(services, currentUser));
        } else if (currentUser.getRole() == Role.NGO) {
            addNav(nav, "Available Food", new AvailableDonationsPanel(services, currentUser));
            addNav(nav, "Pickups", new PickupTrackingPanel(services, currentUser));
            addNav(nav, "Reports", new ReportsPanel(services, currentUser));
        } else {
            addNav(nav, "Admin", new AdminPanel(services));
            addNav(nav, "Donations", new DonationManagementPanel(services, currentUser));
            addNav(nav, "Pickups", new PickupTrackingPanel(services, currentUser));
            addNav(nav, "Reports", new ReportsPanel(services, currentUser));
        }
        addNav(nav, "Settings", new SettingsPanel(frame, services, currentUser));
        sidebar.add(nav, BorderLayout.CENTER);

        JButton logout = UiUtils.dangerButton("Logout");
        logout.addActionListener(event -> frame.showLogin());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Theme.SURFACE);
        bottom.setBorder(new javax.swing.border.EmptyBorder(12, 12, 18, 12));
        bottom.add(logout, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BACKGROUND);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 16));
        header.setBackground(Theme.BACKGROUND);
        header.add(UiUtils.title("Welcome, " + currentUser.getOrganizationName()));
        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private void addNav(JPanel nav, String name, JPanel panel) {
        views.put(name, panel);
        content.add(panel, name);
        JButton button = UiUtils.secondaryButton(name);
        button.setHorizontalAlignment(JButton.LEFT);
        button.addActionListener(event -> showView(name));
        nav.add(button);
    }

    private void showView(String name) {
        JPanel panel = views.get(name);
        if (panel instanceof Refreshable refreshable) {
            refreshable.refreshData();
        }
        contentLayout.show(content, name);
    }
}
