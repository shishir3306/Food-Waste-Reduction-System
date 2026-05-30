package com.fooddonation.dao;

import com.fooddonation.model.RegistrationRequest;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;
import com.fooddonation.util.DateTimeUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {
    public int createUser(User user, RegistrationRequest request) throws AppException {
        String sql = """
                INSERT INTO users (organization_name, contact_person, email, phone, address, password_hash, role, approved, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getOrganizationName());
                ps.setString(2, user.getContactPerson());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getPhone());
                ps.setString(5, user.getAddress());
                ps.setString(6, user.getPasswordHash());
                ps.setString(7, user.getRole().name());
                ps.setBoolean(8, user.isApproved());
                ps.setBoolean(9, user.isActive());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No user id returned.");
                    }
                    int userId = keys.getInt(1);
                    insertRoleProfile(connection, userId, request);
                    connection.commit();
                    return userId;
                }
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new AppException("Could not create user: " + ex.getMessage(), ex);
        }
    }

    public Optional<User> findByEmail(String email) throws AppException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load user: " + ex.getMessage(), ex);
        }
    }

    public Optional<User> findById(int id) throws AppException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new AppException("Could not load user: " + ex.getMessage(), ex);
        }
    }

    public List<User> findAll() throws AppException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(mapUser(rs));
            }
            return users;
        } catch (SQLException ex) {
            throw new AppException("Could not load users: " + ex.getMessage(), ex);
        }
    }

    public void updateApproval(int userId, boolean approved) throws AppException {
        updateFlag("approved", userId, approved);
    }

    public void updateActive(int userId, boolean active) throws AppException {
        updateFlag("active", userId, active);
    }

    public void updatePassword(String email, String hash) throws AppException {
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, email);
            if (ps.executeUpdate() == 0) {
                throw new AppException("No account exists for that email address.");
            }
        } catch (SQLException ex) {
            throw new AppException("Could not update password: " + ex.getMessage(), ex);
        }
    }

    private void updateFlag(String column, int userId, boolean value) throws AppException {
        String sql = "UPDATE users SET " + column + " = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBoolean(1, value);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Could not update user: " + ex.getMessage(), ex);
        }
    }

    private void insertRoleProfile(Connection connection, int userId, RegistrationRequest request) throws SQLException {
        if (request.getRole() == Role.DONOR) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO donors (user_id, donor_type, license_number) VALUES (?, ?, ?)")) {
                ps.setInt(1, userId);
                ps.setString(2, request.getOrganizationType());
                ps.setString(3, request.getLicenseOrRegistrationNumber());
                ps.executeUpdate();
            }
        } else if (request.getRole() == Role.NGO) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO ngos (user_id, registration_number, service_area, capacity_per_day) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, userId);
                ps.setString(2, request.getLicenseOrRegistrationNumber());
                ps.setString(3, request.getServiceArea());
                ps.setInt(4, request.getCapacityPerDay());
                ps.executeUpdate();
            }
        } else if (request.getRole() == Role.ADMIN) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO admin (user_id, designation) VALUES (?, ?)")) {
                ps.setInt(1, userId);
                ps.setString(2, request.getOrganizationType());
                ps.executeUpdate();
            }
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setOrganizationName(rs.getString("organization_name"));
        user.setContactPerson(rs.getString("contact_person"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(Role.from(rs.getString("role")));
        user.setApproved(rs.getBoolean("approved"));
        user.setActive(rs.getBoolean("active"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        user.setCreatedAt(DateTimeUtil.fromTimestamp(createdAt));
        return user;
    }
}
