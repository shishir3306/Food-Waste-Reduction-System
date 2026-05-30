package com.fooddonation.ui.panels;

import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.FoodDonation;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;
import com.fooddonation.util.DateTimeUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DonationManagementPanel extends JPanel implements Refreshable {
    private final AppServices services;
    private final User user;
    private final JTable table = UiUtils.table();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Food", "Quantity", "Type", "Expiry", "Status", "Donor", "Accepted NGO", "Warning"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTextField foodField = UiUtils.textField();
    private final JTextField quantityField = UiUtils.textField();
    private final JComboBox<String> typeCombo = UiUtils.combo(new String[]{
            "Cooked Food", "Bakery", "Packaged", "Dairy", "Produce", "Beverages", "Other"
    });
    private final JTextField prepField = UiUtils.textField();
    private final JTextField expiryField = UiUtils.textField();
    private final JTextField addressField = UiUtils.textField();
    private final JTextField imageField = UiUtils.textField();
    private final JTextArea instructionArea = UiUtils.textArea(3);
    private final List<FoodDonation> currentRows = new ArrayList<>();
    private Integer selectedDonationId;

    public DonationManagementPanel(AppServices services, User user) {
        this.services = services;
        this.user = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        table.setModel(model);
        if (user.getRole() == Role.DONOR) {
            add(buildForm(), BorderLayout.NORTH);
        } else {
            add(UiUtils.subtitle("Monitor Donations"), BorderLayout.NORTH);
        }
        add(UiUtils.scroll(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                populateSelected();
            }
        });
    }

    @Override
    public void refreshData() {
        try {
            List<FoodDonation> donations = user.getRole() == Role.DONOR
                    ? services.donationService.myDonations(user)
                    : services.adminService.donations();
            currentRows.clear();
            currentRows.addAll(donations);
            model.setRowCount(0);
            for (FoodDonation donation : donations) {
                String warning = donation.isExpired() ? "Expired" : donation.expiresWithinHours(4) ? "Expires soon" : "";
                model.addRow(new Object[]{
                        donation.getId(),
                        donation.getFoodName(),
                        donation.getQuantity(),
                        donation.getFoodType(),
                        DateTimeUtil.format(donation.getExpiryDate()),
                        donation.getStatus(),
                        donation.getDonorName(),
                        donation.getAcceptedNgoName() == null ? "" : donation.getAcceptedNgoName(),
                        warning
                });
            }
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private JPanel buildForm() {
        JPanel wrapper = UiUtils.surface();
        wrapper.setLayout(new BorderLayout(12, 12));
        wrapper.add(UiUtils.subtitle("Add or Edit Surplus Food"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        prepField.setText(DateTimeUtil.format(LocalDateTime.now()));
        expiryField.setText(DateTimeUtil.format(LocalDateTime.now().plusHours(6)));
        int y = 0;
        form.add(UiUtils.label("Food name"), UiUtils.gbc(0, y));
        form.add(foodField, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Quantity"), UiUtils.gbc(0, y));
        form.add(quantityField, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Food type"), UiUtils.gbc(0, y));
        form.add(typeCombo, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Preparation date (" + DateTimeUtil.DATE_TIME_PATTERN + ")"), UiUtils.gbc(0, y));
        form.add(prepField, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Expiry date (" + DateTimeUtil.DATE_TIME_PATTERN + ")"), UiUtils.gbc(0, y));
        form.add(expiryField, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Pickup address"), UiUtils.gbc(0, y));
        form.add(addressField, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Image path"), UiUtils.gbc(0, y));
        form.add(imageField, UiUtils.gbc(1, y++));
        form.add(UiUtils.label("Handling instructions"), UiUtils.gbc(0, y));
        form.add(UiUtils.scroll(instructionArea), UiUtils.gbc(1, y));
        wrapper.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actions.setBackground(Theme.SURFACE);
        JButton add = UiUtils.primaryButton("Save donation");
        JButton clear = UiUtils.secondaryButton("Clear");
        JButton choose = UiUtils.secondaryButton("Upload image");
        JButton cancel = UiUtils.dangerButton("Cancel listing");
        actions.add(add);
        actions.add(clear);
        actions.add(choose);
        actions.add(cancel);
        wrapper.add(actions, BorderLayout.SOUTH);

        add.addActionListener(event -> saveDonation());
        clear.addActionListener(event -> clearForm());
        choose.addActionListener(event -> chooseImage());
        cancel.addActionListener(event -> cancelDonation());
        return wrapper;
    }

    private void saveDonation() {
        try {
            FoodDonation donation = fromForm();
            if (selectedDonationId == null) {
                services.donationService.addDonation(user, donation);
                UiUtils.showInfo(this, "Donation saved and visible to NGOs.");
            } else {
                donation.setId(selectedDonationId);
                services.donationService.updateDonation(user, donation);
                UiUtils.showInfo(this, "Donation updated.");
            }
            clearForm();
            refreshData();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void cancelDonation() {
        if (selectedDonationId == null) {
            UiUtils.showInfo(this, "Select a donation first.");
            return;
        }
        try {
            services.donationService.cancelDonation(user, selectedDonationId);
            clearForm();
            refreshData();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private FoodDonation fromForm() throws Exception {
        FoodDonation donation = new FoodDonation();
        donation.setFoodName(foodField.getText());
        donation.setQuantity(quantityField.getText());
        donation.setFoodType(String.valueOf(typeCombo.getSelectedItem()));
        donation.setPreparationDate(DateTimeUtil.parse(prepField.getText()));
        donation.setExpiryDate(DateTimeUtil.parse(expiryField.getText()));
        donation.setPickupAddress(addressField.getText());
        donation.setHandlingInstructions(instructionArea.getText());
        donation.setImagePath(imageField.getText());
        donation.setStatus(DonationStatus.AVAILABLE);
        return donation;
    }

    private void populateSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || user.getRole() != Role.DONOR) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int donationId = (int) model.getValueAt(modelRow, 0);
        currentRows.stream()
                .filter(donation -> donation.getId() == donationId)
                .findFirst()
                .ifPresent(this::fillForm);
    }

    private void fillForm(FoodDonation donation) {
        selectedDonationId = donation.getId();
        foodField.setText(donation.getFoodName());
        quantityField.setText(donation.getQuantity());
        typeCombo.setSelectedItem(donation.getFoodType());
        prepField.setText(DateTimeUtil.format(donation.getPreparationDate()));
        expiryField.setText(DateTimeUtil.format(donation.getExpiryDate()));
        addressField.setText(donation.getPickupAddress());
        imageField.setText(donation.getImagePath());
        instructionArea.setText(donation.getHandlingInstructions());
    }

    private void clearForm() {
        selectedDonationId = null;
        foodField.setText("");
        quantityField.setText("");
        typeCombo.setSelectedIndex(0);
        prepField.setText(DateTimeUtil.format(LocalDateTime.now()));
        expiryField.setText(DateTimeUtil.format(LocalDateTime.now().plusHours(6)));
        addressField.setText(user.getAddress());
        imageField.setText("");
        instructionArea.setText("");
        table.clearSelection();
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            imageField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }
}
