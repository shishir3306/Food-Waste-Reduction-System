package com.fooddonation.ui.panels;

import com.fooddonation.model.FoodDonation;
import com.fooddonation.model.PickupRequest;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;
import com.fooddonation.util.DateTimeUtil;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class AdminPanel extends JPanel implements Refreshable {
    private final AppServices services;
    private final JTable usersTable = UiUtils.table();
    private final JTable donationsTable = UiUtils.table();
    private final JTable pickupsTable = UiUtils.table();
    private final DefaultTableModel usersModel = new DefaultTableModel(
            new String[]{"ID", "Organization", "Role", "Email", "Phone", "Approved", "Active", "Created"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel donationsModel = new DefaultTableModel(
            new String[]{"ID", "Food", "Quantity", "Type", "Status", "Donor", "NGO", "Expiry"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel pickupsModel = new DefaultTableModel(
            new String[]{"ID", "Donation", "Food", "Donor", "NGO", "Schedule", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<User> users = new ArrayList<>();

    public AdminPanel(AppServices services) {
        this.services = services;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        usersTable.setModel(usersModel);
        donationsTable.setModel(donationsModel);
        pickupsTable.setModel(pickupsModel);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        loadUsers();
        loadDonations();
        loadPickups();
    }

    private JPanel buildHeader() {
        JPanel panel = UiUtils.surface();
        panel.setLayout(new BorderLayout(10, 10));
        panel.add(UiUtils.subtitle("Admin Control Panel"), BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actions.setBackground(Theme.SURFACE);
        JButton approve = UiUtils.primaryButton("Approve user");
        JButton suspend = UiUtils.dangerButton("Suspend");
        JButton activate = UiUtils.secondaryButton("Activate");
        JButton refresh = UiUtils.secondaryButton("Refresh");
        actions.add(approve);
        actions.add(suspend);
        actions.add(activate);
        actions.add(refresh);
        panel.add(actions, BorderLayout.CENTER);
        approve.addActionListener(event -> updateSelectedUser("approve"));
        suspend.addActionListener(event -> updateSelectedUser("suspend"));
        activate.addActionListener(event -> updateSelectedUser("activate"));
        refresh.addActionListener(event -> refreshData());
        return panel;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.SURFACE);
        tabs.setForeground(Theme.TEXT);
        tabs.addTab("Users", UiUtils.scroll(usersTable));
        tabs.addTab("Donations", UiUtils.scroll(donationsTable));
        tabs.addTab("Pickups", UiUtils.scroll(pickupsTable));
        return tabs;
    }

    private void loadUsers() {
        try {
            users.clear();
            users.addAll(services.adminService.users());
            usersModel.setRowCount(0);
            for (User user : users) {
                usersModel.addRow(new Object[]{
                        user.getId(),
                        user.getOrganizationName(),
                        user.getRole(),
                        user.getEmail(),
                        user.getPhone(),
                        user.isApproved(),
                        user.isActive(),
                        DateTimeUtil.format(user.getCreatedAt())
                });
            }
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void loadDonations() {
        try {
            donationsModel.setRowCount(0);
            for (FoodDonation donation : services.adminService.donations()) {
                donationsModel.addRow(new Object[]{
                        donation.getId(),
                        donation.getFoodName(),
                        donation.getQuantity(),
                        donation.getFoodType(),
                        donation.getStatus(),
                        donation.getDonorName(),
                        donation.getAcceptedNgoName() == null ? "" : donation.getAcceptedNgoName(),
                        DateTimeUtil.format(donation.getExpiryDate())
                });
            }
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void loadPickups() {
        try {
            pickupsModel.setRowCount(0);
            for (PickupRequest pickup : services.adminService.pickups()) {
                pickupsModel.addRow(new Object[]{
                        pickup.getId(),
                        pickup.getDonationId(),
                        pickup.getFoodName(),
                        pickup.getDonorName(),
                        pickup.getNgoName(),
                        DateTimeUtil.format(pickup.getScheduledAt()),
                        pickup.getStatus()
                });
            }
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void updateSelectedUser(String action) {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            UiUtils.showInfo(this, "Select a user in the Users tab first.");
            return;
        }
        int modelRow = usersTable.convertRowIndexToModel(row);
        int userId = (int) usersModel.getValueAt(modelRow, 0);
        try {
            switch (action) {
                case "approve" -> services.adminService.approveUser(userId);
                case "suspend" -> services.adminService.suspendUser(userId);
                case "activate" -> services.adminService.activateUser(userId);
                default -> throw new IllegalArgumentException(action);
            }
            refreshData();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }
}
