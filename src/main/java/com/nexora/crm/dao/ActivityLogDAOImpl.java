package com.nexora.crm.dao;

import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.util.DBConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogDAOImpl implements ActivityLogDAO {

    @Override
    public void record(String actorType, String actorName, String action, String description,
                       Integer customerId, Integer adminId) {
        String sql = "INSERT INTO activity_logs (actor_type, actor_name, action, description, customer_id, admin_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, actorType);
            ps.setString(2, actorName);
            ps.setString(3, action);
            ps.setString(4, description);
            if (customerId != null) {
                ps.setInt(5, customerId);
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            if (adminId != null) {
                ps.setInt(6, adminId);
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to write activity log entry.", e);
        }
    }

    @Override
    public List<ActivityLog> findRecent(int limit) {
        String sql = "SELECT id, actor_type, actor_name, action, description, customer_id, admin_id, created_at "
                + "FROM activity_logs ORDER BY created_at DESC, id DESC LIMIT ?";
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
            return logs;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch recent activity logs.", e);
        }
    }

    @Override
    public List<ActivityLog> findByCustomerId(int customerId, int limit) {
        String sql = "SELECT id, actor_type, actor_name, action, description, customer_id, admin_id, created_at "
                + "FROM activity_logs WHERE customer_id = ? ORDER BY created_at DESC, id DESC LIMIT ?";
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
            return logs;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch activity logs for customer.", e);
        }
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getInt("id"));
        log.setActorType(rs.getString("actor_type"));
        log.setActorName(rs.getString("actor_name"));
        log.setAction(rs.getString("action"));
        log.setDescription(rs.getString("description"));

        int cid = rs.getInt("customer_id");
        log.setCustomerId(rs.wasNull() ? null : cid);
        int aid = rs.getInt("admin_id");
        log.setAdminId(rs.wasNull() ? null : aid);

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            log.setCreatedAt(created.toLocalDateTime());
        }
        return log;
    }
}
