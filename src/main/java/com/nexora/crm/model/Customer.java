package com.nexora.crm.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a customer record managed in NEXORA CRM.
 */
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String SEGMENT_STANDARD = "STANDARD";
    public static final String SEGMENT_SMB = "SMB";
    public static final String SEGMENT_ENTERPRISE = "ENTERPRISE";
    public static final String SEGMENT_VIP = "VIP";

    private int id;
    private String customerCode;
    private String fullName;
    private String email;
    private String passwordHash;
    private String mobile;
    private String address;
    private String company;
    private String segment;
    private String status;
    private String notes;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Customer() {
        this.status = STATUS_ACTIVE;
        this.segment = SEGMENT_STANDARD;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getSegment() {
        return segment == null || segment.isBlank() ? SEGMENT_STANDARD : segment;
    }

    public void setSegment(String segment) {
        this.segment = segment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActiveStatus() {
        return STATUS_ACTIVE.equalsIgnoreCase(status);
    }

    public boolean isPortalEnabled() {
        return passwordHash != null && !passwordHash.isBlank();
    }

    public String getFormattedLastLogin() {
        return lastLoginAt == null ? "Never signed in" : lastLoginAt.format(DATETIME_FORMAT);
    }

    public String getInitials() {
        if (fullName == null || fullName.isBlank()) {
            return "NX";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public String getFormattedCreatedDate() {
        return createdAt == null ? "—" : createdAt.format(DATE_FORMAT);
    }

    public String getFormattedCreatedAt() {
        return createdAt == null ? "—" : createdAt.format(DATETIME_FORMAT);
    }

    public String getFormattedUpdatedAt() {
        return updatedAt == null ? "—" : updatedAt.format(DATETIME_FORMAT);
    }
}
