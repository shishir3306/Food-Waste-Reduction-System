package com.fooddonation.dao;

import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.FoodDonation;
import com.fooddonation.util.AppException;
import com.fooddonation.util.DateTimeUtil;
import com.fooddonation.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DonationDao {
    private static final String BASE_SELECT = """
            SELECT fd.*, donor.organization_name AS donor_name, ngo.organization_name AS accepted_ngo_name
            FROM food_donations fd
            JOIN users donor ON donor.id = fd.donor_id
            LEFT JOIN users ngo ON ngo.id = fd.accepted_by_ngo_id
            """;

    public int create(FoodDonation donation) throws AppException {
        String sql = """
                INSERT INTO food_donations
                (donor_id, food_name, quantity, quantity_value, food_type, preparation_date, expiry_date,
                 pickup_address, handling_instructions, image_path, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, donation.getDonorId());
            bindDonationFields(ps, donation, 2);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException ex) {
            throw new AppException("Could not save donation: " + ex.getMessage(), ex);
        }
    }

    public void update(FoodDonation donation) throws AppException {
        String sql = """
                UPDATE food_donations
                SET food_name = ?, quantity = ?, quantity_value = ?, food_type = ?, preparation_date = ?,
                    expiry_date = ?, pickup_address = ?, handling_instructions = ?, image_path = ?, status = ?
                WHERE id = ? AND donor_id = ?
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            bindDonationFields(ps, donation, 1);
            ps.setInt(11, donation.getId());
            ps.setInt(12, donation.getDonorId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Could not update donation: " + ex.getMessage(), ex);
        }
    }

    public void delete(int donationId, int donorId) throws AppException {
        String sql = "UPDATE food_donations SET status = 'CANCELLED' WHERE id = ? AND donor_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, donationId);
            ps.setInt(2, donorId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Could not delete donation: " + ex.getMessage(), ex);
        }
    }

    public Optional<FoodDonation> findById(int id) throws AppException {
        String sql = BASE_SELECT + " WHERE fd.id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load donation: " + ex.getMessage(), ex);
        }
    }

    public List<FoodDonation> findForDonor(int donorId) throws AppException {
        String sql = BASE_SELECT + " WHERE fd.donor_id = ? ORDER BY fd.created_at DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            return executeDonationList(ps);
        } catch (SQLException ex) {
            throw new AppException("Could not load donations: " + ex.getMessage(), ex);
        }
    }

    public List<FoodDonation> findAll() throws AppException {
        String sql = BASE_SELECT + " ORDER BY fd.created_at DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            return executeDonationList(ps);
        } catch (SQLException ex) {
            throw new AppException("Could not load donations: " + ex.getMessage(), ex);
        }
    }

    public List<FoodDonation> findAvailable(String search, String location, String foodType, Double minQuantity)
            throws AppException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE fd.status = 'AVAILABLE' AND fd.expiry_date > NOW()");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(fd.food_name) LIKE ? OR LOWER(fd.handling_instructions) LIKE ?)");
            String term = "%" + search.toLowerCase() + "%";
            params.add(term);
            params.add(term);
        }
        if (location != null && !location.isBlank()) {
            sql.append(" AND LOWER(fd.pickup_address) LIKE ?");
            params.add("%" + location.toLowerCase() + "%");
        }
        if (foodType != null && !foodType.isBlank() && !"All".equalsIgnoreCase(foodType)) {
            sql.append(" AND fd.food_type = ?");
            params.add(foodType);
        }
        if (minQuantity != null && minQuantity > 0) {
            sql.append(" AND fd.quantity_value >= ?");
            params.add(minQuantity);
        }
        sql.append(" ORDER BY fd.expiry_date ASC");
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            return executeDonationList(ps);
        } catch (SQLException ex) {
            throw new AppException("Could not search donations: " + ex.getMessage(), ex);
        }
    }

    public void updateStatus(int donationId, DonationStatus status) throws AppException {
        String sql = "UPDATE food_donations SET status = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, donationId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Could not update donation status: " + ex.getMessage(), ex);
        }
    }

    public int markExpiredDonations() throws AppException {
        String sql = """
                UPDATE food_donations
                SET status = 'EXPIRED'
                WHERE expiry_date < NOW() AND status IN ('AVAILABLE', 'ACCEPTED')
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Could not mark expired donations: " + ex.getMessage(), ex);
        }
    }

    private void bindDonationFields(PreparedStatement ps, FoodDonation donation, int startIndex) throws SQLException {
        ps.setString(startIndex, donation.getFoodName());
        ps.setString(startIndex + 1, donation.getQuantity());
        ps.setDouble(startIndex + 2, ValidationUtil.quantityAsKgEstimate(donation.getQuantity()));
        ps.setString(startIndex + 3, donation.getFoodType());
        ps.setTimestamp(startIndex + 4, DateTimeUtil.toTimestamp(donation.getPreparationDate()));
        ps.setTimestamp(startIndex + 5, DateTimeUtil.toTimestamp(donation.getExpiryDate()));
        ps.setString(startIndex + 6, donation.getPickupAddress());
        ps.setString(startIndex + 7, donation.getHandlingInstructions());
        ps.setString(startIndex + 8, donation.getImagePath());
        ps.setString(startIndex + 9, donation.getStatus().name());
    }

    private List<FoodDonation> executeDonationList(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<FoodDonation> donations = new ArrayList<>();
            while (rs.next()) {
                donations.add(map(rs));
            }
            return donations;
        }
    }

    private FoodDonation map(ResultSet rs) throws SQLException {
        FoodDonation donation = new FoodDonation();
        donation.setId(rs.getInt("id"));
        donation.setDonorId(rs.getInt("donor_id"));
        donation.setDonorName(rs.getString("donor_name"));
        int ngoId = rs.getInt("accepted_by_ngo_id");
        donation.setAcceptedByNgoId(rs.wasNull() ? null : ngoId);
        donation.setAcceptedNgoName(rs.getString("accepted_ngo_name"));
        donation.setFoodName(rs.getString("food_name"));
        donation.setQuantity(rs.getString("quantity"));
        donation.setFoodType(rs.getString("food_type"));
        donation.setPreparationDate(DateTimeUtil.fromTimestamp(rs.getTimestamp("preparation_date")));
        donation.setExpiryDate(DateTimeUtil.fromTimestamp(rs.getTimestamp("expiry_date")));
        donation.setPickupAddress(rs.getString("pickup_address"));
        donation.setHandlingInstructions(rs.getString("handling_instructions"));
        donation.setImagePath(rs.getString("image_path"));
        donation.setStatus(DonationStatus.valueOf(rs.getString("status")));
        donation.setCreatedAt(DateTimeUtil.fromTimestamp(rs.getTimestamp("created_at")));
        if (donation.isExpired() && donation.getStatus() == DonationStatus.AVAILABLE) {
            donation.setStatus(DonationStatus.EXPIRED);
        }
        return donation;
    }
}
