package com.fooddonation.service;

import com.fooddonation.dao.Database;
import com.fooddonation.dao.PickupDao;
import com.fooddonation.model.PickupRequest;
import com.fooddonation.model.PickupStatus;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;
import com.fooddonation.util.DateTimeUtil;
import com.fooddonation.util.QrCodeUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

public class PickupService {
    private final PickupDao pickupDao;

    public PickupService(PickupDao pickupDao) {
        this.pickupDao = pickupDao;
    }

    public int acceptDonation(User ngo, int donationId, LocalDateTime scheduledAt) throws AppException {
        if (ngo.getRole() != Role.NGO) {
            throw new AppException("Only NGO users can accept donations.");
        }
        if (scheduledAt == null || scheduledAt.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new AppException("Pickup schedule must be now or later.");
        }
        String qrToken = QrCodeUtil.generateToken();
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                DonationSnapshot donation = lockAvailableDonation(connection, donationId);
                try (PreparedStatement updateDonation = connection.prepareStatement("""
                        UPDATE food_donations
                        SET status = 'ACCEPTED', accepted_by_ngo_id = ?
                        WHERE id = ?
                        """)) {
                    updateDonation.setInt(1, ngo.getId());
                    updateDonation.setInt(2, donationId);
                    updateDonation.executeUpdate();
                }
                int pickupId;
                try (PreparedStatement insertPickup = connection.prepareStatement("""
                        INSERT INTO pickup_requests
                        (donation_id, donor_id, ngo_id, scheduled_at, status, qr_code, accepted_at)
                        VALUES (?, ?, ?, ?, 'ACCEPTED', ?, NOW())
                        """, Statement.RETURN_GENERATED_KEYS)) {
                    insertPickup.setInt(1, donationId);
                    insertPickup.setInt(2, donation.donorId());
                    insertPickup.setInt(3, ngo.getId());
                    insertPickup.setTimestamp(4, DateTimeUtil.toTimestamp(scheduledAt));
                    insertPickup.setString(5, qrToken);
                    insertPickup.executeUpdate();
                    try (ResultSet keys = insertPickup.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No pickup id returned.");
                        }
                        pickupId = keys.getInt(1);
                    }
                }
                insertNotification(connection, donation.donorId(), "Donation accepted",
                        ngo.getOrganizationName() + " accepted " + donation.foodName() + ".");
                insertNotification(connection, ngo.getId(), "Pickup generated",
                        "Pickup #" + pickupId + " has verification code " + qrToken + ".");
                connection.commit();
                return pickupId;
            } catch (SQLException | AppException ex) {
                connection.rollback();
                if (ex instanceof AppException appException) {
                    throw appException;
                }
                throw new AppException("Could not accept donation: " + ex.getMessage(), ex);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new AppException("Could not connect to database: " + ex.getMessage(), ex);
        }
    }

    public List<PickupRequest> pickupsFor(User user) throws AppException {
        return switch (user.getRole()) {
            case DONOR -> pickupDao.findForDonor(user.getId());
            case NGO -> pickupDao.findForNgo(user.getId());
            case ADMIN -> pickupDao.findAll();
        };
    }

    public void updateStatus(User user, int pickupId, PickupStatus nextStatus, String qrCodeInput) throws AppException {
        PickupRequest pickup = pickupDao.findById(pickupId)
                .orElseThrow(() -> new AppException("Pickup request not found."));
        ensureCanUpdate(user, pickup, nextStatus, qrCodeInput);
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String timestampColumn = switch (nextStatus) {
                    case PICKED_UP -> ", picked_up_at = NOW()";
                    case DELIVERED -> ", delivered_at = NOW()";
                    case COMPLETED -> ", completed_at = NOW()";
                    default -> "";
                };
                try (PreparedStatement pickupUpdate = connection.prepareStatement(
                        "UPDATE pickup_requests SET status = ?" + timestampColumn + " WHERE id = ?")) {
                    pickupUpdate.setString(1, nextStatus.name());
                    pickupUpdate.setInt(2, pickupId);
                    pickupUpdate.executeUpdate();
                }
                try (PreparedStatement donationUpdate = connection.prepareStatement(
                        "UPDATE food_donations SET status = ? WHERE id = ?")) {
                    donationUpdate.setString(1, nextStatus.name());
                    donationUpdate.setInt(2, pickup.getDonationId());
                    donationUpdate.executeUpdate();
                }
                insertNotification(connection, pickup.getDonorId(), "Pickup " + nextStatus.name(),
                        "Pickup #" + pickupId + " for " + pickup.getFoodName() + " is now " + nextStatus.name() + ".");
                insertNotification(connection, pickup.getNgoId(), "Pickup " + nextStatus.name(),
                        "Pickup #" + pickupId + " for " + pickup.getFoodName() + " is now " + nextStatus.name() + ".");
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw new AppException("Could not update pickup: " + ex.getMessage(), ex);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new AppException("Could not connect to database: " + ex.getMessage(), ex);
        }
    }

    private void ensureCanUpdate(User user, PickupRequest pickup, PickupStatus nextStatus, String qrCodeInput)
            throws AppException {
        if (user.getRole() != Role.ADMIN && user.getId() != pickup.getDonorId() && user.getId() != pickup.getNgoId()) {
            throw new AppException("You do not have access to this pickup.");
        }
        PickupStatus current = pickup.getStatus();
        boolean validFlow = switch (nextStatus) {
            case PICKED_UP -> current == PickupStatus.ACCEPTED;
            case DELIVERED -> current == PickupStatus.PICKED_UP;
            case COMPLETED -> current == PickupStatus.DELIVERED;
            case CANCELLED -> current != PickupStatus.COMPLETED;
            default -> false;
        };
        if (!validFlow && user.getRole() != Role.ADMIN) {
            throw new AppException("Invalid status transition from " + current + " to " + nextStatus + ".");
        }
        if (nextStatus == PickupStatus.PICKED_UP) {
            if (user.getRole() != Role.DONOR && user.getRole() != Role.ADMIN) {
                throw new AppException("Donor confirmation is required for handover.");
            }
            if (!QrCodeUtil.matches(qrCodeInput, pickup.getQrCode())) {
                throw new AppException("Verification code does not match this pickup.");
            }
        } else if ((nextStatus == PickupStatus.DELIVERED || nextStatus == PickupStatus.COMPLETED)
                && user.getRole() == Role.DONOR) {
            throw new AppException("NGO or admin users must confirm delivery and completion.");
        }
    }

    private DonationSnapshot lockAvailableDonation(Connection connection, int donationId) throws SQLException, AppException {
        try (PreparedStatement ps = connection.prepareStatement("""
                SELECT id, donor_id, food_name, status, expiry_date
                FROM food_donations
                WHERE id = ?
                FOR UPDATE
                """)) {
            ps.setInt(1, donationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AppException("Donation not found.");
                }
                String status = rs.getString("status");
                if (!"AVAILABLE".equals(status)) {
                    throw new AppException("Donation is no longer available.");
                }
                LocalDateTime expiry = DateTimeUtil.fromTimestamp(rs.getTimestamp("expiry_date"));
                if (expiry != null && expiry.isBefore(LocalDateTime.now())) {
                    throw new AppException("Donation has expired.");
                }
                return new DonationSnapshot(rs.getInt("donor_id"), rs.getString("food_name"));
            }
        }
    }

    private void insertNotification(Connection connection, int userId, String title, String message) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO notifications (user_id, title, message) VALUES (?, ?, ?)")) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setString(3, message);
            ps.executeUpdate();
        }
    }

    private record DonationSnapshot(int donorId, String foodName) {
    }
}
