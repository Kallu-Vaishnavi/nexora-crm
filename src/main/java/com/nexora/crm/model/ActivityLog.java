package com.nexora.crm.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Audit and activity timeline record across Admin and Customer portals.
 */
public class ActivityLog implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private int id;
    private String actorType;
    private String actorName;
    private String action;
    private String description;
    private Integer customerId;
    private Integer adminId;
    private LocalDateTime createdAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getActorType() {
        return actorType;
    }

    public void setActorType(String actorType) {
        this.actorType = actorType;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getFormattedCreatedAt() {
        return createdAt == null ? "—" : createdAt.format(DISPLAY_FORMAT);
    }

    public String getActionBadgeText() {
        if (action == null) {
            return "Activity";
        }
        return switch (action) {
            case "CUSTOMER_REGISTERED" -> "Registered";
            case "CUSTOMER_CREATED" -> "Created";
            case "PROFILE_UPDATED" -> "Updated";
            case "STATUS_CHANGED" -> "Status";
            case "PASSWORD_CHANGED" -> "Security";
            case "CUSTOMER_DELETED" -> "Deleted";
            case "CUSTOMER_LOGIN" -> "Sign In";
            default -> "Event";
        };
    }
}
