package com.nexora.crm.dao;

import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.model.AutomationRun;
import com.nexora.crm.util.DBConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AutomationDAOImpl implements AutomationDAO {

    private static final String SELECT_RULES =
            "SELECT id, rule_key, name, description, trigger_type, condition_expr, action_type, enabled, last_run_at, last_status, created_at, updated_at FROM automation_rules";

    @Override
    public List<AutomationRule> findAllRules() {
        String sql = SELECT_RULES + " ORDER BY id ASC";
        List<AutomationRule> rules = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rules.add(mapRule(rs));
            }
            return rules;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch automation rules.", e);
        }
    }

    @Override
    public List<AutomationRule> findEnabledRulesByTrigger(String triggerType) {
        String sql = SELECT_RULES + " WHERE trigger_type = ? AND enabled = 1 ORDER BY id ASC";
        List<AutomationRule> rules = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, triggerType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rules.add(mapRule(rs));
                }
            }
            return rules;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch automation rules for trigger " + triggerType, e);
        }
    }

    @Override
    public Optional<AutomationRule> findRuleById(int id) {
        String sql = SELECT_RULES + " WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRule(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch automation rule id " + id, e);
        }
    }

    @Override
    public Optional<AutomationRule> findRuleByKey(String ruleKey) {
        String sql = SELECT_RULES + " WHERE rule_key = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ruleKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRule(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch automation rule key " + ruleKey, e);
        }
    }

    @Override
    public boolean updateRuleEnabled(int id, boolean enabled) {
        String sql = "UPDATE automation_rules SET enabled = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enabled ? 1 : 0);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update automation rule state.", e);
        }
    }

    @Override
    public void updateRuleLastRun(int id, String status) {
        String sql = "UPDATE automation_rules SET last_run_at = CURRENT_TIMESTAMP, last_status = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update automation rule execution metadata.", e);
        }
    }

    @Override
    public void recordRun(AutomationRun run) {
        String sql = "INSERT INTO automation_runs (rule_id, rule_name, trigger_type, target_ref, status, summary, error_message) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, run.getRuleId());
            ps.setString(2, run.getRuleName());
            ps.setString(3, run.getTriggerType());
            ps.setString(4, run.getTargetRef());
            ps.setString(5, run.getStatus());
            ps.setString(6, run.getSummary());
            ps.setString(7, run.getErrorMessage());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to record automation execution history.", e);
        }
    }

    @Override
    public List<AutomationRun> findRecentRuns(int limit) {
        String sql = "SELECT id, rule_id, rule_name, trigger_type, target_ref, status, summary, error_message, executed_at "
                + "FROM automation_runs ORDER BY executed_at DESC, id DESC LIMIT ?";
        List<AutomationRun> runs = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    runs.add(mapRun(rs));
                }
            }
            return runs;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch automation execution history.", e);
        }
    }

    private AutomationRule mapRule(ResultSet rs) throws SQLException {
        AutomationRule rule = new AutomationRule();
        rule.setId(rs.getInt("id"));
        rule.setRuleKey(rs.getString("rule_key"));
        rule.setName(rs.getString("name"));
        rule.setDescription(rs.getString("description"));
        rule.setTriggerType(rs.getString("trigger_type"));
        rule.setConditionExpr(rs.getString("condition_expr"));
        rule.setActionType(rs.getString("action_type"));
        rule.setEnabled(rs.getInt("enabled") == 1);
        rule.setLastStatus(rs.getString("last_status"));

        Timestamp lastRun = rs.getTimestamp("last_run_at");
        if (lastRun != null) {
            rule.setLastRunAt(lastRun.toLocalDateTime());
        }
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            rule.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            rule.setUpdatedAt(updated.toLocalDateTime());
        }
        return rule;
    }

    private AutomationRun mapRun(ResultSet rs) throws SQLException {
        AutomationRun run = new AutomationRun();
        run.setId(rs.getInt("id"));
        run.setRuleId(rs.getInt("rule_id"));
        run.setRuleName(rs.getString("rule_name"));
        run.setTriggerType(rs.getString("trigger_type"));
        run.setTargetRef(rs.getString("target_ref"));
        run.setStatus(rs.getString("status"));
        run.setSummary(rs.getString("summary"));
        run.setErrorMessage(rs.getString("error_message"));

        Timestamp executed = rs.getTimestamp("executed_at");
        if (executed != null) {
            run.setExecutedAt(executed.toLocalDateTime());
        }
        return run;
    }
}
