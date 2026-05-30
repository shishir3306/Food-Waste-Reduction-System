package com.fooddonation.dao;

import com.fooddonation.model.PickupRequest;
import com.fooddonation.model.PickupStatus;
import com.fooddonation.util.AppException;
import com.fooddonation.util.DateTimeUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PickupDao {
    private static final String BASE_SELECT = """
            SELECT pr.*, fd.food_name, fd.pickup_address,
                   donor.organization_name AS donor_name,
                   ngo.organization_name AS ngo_name
            FROM pickup_requests pr
            JOIN food_donations fd ON fd.id = pr.donation_id
            JOIN users donor ON donor.id = pr.donor_id
            JOIN users ngo ON ngo.id = pr.ngo_id
            """;

    public Optional<PickupRequest> findById(int id) throws AppException {
        String sql = BASE_SELECT + " WHERE pr.id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load pickup: " + ex.getMessage(), ex);
        }
    }

    public List<PickupRequest> findForDonor(int donorId) throws AppException {
        return findWithFilter(" WHERE pr.donor_id = ? ORDER BY pr.scheduled_at DESC", donorId);
    }

    public List<PickupRequest> findForNgo(int ngoId) throws AppException {
        return findWithFilter(" WHERE pr.ngo_id = ? ORDER BY pr.scheduled_at DESC", ngoId);
    }

    public List<PickupRequest> findAll() throws AppException {
        return findWithFilter(" ORDER BY pr.scheduled_at DESC");
    }

    public void updateStatus(int pickupId, PickupStatus status) throws AppException {
        String timestampColumn = switch (status) {
            case PICKED_UP -> ", picked_up_at = NOW()";
            case DELIVERED -> ", delivered_at = NOW()";
            case COMPLETED -> ", completed_at = NOW()";
            default -> "";
        };
        String sql = "UPDATE pickup_requests SET status = ?" + timestampColumn + " WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, pickupId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Could not update pickup: " + ex.getMessage(), ex);
        }
    }

    private List<PickupRequest> findWithFilter(String suffix, Object... params) throws AppException {
        String sql = BASE_SELECT + suffix;
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<PickupRequest> pickups = new ArrayList<>();
                while (rs.next()) {
                    pickups.add(map(rs));
                }
                return pickups;
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load pickups: " + ex.getMessage(), ex);
        }
    }

    private PickupRequest map(ResultSet rs) throws SQLException {
        PickupRequest pickup = new PickupRequest();
        pickup.setId(rs.getInt("id"));
        pickup.setDonationId(rs.getInt("donation_id"));
        pickup.setDonorId(rs.getInt("donor_id"));
        pickup.setNgoId(rs.getInt("ngo_id"));
        pickup.setFoodName(rs.getString("food_name"));
        pickup.setDonorName(rs.getString("donor_name"));
        pickup.setNgoName(rs.getString("ngo_name"));
        pickup.setPickupAddress(rs.getString("pickup_address"));
        pickup.setScheduledAt(DateTimeUtil.fromTimestamp(rs.getTimestamp("scheduled_at")));
        pickup.setStatus(PickupStatus.valueOf(rs.getString("status")));
        pickup.setQrCode(rs.getString("qr_code"));
        pickup.setAcceptedAt(DateTimeUtil.fromTimestamp(rs.getTimestamp("accepted_at")));
        pickup.setPickedUpAt(DateTimeUtil.fromTimestamp(rs.getTimestamp("picked_up_at")));
        pickup.setDeliveredAt(DateTimeUtil.fromTimestamp(rs.getTimestamp("delivered_at")));
        pickup.setCompletedAt(DateTimeUtil.fromTimestamp(rs.getTimestamp("completed_at")));
        return pickup;
    }
}
