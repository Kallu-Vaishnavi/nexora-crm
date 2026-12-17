package com.nexora.crm.dao;

import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.GrowthPoint;
import com.nexora.crm.util.DBConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CustomerDAOImpl implements CustomerDAO {

    private static final String SELECT_COLUMNS =
            "SELECT id, customer_code, full_name, email, password_hash, mobile, address, company, segment, status, notes, last_login_at, created_at, updated_at FROM customers";

    @Override
    public List<Customer> findAll(CustomerFilter filter) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append(buildWhereClause(filter, params));
        sql.append(" ORDER BY ").append(resolveOrderBy(filter != null ? filter.getSortBy() : null));

        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRow(rs));
                }
            }
            return customers;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list customers.", e);
        }
    }

    @Override
    public List<Customer> findPaged(CustomerFilter filter, int offset, int limit) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append(buildWhereClause(filter, params));
        sql.append(" ORDER BY ").append(resolveOrderBy(filter != null ? filter.getSortBy() : null));
        sql.append(" LIMIT ? OFFSET ?");
        params.add(Math.max(1, limit));
        params.add(Math.max(0, offset));

        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRow(rs));
                }
            }
            return customers;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch paged customers.", e);
        }
    }

    @Override
    public int countFiltered(CustomerFilter filter) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM customers" + buildWhereClause(filter, params);
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count filtered customers.", e);
        }
    }

    private String buildWhereClause(CustomerFilter filter, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (filter == null) {
            return where.toString();
        }
        if (filter.hasQuery()) {
            where.append(" AND (full_name LIKE ? OR email LIKE ? OR mobile LIKE ? OR customer_code LIKE ? OR company LIKE ?)");
            String pattern = "%" + filter.getQuery() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (filter.hasStatusFilter()) {
            where.append(" AND status = ?");
            params.add(filter.getStatus());
        }
        if (filter.hasSegmentFilter()) {
            where.append(" AND segment = ?");
            params.add(filter.getSegment());
        }
        return where.toString();
    }

    @Override
    public List<Customer> findRecent(int limit) {
        String sql = SELECT_COLUMNS + " ORDER BY created_at DESC, id DESC LIMIT ?";
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRow(rs));
                }
            }
            return customers;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch recent customers.", e);
        }
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = SELECT_COLUMNS + " WHERE id = ?";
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
            throw new DataAccessException("Failed to find customer with id " + id, e);
        }
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        String sql = SELECT_COLUMNS + " WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find customer by email.", e);
        }
    }

    @Override
    public boolean existsByEmail(String email, Integer excludeCustomerId) {
        String sql = excludeCustomerId == null
                ? "SELECT COUNT(*) FROM customers WHERE LOWER(email) = LOWER(?)"
                : "SELECT COUNT(*) FROM customers WHERE LOWER(email) = LOWER(?) AND id <> ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check duplicate customer email.", e);
        }
    }

    @Override
    public boolean existsByMobile(String mobile, Integer excludeCustomerId) {
        String digits = mobile == null ? "" : mobile.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return false;
        }
        String sql = excludeCustomerId == null
                ? "SELECT COUNT(*) FROM customers WHERE REGEXP_REPLACE(mobile, '[^0-9]', '') = ?"
                : "SELECT COUNT(*) FROM customers WHERE REGEXP_REPLACE(mobile, '[^0-9]', '') = ? AND id <> ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, digits);
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check duplicate customer mobile number.", e);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM customers";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count total customers.", e);
        }
    }

    @Override
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM customers WHERE status = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count customers by status.", e);
        }
    }

    @Override
    public int countPortalEnabled() {
        String sql = "SELECT COUNT(*) FROM customers WHERE password_hash IS NOT NULL AND password_hash <> ''";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count portal-enabled customers.", e);
        }
    }

    @Override
    public int countCreatedWithinDays(int days) {
        String sql = "SELECT COUNT(*) FROM customers WHERE created_at >= DATE_SUB(NOW(), INTERVAL ? DAY)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, days));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count recent customers.", e);
        }
    }

    @Override
    public int countCreatedBetweenDays(int olderDaysAgo, int newerDaysAgo) {
        String sql = "SELECT COUNT(*) FROM customers WHERE created_at >= DATE_SUB(NOW(), INTERVAL ? DAY) AND created_at < DATE_SUB(NOW(), INTERVAL ? DAY)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, olderDaysAgo));
            ps.setInt(2, Math.max(0, newerDaysAgo));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count comparison period customers.", e);
        }
    }

    @Override
    public Map<String, Integer> countBySegment() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put(Customer.SEGMENT_STANDARD, 0);
        counts.put(Customer.SEGMENT_SMB, 0);
        counts.put(Customer.SEGMENT_ENTERPRISE, 0);
        counts.put(Customer.SEGMENT_VIP, 0);
        String sql = "SELECT segment, COUNT(*) AS total FROM customers GROUP BY segment";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String seg = rs.getString("segment");
                if (seg != null) {
                    counts.put(seg.toUpperCase(), rs.getInt("total"));
                }
            }
            return counts;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to aggregate segment distribution.", e);
        }
    }

    @Override
    public List<GrowthPoint> getDailyGrowth(int days) {
        int span = Math.max(3, Math.min(30, days));
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(span - 1L);

        Map<LocalDate, Integer> countsByDay = new LinkedHashMap<>();
        for (int i = 0; i < span; i++) {
            countsByDay.put(start.plusDays(i), 0);
        }

        String sql = "SELECT DATE(created_at) AS reg_day, COUNT(*) AS total "
                + "FROM customers WHERE DATE(created_at) >= ? GROUP BY DATE(created_at) ORDER BY reg_day ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("reg_day");
                    if (d != null) {
                        LocalDate ld = d.toLocalDate();
                        if (countsByDay.containsKey(ld)) {
                            countsByDay.put(ld, rs.getInt("total"));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load customer growth series.", e);
        }

        int maxCount = countsByDay.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM");
        List<GrowthPoint> points = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entry : countsByDay.entrySet()) {
            GrowthPoint gp = new GrowthPoint(entry.getKey().format(fmt), entry.getValue());
            int pct = maxCount == 0 ? 6 : Math.max(6, (int) Math.round((entry.getValue() * 100.0) / maxCount));
            if (entry.getValue() == 0) {
                pct = 4;
            }
            gp.setPercentHeight(pct);
            points.add(gp);
        }
        return points;
    }

    @Override
    public int getNextCodeSequence() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1001 FROM customers";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1001;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate customer code sequence.", e);
        }
    }

    @Override
    public Customer insert(Customer customer) {
        String sql = "INSERT INTO customers (customer_code, full_name, email, password_hash, mobile, address, company, segment, status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getCustomerCode());
            ps.setString(2, customer.getFullName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getMobile());
            ps.setString(6, customer.getAddress());
            ps.setString(7, customer.getCompany());
            ps.setString(8, customer.getSegment());
            ps.setString(9, customer.getStatus());
            ps.setString(10, customer.getNotes());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setId(keys.getInt(1));
                }
            }
            return findById(customer.getId()).orElse(customer);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert customer record.", e);
        }
    }

    @Override
    public boolean update(Customer customer) {
        String sql = "UPDATE customers SET full_name = ?, email = ?, mobile = ?, address = ?, company = ?, segment = ?, status = ?, notes = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getMobile());
            ps.setString(4, customer.getAddress());
            ps.setString(5, customer.getCompany());
            ps.setString(6, customer.getSegment());
            ps.setString(7, customer.getStatus());
            ps.setString(8, customer.getNotes());
            ps.setInt(9, customer.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update customer record.", e);
        }
    }

    @Override
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE customers SET status = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update customer status.", e);
        }
    }

    @Override
    public int bulkUpdateStatus(List<Integer> ids, String status) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        String sql = "UPDATE customers SET status = ? WHERE id = ?";
        int totalUpdated = 0;
        try (Connection conn = DBConnectionUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Integer id : ids) {
                    if (id != null && id > 0) {
                        ps.setString(1, status);
                        ps.setInt(2, id);
                        ps.addBatch();
                    }
                }
                int[] counts = ps.executeBatch();
                for (int c : counts) {
                    if (c > 0) {
                        totalUpdated += c;
                    }
                }
                conn.commit();
                return totalUpdated;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to perform bulk status update.", e);
        }
    }

    @Override
    public boolean updatePasswordHash(int id, String passwordHash) {
        String sql = "UPDATE customers SET password_hash = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update customer password.", e);
        }
    }

    @Override
    public void updateLastLogin(int id) {
        String sql = "UPDATE customers SET last_login_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update customer last login timestamp.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete customer record.", e);
        }
    }

    private String resolveOrderBy(String sortBy) {
        if (sortBy == null) {
            return "created_at DESC, id DESC";
        }
        return switch (sortBy) {
            case "oldest" -> "created_at ASC, id ASC";
            case "name_asc" -> "full_name ASC, id ASC";
            case "name_desc" -> "full_name DESC, id DESC";
            case "status" -> "status ASC, full_name ASC";
            default -> "created_at DESC, id DESC";
        };
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getInt("id"));
        customer.setCustomerCode(rs.getString("customer_code"));
        customer.setFullName(rs.getString("full_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPasswordHash(rs.getString("password_hash"));
        customer.setMobile(rs.getString("mobile"));
        customer.setAddress(rs.getString("address"));
        customer.setCompany(rs.getString("company"));
        customer.setSegment(rs.getString("segment"));
        customer.setStatus(rs.getString("status"));
        customer.setNotes(rs.getString("notes"));

        Timestamp lastLogin = rs.getTimestamp("last_login_at");
        if (lastLogin != null) {
            customer.setLastLoginAt(lastLogin.toLocalDateTime());
        }
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            customer.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            customer.setUpdatedAt(updated.toLocalDateTime());
        }
        return customer;
    }
}
