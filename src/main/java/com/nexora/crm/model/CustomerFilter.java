package com.nexora.crm.model;

/**
 * Encapsulates search, status filtering, and sorting parameters for customer queries.
 */
public class CustomerFilter {

    private String query;
    private String status;
    private String segment;
    private String sortBy;

    public CustomerFilter() {
        this.status = "ALL";
        this.segment = "ALL";
        this.sortBy = "newest";
    }

    public CustomerFilter(String query, String status, String sortBy) {
        this(query, status, "ALL", sortBy);
    }

    public CustomerFilter(String query, String status, String segment, String sortBy) {
        this.query = query == null ? "" : query.trim();
        this.status = normalizeFilterStatus(status);
        this.segment = normalizeFilterSegment(segment);
        this.sortBy = normalizeSortBy(sortBy);
    }

    private String normalizeFilterSegment(String raw) {
        if ("ENTERPRISE".equalsIgnoreCase(raw)) {
            return "ENTERPRISE";
        }
        if ("VIP".equalsIgnoreCase(raw)) {
            return "VIP";
        }
        if ("SMB".equalsIgnoreCase(raw)) {
            return "SMB";
        }
        if ("STANDARD".equalsIgnoreCase(raw)) {
            return "STANDARD";
        }
        return "ALL";
    }

    private String normalizeFilterStatus(String raw) {
        if ("ACTIVE".equalsIgnoreCase(raw)) {
            return "ACTIVE";
        }
        if ("INACTIVE".equalsIgnoreCase(raw)) {
            return "INACTIVE";
        }
        return "ALL";
    }

    private String normalizeSortBy(String raw) {
        if (raw == null) {
            return "newest";
        }
        return switch (raw.trim().toLowerCase()) {
            case "oldest", "name_asc", "name_desc", "status" -> raw.trim().toLowerCase();
            default -> "newest";
        };
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query == null ? "" : query.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = normalizeFilterStatus(status);
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = normalizeSortBy(sortBy);
    }

    public boolean hasQuery() {
        return query != null && !query.isEmpty();
    }

    public boolean hasStatusFilter() {
        return "ACTIVE".equals(status) || "INACTIVE".equals(status);
    }

    public String getSegment() {
        return segment;
    }

    public void setSegment(String segment) {
        this.segment = normalizeFilterSegment(segment);
    }

    public boolean hasSegmentFilter() {
        return !"ALL".equals(segment) && segment != null;
    }
}
