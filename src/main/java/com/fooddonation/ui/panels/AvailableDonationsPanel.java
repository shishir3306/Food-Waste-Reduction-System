package com.fooddonation.ui.panels;

import com.fooddonation.model.FoodDonation;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;
import com.fooddonation.util.DateTimeUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AvailableDonationsPanel extends JPanel implements Refreshable {
    private final AppServices services;
    private final User user;
    private final JTextField searchField = UiUtils.textField();
    private final JTextField locationField = UiUtils.textField();
    private final JTextField minQuantityField = UiUtils.textField();
    private final JComboBox<String> typeCombo = UiUtils.combo(new String[]{
            "All", "Cooked Food", "Bakery", "Packaged", "Dairy", "Produce", "Beverages", "Other"
    });
    private final JTable table = UiUtils.table();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Food", "Quantity", "Type", "Expiry", "Donor", "Address", "Instructions"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<FoodDonation> currentRows = new ArrayList<>();

    public AvailableDonationsPanel(AppServices services, User user) {
        this.services = services;
        this.user = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        table.setModel(model);
        add(buildFilters(), BorderLayout.NORTH);
        add(UiUtils.scroll(table), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            Double minQuantity = parseMinimumQuantity();
            List<FoodDonation> donations = services.donationService.availableDonations(
                    searchField.getText(),
                    locationField.getText(),
                    String.valueOf(typeCombo.getSelectedItem()),
                    minQuantity
            );
            currentRows.clear();
            currentRows.addAll(donations);
            model.setRowCount(0);
            for (FoodDonation donation : donations) {
                model.addRow(new Object[]{
                        donation.getId(),
                        donation.getFoodName(),
                        donation.getQuantity(),
                        donation.getFoodType(),
                        DateTimeUtil.format(donation.getExpiryDate()),
                        donation.getDonorName(),
                        donation.getPickupAddress(),
                        donation.getHandlingInstructions()
                });
            }
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private JPanel buildFilters() {
        JPanel panel = UiUtils.surface();
        panel.setLayout(new BorderLayout(10, 10));
        panel.add(UiUtils.subtitle("Available Food Donations"), BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.setBackground(Theme.SURFACE);
        searchField.setToolTipText("Search food name or instructions");
        locationField.setToolTipText("Filter by pickup address");
        minQuantityField.setToolTipText("Minimum estimated kg");
        minQuantityField.setText("0");
        JButton search = UiUtils.primaryButton("Search");
        JButton accept = UiUtils.secondaryButton("Accept donation");
        controls.add(UiUtils.label("Search"));
        controls.add(searchField);
        controls.add(UiUtils.label("Location"));
        controls.add(locationField);
        controls.add(UiUtils.label("Type"));
        controls.add(typeCombo);
        controls.add(UiUtils.label("Min kg"));
        controls.add(minQuantityField);
        controls.add(search);
        controls.add(accept);
        panel.add(controls, BorderLayout.CENTER);
        search.addActionListener(event -> refreshData());
        accept.addActionListener(event -> acceptSelected());
        return panel;
    }

    private void acceptSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtils.showInfo(this, "Select a donation first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int donationId = (int) model.getValueAt(modelRow, 0);
        String defaultTime = DateTimeUtil.format(LocalDateTime.now().plusHours(1));
        String entered = JOptionPane.showInputDialog(this,
                "Pickup schedule (" + DateTimeUtil.DATE_TIME_PATTERN + "):", defaultTime);
        if (entered == null || entered.isBlank()) {
            return;
        }
        try {
            int pickupId = services.pickupService.acceptDonation(user, donationId, DateTimeUtil.parse(entered));
            UiUtils.showInfo(this, "Donation accepted. Pickup #" + pickupId + " has been generated.");
            refreshData();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private Double parseMinimumQuantity() {
        try {
            double value = Double.parseDouble(minQuantityField.getText().trim());
            return value <= 0 ? null : value;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
