package com.fooddonation.ui.panels;

import com.fooddonation.model.PickupRequest;
import com.fooddonation.model.PickupStatus;
import com.fooddonation.model.User;
import com.fooddonation.service.AppServices;
import com.fooddonation.ui.Refreshable;
import com.fooddonation.ui.Theme;
import com.fooddonation.ui.UiUtils;
import com.fooddonation.util.DateTimeUtil;
import com.fooddonation.util.QrCodeUtil;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PickupTrackingPanel extends JPanel implements Refreshable {
    private final AppServices services;
    private final User user;
    private final JTable table = UiUtils.table();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Donation", "Food", "Donor", "NGO", "Schedule", "Status", "Address", "QR Code"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<PickupRequest> currentRows = new ArrayList<>();

    public PickupTrackingPanel(AppServices services, User user) {
        this.services = services;
        this.user = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new javax.swing.border.EmptyBorder(0, 20, 20, 20));
        table.setModel(model);
        add(buildActions(), BorderLayout.NORTH);
        add(UiUtils.scroll(table), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            currentRows.clear();
            currentRows.addAll(services.pickupService.pickupsFor(user));
            model.setRowCount(0);
            for (PickupRequest pickup : currentRows) {
                model.addRow(new Object[]{
                        pickup.getId(),
                        pickup.getDonationId(),
                        pickup.getFoodName(),
                        pickup.getDonorName(),
                        pickup.getNgoName(),
                        DateTimeUtil.format(pickup.getScheduledAt()),
                        pickup.getStatus(),
                        pickup.getPickupAddress(),
                        pickup.getQrCode()
                });
            }
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private JPanel buildActions() {
        JPanel panel = UiUtils.surface();
        panel.setLayout(new BorderLayout(10, 10));
        panel.add(UiUtils.subtitle("Pickup Tracking and Verification"), BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actions.setBackground(Theme.SURFACE);
        JButton refresh = UiUtils.secondaryButton("Refresh");
        JButton qr = UiUtils.secondaryButton("Generate QR");
        JButton scan = UiUtils.secondaryButton("Scan QR image");
        JButton pickedUp = UiUtils.primaryButton("Confirm handover");
        JButton delivered = UiUtils.secondaryButton("Mark delivered");
        JButton completed = UiUtils.secondaryButton("Complete");
        actions.add(refresh);
        actions.add(qr);
        actions.add(scan);
        actions.add(pickedUp);
        actions.add(delivered);
        actions.add(completed);
        panel.add(actions, BorderLayout.CENTER);

        refresh.addActionListener(event -> refreshData());
        qr.addActionListener(event -> showQr());
        scan.addActionListener(event -> scanQrAndConfirm());
        pickedUp.addActionListener(event -> updateStatus(PickupStatus.PICKED_UP));
        delivered.addActionListener(event -> updateStatus(PickupStatus.DELIVERED));
        completed.addActionListener(event -> updateStatus(PickupStatus.COMPLETED));
        return panel;
    }

    private void showQr() {
        PickupRequest pickup = selectedPickup();
        if (pickup == null) {
            UiUtils.showInfo(this, "Select a pickup first.");
            return;
        }
        try {
            Path file = QrCodeUtil.saveQrImage(pickup.getQrCode(),
                    Path.of("exports", "pickup-" + pickup.getId() + "-qr.png"));
            JLabel imageLabel = new JLabel(new ImageIcon(file.toString()));
            imageLabel.setText("<html><center>Pickup #" + pickup.getId() + "<br>" + pickup.getQrCode()
                    + "<br>" + file.toAbsolutePath() + "</center></html>");
            imageLabel.setHorizontalTextPosition(JLabel.CENTER);
            imageLabel.setVerticalTextPosition(JLabel.BOTTOM);
            JOptionPane.showMessageDialog(this, imageLabel, "Pickup Verification QR", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void updateStatus(PickupStatus status) {
        PickupRequest pickup = selectedPickup();
        if (pickup == null) {
            UiUtils.showInfo(this, "Select a pickup first.");
            return;
        }
        String code = "";
        if (status == PickupStatus.PICKED_UP) {
            code = JOptionPane.showInputDialog(this, "Enter verification code from NGO QR:");
            if (code == null) {
                return;
            }
        }
        try {
            services.pickupService.updateStatus(user, pickup.getId(), status, code);
            UiUtils.showInfo(this, "Pickup updated to " + status + ".");
            refreshData();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private void scanQrAndConfirm() {
        PickupRequest pickup = selectedPickup();
        if (pickup == null) {
            UiUtils.showInfo(this, "Select a pickup first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            String code = QrCodeUtil.scanImage(chooser.getSelectedFile().toPath());
            services.pickupService.updateStatus(user, pickup.getId(), PickupStatus.PICKED_UP, code);
            UiUtils.showInfo(this, "QR scanned and handover confirmed.");
            refreshData();
        } catch (Exception ex) {
            UiUtils.showError(this, ex);
        }
    }

    private PickupRequest selectedPickup() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int pickupId = (int) model.getValueAt(modelRow, 0);
        return currentRows.stream()
                .filter(pickup -> pickup.getId() == pickupId)
                .findFirst()
                .orElse(null);
    }
}
