package com.fooddonation.ui.panels;

import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.MainFrame;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;

public class LoginPanel extends JPanel {
    private final MainFrame frame;
    private final AppServices services;
    private final JTextField emailField = UiUtils.textField();
    private final JPasswordField passwordField = UiUtils.passwordField();

    public LoginPanel(MainFrame frame, AppServices services) {
        this.frame = frame;
        this.services = services;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(buildForm(), BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BACKGROUND);

        JPanel card = UiUtils.surface();
        card.setLayout(new java.awt.GridBagLayout());
        card.setPreferredSize(new java.awt.Dimension(430, 430));

        JLabel title = UiUtils.title("Food Donation System");
        JLabel subtitle = UiUtils.label("Secure desktop access for donors, NGOs, and administrators");
        JButton loginButton = UiUtils.primaryButton("Login");
        JButton registerButton = UiUtils.secondaryButton("Create account");
        JButton forgotButton = UiUtils.secondaryButton("Forgot password");

        emailField.setText("admin@fooddonation.local");
        passwordField.setText("Admin@123");

        card.add(title, UiUtils.gbc(0, 0));
        card.add(subtitle, UiUtils.gbc(0, 1));
        card.add(UiUtils.label("Email"), UiUtils.gbc(0, 2));
        card.add(emailField, UiUtils.gbc(0, 3));
        card.add(UiUtils.label("Password"), UiUtils.gbc(0, 4));
        card.add(passwordField, UiUtils.gbc(0, 5));
        card.add(loginButton, UiUtils.gbc(0, 6));
        card.add(registerButton, UiUtils.gbc(0, 7));
        card.add(forgotButton, UiUtils.gbc(0, 8));

        loginButton.addActionListener(event -> login());
        registerButton.addActionListener(event -> frame.showRegistration());
        forgotButton.addActionListener(event -> resetPassword());
        passwordField.addActionListener(event -> login());

        wrapper.add(card);
        return wrapper;
    }

    private void login() {
        try {
            User user = services.authService.login(emailField.getText(), passwordField.getPassword());
            SwingUtilities.invokeLater(() -> frame.showDashboard(user));
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void resetPassword() {
        String email = javax.swing.JOptionPane.showInputDialog(this, "Enter registered email:");
        if (email == null || email.isBlank()) {
            return;
        }
        try {
            String tempPassword = services.authService.resetPassword(email);
            UiUtils.showInfo(this, "Temporary password: " + tempPassword + "\nChange it after login.");
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }
}
