package com.nexora.crm.model;

/**
 * Represents a single time-bucket data point for the real-data Customer Growth chart.
 */
public class GrowthPoint {

    private final String label;
    private final int count;
    private int percentHeight;

    public GrowthPoint(String label, int count) {
        this.label = label;
        this.count = count;
    }

    public String getLabel() {
        return label;
    }

    public int getCount() {
        return count;
    }

    public int getPercentHeight() {
        return percentHeight;
    }

    public void setPercentHeight(int percentHeight) {
        this.percentHeight = Math.max(0, Math.min(100, percentHeight));
    }
}
