package com.nexora.crm.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregated metrics, growth series, segment counts, and activity feed displayed on the Admin Dashboard.
 */
public class DashboardStats {

    private int totalCustomers;
    private int activeCustomers;
    private int inactiveCustomers;
    private int portalEnabledCustomers;
    private int addedLast7Days;
    private int addedLast30Days;
    private int addedInSelectedRange;
    private int addedInPreviousRange;
    private int growthRangeDays = 7;
    private List<Customer> recentCustomers = Collections.emptyList();
    private List<GrowthPoint> growthPoints = Collections.emptyList();
    private List<ActivityLog> recentActivities = Collections.emptyList();
    private Map<String, Integer> segmentCounts = new LinkedHashMap<>();

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public int getActiveCustomers() {
        return activeCustomers;
    }

    public void setActiveCustomers(int activeCustomers) {
        this.activeCustomers = activeCustomers;
    }

    public int getInactiveCustomers() {
        return inactiveCustomers;
    }

    public void setInactiveCustomers(int inactiveCustomers) {
        this.inactiveCustomers = inactiveCustomers;
    }

    public int getPortalEnabledCustomers() {
        return portalEnabledCustomers;
    }

    public void setPortalEnabledCustomers(int portalEnabledCustomers) {
        this.portalEnabledCustomers = portalEnabledCustomers;
    }

    public int getAddedLast7Days() {
        return addedLast7Days;
    }

    public void setAddedLast7Days(int addedLast7Days) {
        this.addedLast7Days = addedLast7Days;
    }

    public int getAddedLast30Days() {
        return addedLast30Days;
    }

    public void setAddedLast30Days(int addedLast30Days) {
        this.addedLast30Days = addedLast30Days;
    }

    public List<Customer> getRecentCustomers() {
        return recentCustomers;
    }

    public void setRecentCustomers(List<Customer> recentCustomers) {
        this.recentCustomers = recentCustomers == null ? Collections.emptyList() : recentCustomers;
    }

    public List<GrowthPoint> getGrowthPoints() {
        return growthPoints;
    }

    public void setGrowthPoints(List<GrowthPoint> growthPoints) {
        this.growthPoints = growthPoints == null ? Collections.emptyList() : growthPoints;
    }

    public List<ActivityLog> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<ActivityLog> recentActivities) {
        this.recentActivities = recentActivities == null ? Collections.emptyList() : recentActivities;
    }

    public int getActivePercentage() {
        if (totalCustomers <= 0) {
            return 0;
        }
        return (int) Math.round((activeCustomers * 100.0) / totalCustomers);
    }

    public int getInactivePercentage() {
        if (totalCustomers <= 0) {
            return 0;
        }
        return 100 - getActivePercentage();
    }

    public int getPortalPercentage() {
        if (totalCustomers <= 0) {
            return 0;
        }
        return (int) Math.round((portalEnabledCustomers * 100.0) / totalCustomers);
    }

    public int getAddedInSelectedRange() {
        return addedInSelectedRange;
    }

    public void setAddedInSelectedRange(int addedInSelectedRange) {
        this.addedInSelectedRange = addedInSelectedRange;
    }

    public int getAddedInPreviousRange() {
        return addedInPreviousRange;
    }

    public void setAddedInPreviousRange(int addedInPreviousRange) {
        this.addedInPreviousRange = addedInPreviousRange;
    }

    public int getGrowthRangeDays() {
        return growthRangeDays;
    }

    public void setGrowthRangeDays(int growthRangeDays) {
        this.growthRangeDays = growthRangeDays;
    }

    public Map<String, Integer> getSegmentCounts() {
        return segmentCounts;
    }

    public void setSegmentCounts(Map<String, Integer> segmentCounts) {
        this.segmentCounts = segmentCounts == null ? new LinkedHashMap<>() : segmentCounts;
    }

    public int getGrowthDeltaPercent() {
        if (addedInPreviousRange <= 0) {
            return addedInSelectedRange > 0 ? 100 : 0;
        }
        return (int) Math.round(((addedInSelectedRange - addedInPreviousRange) * 100.0) / addedInPreviousRange);
    }
}
