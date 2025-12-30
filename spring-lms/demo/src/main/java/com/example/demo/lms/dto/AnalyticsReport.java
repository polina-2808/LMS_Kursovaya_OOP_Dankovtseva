package com.example.demo.lms.dto;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsReport {
    private List<AnalyticsPoint> history = new ArrayList<>();
    private List<ForecastPoint> forecast = new ArrayList<>();
    private long totalStudents;
    private long totalCourses;
    private int monthsObserved;
    private int forecastMonths;
    private boolean regressionAvailable;
    private double slope;
    private double intercept;
    private double r2;
    private double averageMonthly;
    private String trendLabel;
    private List<AgeGroupCount> ageGroups = new ArrayList<>();
    private List<CourseAverage> courseAverages = new ArrayList<>();

    public List<AnalyticsPoint> getHistory() {
        return history;
    }

    public void setHistory(List<AnalyticsPoint> history) {
        this.history = history;
    }

    public List<ForecastPoint> getForecast() {
        return forecast;
    }

    public void setForecast(List<ForecastPoint> forecast) {
        this.forecast = forecast;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public int getMonthsObserved() {
        return monthsObserved;
    }

    public void setMonthsObserved(int monthsObserved) {
        this.monthsObserved = monthsObserved;
    }

    public int getForecastMonths() {
        return forecastMonths;
    }

    public void setForecastMonths(int forecastMonths) {
        this.forecastMonths = forecastMonths;
    }

    public boolean isRegressionAvailable() {
        return regressionAvailable;
    }

    public void setRegressionAvailable(boolean regressionAvailable) {
        this.regressionAvailable = regressionAvailable;
    }

    public double getSlope() {
        return slope;
    }

    public void setSlope(double slope) {
        this.slope = slope;
    }

    public double getIntercept() {
        return intercept;
    }

    public void setIntercept(double intercept) {
        this.intercept = intercept;
    }

    public double getR2() {
        return r2;
    }

    public void setR2(double r2) {
        this.r2 = r2;
    }

    public double getAverageMonthly() {
        return averageMonthly;
    }

    public void setAverageMonthly(double averageMonthly) {
        this.averageMonthly = averageMonthly;
    }

    public String getTrendLabel() {
        return trendLabel;
    }

    public void setTrendLabel(String trendLabel) {
        this.trendLabel = trendLabel;
    }

    public List<AgeGroupCount> getAgeGroups() {
        return ageGroups;
    }

    public void setAgeGroups(List<AgeGroupCount> ageGroups) {
        this.ageGroups = ageGroups;
    }

    public List<CourseAverage> getCourseAverages() {
        return courseAverages;
    }

    public void setCourseAverages(List<CourseAverage> courseAverages) {
        this.courseAverages = courseAverages;
    }
}
