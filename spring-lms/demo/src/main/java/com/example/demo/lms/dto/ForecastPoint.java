package com.example.demo.lms.dto;

public class ForecastPoint {
    private final String period;
    private final double predicted;
    private final long predictedRounded;

    public ForecastPoint(String period, double predicted) {
        this.period = period;
        this.predicted = predicted;
        this.predictedRounded = Math.round(predicted);
    }

    public String getPeriod() {
        return period;
    }

    public double getPredicted() {
        return predicted;
    }

    public long getPredictedRounded() {
        return predictedRounded;
    }
}
