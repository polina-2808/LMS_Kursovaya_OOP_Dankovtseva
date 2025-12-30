package com.example.demo.lms.dto;

public class AgeGroupCount {
    private final String label;
    private final long count;

    public AgeGroupCount(String label, long count) {
        this.label = label;
        this.count = count;
    }

    public String getLabel() {
        return label;
    }

    public long getCount() {
        return count;
    }
}
