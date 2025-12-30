package com.example.demo.lms.dto;

public class CourseAverage {
    private final String courseName;
    private final Double averageGrade;
    private final long gradedCount;

    public CourseAverage(String courseName, Double averageGrade, long gradedCount) {
        this.courseName = courseName;
        this.averageGrade = averageGrade;
        this.gradedCount = gradedCount;
    }

    public String getCourseName() {
        return courseName;
    }

    public Double getAverageGrade() {
        return averageGrade;
    }

    public long getGradedCount() {
        return gradedCount;
    }
}
