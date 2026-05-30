package com.fooddonation.ui;

import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.panels.DashboardPanel;
import com.fooddonation.ui.panels.LoginPanel;
import com.fooddonation.ui.panels.RegisterPanel;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

public class MainFrame extends JFrame {
    private final AppServices services;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);

    public MainFrame(AppServices services) {
        this.services = services;
        setTitle("Food Waste Reduction and Donation Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1260, 780);
        setLocationRelativeTo(null);
        setMinimumSize(new java.awt.Dimension(1040, 680));
        root.setBackground(Theme.BACKGROUND);
        setContentPane(root);
        showLogin();
    }

    public AppServices getServices() {
        return services;
    }

    public void showLogin() {
        root.add(new LoginPanel(this, services), "login");
        cardLayout.show(root, "login");
    }

    public void showRegistration() {
        root.add(new RegisterPanel(this, services), "register");
        cardLayout.show(root, "register");
    }

    public void showDashboard(User user) {
        root.add(new DashboardPanel(this, services, user), "dashboard");
        cardLayout.show(root, "dashboard");
    }
}
