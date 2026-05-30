package com.fooddonation.dao;

import com.fooddonation.model.DashboardStats;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {
    public DashboardStats getStats(User user) throws AppException {
        DashboardStats stats = new DashboardStats();
        stats.setTotalUsers(user.getRole() == Role.ADMIN ? intScalar("SELECT COUNT(*) FROM users") : 1);
        stats.setActiveNgos(intScalar("SELECT COUNT(*) FROM users WHERE role = 'NGO' AND approved = TRUE AND active = TRUE"));
        stats.setTotalDonations(intScalar(donationScopedSql("SELECT COUNT(*) FROM food_donations fd", user), user));
        stats.setActiveDonations(intScalar(donationScopedSql(
                "SELECT COUNT(*) FROM food_donations fd WHERE fd.status = 'AVAILABLE' AND fd.expiry_date > NOW()", user), user));
        stats.setExpiredDonations(intScalar(donationScopedSql(
                "SELECT COUNT(*) FROM food_donations fd WHERE fd.status = 'EXPIRED' OR fd.expiry_date < NOW()", user), user));
        stats.setFoodRescuedKg(doubleScalar(donationScopedSql(
                "SELECT COALESCE(SUM(fd.quantity_value), 0) FROM food_donations fd WHERE fd.status = 'COMPLETED'", user), user));
        stats.setCompletedPickups(intScalar(pickupScopedSql(
                "SELECT COUNT(*) FROM pickup_requests pr WHERE pr.status = 'COMPLETED'", user), user));
        stats.setPendingPickups(intScalar(pickupScopedSql(
                "SELECT COUNT(*) FROM pickup_requests pr WHERE pr.status IN ('PENDING', 'ACCEPTED', 'PICKED_UP', 'DELIVERED')", user), user));
        int totalPickups = intScalar(pickupScopedSql("SELECT COUNT(*) FROM pickup_requests pr", user), user);
        stats.setPickupSuccessRate(totalPickups == 0 ? 0 : (stats.getCompletedPickups() * 100.0 / totalPickups));
        return stats;
    }

    public List<String[]> monthlyAnalytics(User user) throws AppException {
        String sql = donationScopedSql("""
                SELECT DATE_FORMAT(fd.created_at, '%Y-%m') AS month_key,
                       COUNT(*) AS total_donations,
                       COALESCE(SUM(fd.quantity_value), 0) AS quantity_saved,
                       SUM(CASE WHEN fd.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed
                FROM food_donations fd
                GROUP BY month_key
                ORDER BY month_key DESC
                LIMIT 12
                """, user);
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            bindScope(ps, user);
            try (ResultSet rs = ps.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                rows.add(new String[]{"Month", "Donations", "Food saved kg", "Completed pickups"});
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("month_key"),
                            String.valueOf(rs.getInt("total_donations")),
                            String.format("%.2f", rs.getDouble("quantity_saved")),
                            String.valueOf(rs.getInt("completed"))
                    });
                }
                return rows;
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load monthly analytics: " + ex.getMessage(), ex);
        }
    }

    public List<String[]> donationReport(User user) throws AppException {
        String sql = donationScopedSql("""
                SELECT fd.id, fd.food_name, fd.quantity, fd.food_type, fd.status, fd.expiry_date,
                       donor.organization_name AS donor_name,
                       ngo.organization_name AS ngo_name
                FROM food_donations fd
                JOIN users donor ON donor.id = fd.donor_id
                LEFT JOIN users ngo ON ngo.id = fd.accepted_by_ngo_id
                ORDER BY fd.created_at DESC
                LIMIT 500
                """, user);
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            bindScope(ps, user);
            try (ResultSet rs = ps.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                rows.add(new String[]{"ID", "Food", "Quantity", "Type", "Status", "Expiry", "Donor", "NGO"});
                while (rs.next()) {
                    rows.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("food_name"),
                            rs.getString("quantity"),
                            rs.getString("food_type"),
                            rs.getString("status"),
                            String.valueOf(rs.getTimestamp("expiry_date")),
                            rs.getString("donor_name"),
                            rs.getString("ngo_name") == null ? "" : rs.getString("ngo_name")
                    });
                }
                return rows;
            }
        } catch (SQLException ex) {
            throw new AppException("Could not build donation report: " + ex.getMessage(), ex);
        }
    }

    private int intScalar(String sql, User user) throws AppException {
        return (int) doubleScalar(sql, user);
    }

    private int intScalar(String sql) throws AppException {
        return intScalar(sql, null);
    }

    private double doubleScalar(String sql, User user) throws AppException {
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            bindScope(ps, user);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load statistics: " + ex.getMessage(), ex);
        }
    }

    private String donationScopedSql(String sql, User user) {
        if (user == null || user.getRole() == Role.ADMIN) {
            return sql;
        }
        String clause = user.getRole() == Role.DONOR ? "fd.donor_id = ?" : "fd.accepted_by_ngo_id = ?";
        return addScope(sql, clause);
    }

    private String pickupScopedSql(String sql, User user) {
        if (user == null || user.getRole() == Role.ADMIN) {
            return sql;
        }
        String clause = user.getRole() == Role.DONOR ? "pr.donor_id = ?" : "pr.ngo_id = ?";
        return addScope(sql, clause);
    }

    private String addScope(String sql, String clause) {
        String upper = sql.toUpperCase();
        int groupIndex = upper.indexOf(" GROUP BY ");
        int orderIndex = upper.indexOf(" ORDER BY ");
        int limitIndex = upper.indexOf(" LIMIT ");
        int insertAt = sql.length();
        if (groupIndex >= 0) {
            insertAt = groupIndex;
        } else if (orderIndex >= 0) {
            insertAt = orderIndex;
        } else if (limitIndex >= 0) {
            insertAt = limitIndex;
        }
        String before = sql.substring(0, insertAt);
        String after = sql.substring(insertAt);
        String glue = before.toUpperCase().contains(" WHERE ") ? " AND " : " WHERE ";
        return before + glue + clause + after;
    }

    private void bindScope(PreparedStatement ps, User user) throws SQLException {
        if (user != null && user.getRole() != Role.ADMIN) {
            ps.setInt(1, user.getId());
        }
    }
}
