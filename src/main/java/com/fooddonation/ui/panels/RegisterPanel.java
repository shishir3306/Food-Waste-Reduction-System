package com.fooddonation.ui.panels;

import com.fooddonation.model.RegistrationRequest;
import com.fooddonation.model.Role;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.MainFrame;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;

public class RegisterPanel extends JPanel {
    private final MainFrame frame;
    private final AppServices services;
    private final JComboBox<Role> roleCombo = UiUtils.combo(Role.values());
    private final JTextField organizationField = UiUtils.textField();
    private final JTextField contactField = UiUtils.textField();
    private final JTextField emailField = UiUtils.textField();
    private final JTextField phoneField = UiUtils.textField();
    private final JTextField addressField = UiUtils.textField();
    private final JPasswordField passwordField = UiUtils.passwordField();
    private final JPasswordField confirmField = UiUtils.passwordField();
    private final JTextField typeField = UiUtils.textField();
    private final JTextField licenseField = UiUtils.textField();
    private final JTextField serviceAreaField = UiUtils.textField();
    private final JTextField capacityField = UiUtils.textField();

    public RegisterPanel(MainFrame frame, AppServices services) {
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
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new java.awt.Dimension(620, 1400));        
        JButton registerButton = UiUtils.primaryButton("Submit registration");
        JButton backButton = UiUtils.secondaryButton("Back to login");
        capacityField.setText("100");

        int y = 0;
        card.add(UiUtils.title("Register Organization"), UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Role"), UiUtils.gbc(0, y++));
        card.add(roleCombo, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Organization name"), UiUtils.gbc(0, y++));
        card.add(organizationField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Contact person"), UiUtils.gbc(0, y++));
        card.add(contactField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Email"), UiUtils.gbc(0, y++));
        card.add(emailField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Phone"), UiUtils.gbc(0, y++));
        card.add(phoneField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Address"), UiUtils.gbc(0, y++));
        card.add(addressField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Password"), UiUtils.gbc(0, y++));
        card.add(passwordField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Confirm password"), UiUtils.gbc(0, y++));
        card.add(confirmField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("Organization type or admin designation"), UiUtils.gbc(0, y++));
        card.add(typeField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("License or registration number"), UiUtils.gbc(0, y++));
        card.add(licenseField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("NGO service area"), UiUtils.gbc(0, y++));
        card.add(serviceAreaField, UiUtils.gbc(0, y++));
        card.add(UiUtils.label("NGO capacity per day"), UiUtils.gbc(0, y++));
        card.add(capacityField, UiUtils.gbc(0, y++));
        card.add(registerButton, UiUtils.gbc(0, y++));
        card.add(backButton, UiUtils.gbc(0, y));

        registerButton.addActionListener(event -> register());
        backButton.addActionListener(event -> frame.showLogin());
        JScrollPane scrollPane = new JScrollPane(card);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setPreferredSize(new java.awt.Dimension(700, 800));

        wrapper.setLayout(new BorderLayout());
        wrapper.add(scrollPane, BorderLayout.CENTER);

        return wrapper; 
    }

    private void register() {
        try {
            RegistrationRequest request = new RegistrationRequest();
            request.setRole((Role) roleCombo.getSelectedItem());
            request.setOrganizationName(organizationField.getText());
            request.setContactPerson(contactField.getText());
            request.setEmail(emailField.getText());
            request.setPhone(phoneField.getText());
            request.setAddress(addressField.getText());
            request.setPassword(new String(passwordField.getPassword()));
            request.setConfirmPassword(new String(confirmField.getPassword()));
            request.setOrganizationType(typeField.getText());
            request.setLicenseOrRegistrationNumber(licenseField.getText());
            request.setServiceArea(serviceAreaField.getText());
            request.setCapacityPerDay(parseCapacity());
            services.authService.register(request);
            UiUtils.showInfo(this, "Registration saved. Donor and NGO accounts require admin approval.");
            frame.showLogin();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private int parseCapacity() {
        try {
            return Integer.parseInt(capacityField.getText().trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
