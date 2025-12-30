package com.example.demo.lms.dto;

public class AnalyticsPoint {
    private final String period;
    private final long count;

    public AnalyticsPoint(String period, long count) {
        this.period = period;
        this.count = count;
    }

    public String getPeriod() {
        return period;
    }

    public long getCount() {
        return count;
    }
}
