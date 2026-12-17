package com.nexora.crm.dao;

import com.nexora.crm.model.AdminUser;
import com.nexora.crm.util.DBConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class AdminUserDAOImpl implements AdminUserDAO {

    private static final String BASE_SELECT =
            "SELECT id, username, full_name, email, password_hash, role, active, last_login_at, created_at, updated_at FROM admins";

    @Override
    public Optional<AdminUser> findByUsername(String username) {
        String sql = BASE_SELECT + " WHERE username = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch admin user by username.", e);
        }
    }

    @Override
    public Optional<AdminUser> findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch admin user by id.", e);
        }
    }

    @Override
    public boolean existsByEmail(String email, int excludeAdminId) {
        String sql = "SELECT COUNT(*) FROM admins WHERE LOWER(email) = LOWER(?) AND id <> ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeAdminId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check duplicate admin email.", e);
        }
    }

    @Override
    public void updateProfile(int adminId, String fullName, String email) {
        String sql = "UPDATE admins SET full_name = ?, email = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setInt(3, adminId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update admin profile.", e);
        }
    }

    @Override
    public void updateLastLogin(int adminId) {
        String sql = "UPDATE admins SET last_login_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update admin last login timestamp.", e);
        }
    }

    @Override
    public void updatePasswordHash(int adminId, String newPasswordHash) {
        String sql = "UPDATE admins SET password_hash = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, adminId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update admin password.", e);
        }
    }

    private AdminUser mapRow(ResultSet rs) throws SQLException {
        AdminUser admin = new AdminUser();
        admin.setId(rs.getInt("id"));
        admin.setUsername(rs.getString("username"));
        admin.setFullName(rs.getString("full_name"));
        admin.setEmail(rs.getString("email"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setRole(rs.getString("role"));
        admin.setActive(rs.getBoolean("active"));

        Timestamp lastLogin = rs.getTimestamp("last_login_at");
        if (lastLogin != null) {
            admin.setLastLoginAt(lastLogin.toLocalDateTime());
        }
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            admin.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            admin.setUpdatedAt(updated.toLocalDateTime());
        }
        return admin;
    }
}
