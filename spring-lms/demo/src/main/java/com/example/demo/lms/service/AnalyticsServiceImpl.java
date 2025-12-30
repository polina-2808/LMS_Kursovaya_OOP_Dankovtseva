package com.example.demo.lms.service;

import com.example.demo.lms.dto.AgeGroupCount;
import com.example.demo.lms.dto.AnalyticsPoint;
import com.example.demo.lms.dto.AnalyticsReport;
import com.example.demo.lms.dto.CourseAverage;
import com.example.demo.lms.dto.ForecastPoint;
import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.repository.CourseRepository;
import com.example.demo.lms.repository.EnrollmentRepository;
import com.example.demo.lms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {
    private static final int FORECAST_MONTHS = 6;
    private static final DateTimeFormatter PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Autowired
    public AnalyticsServiceImpl(StudentRepository studentRepository,
                                CourseRepository courseRepository,
                                EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public AnalyticsReport buildEnrollmentForecastReport() {
        List<Student> students = studentRepository.findAll();
        List<Course> courses = courseRepository.findAll();
        List<Enrollment> enrollments = enrollmentRepository.findAll();
        Map<YearMonth, Long> monthlyCounts = enrollments.stream()
                .map(Enrollment::getRegistrationDate)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(YearMonth::from, Collectors.counting()));

        List<AnalyticsPoint> history = new ArrayList<>();
        YearMonth startMonth = null;
        YearMonth endMonth = null;
        if (!monthlyCounts.isEmpty()) {
            startMonth = monthlyCounts.keySet().stream()
                    .min(Comparator.naturalOrder())
                    .orElse(null);
            endMonth = monthlyCounts.keySet().stream()
                    .max(Comparator.naturalOrder())
                    .orElse(null);
            for (YearMonth current = startMonth; !current.isAfter(endMonth); current = current.plusMonths(1)) {
                long count = monthlyCounts.getOrDefault(current, 0L);
                history.add(new AnalyticsPoint(current.format(PERIOD_FORMATTER), count));
            }
        }

        RegressionMetrics metrics = calculateRegression(history);
        List<ForecastPoint> forecast = new ArrayList<>();
        if (metrics.available) {
            YearMonth forecastStart = endMonth != null ? endMonth.plusMonths(1) : YearMonth.now();
            int historySize = history.size();
            for (int i = 0; i < FORECAST_MONTHS; i++) {
                int x = historySize + i;
                double predicted = metrics.slope * x + metrics.intercept;
                if (predicted < 0) {
                    predicted = 0;
                }
                YearMonth forecastMonth = forecastStart.plusMonths(i);
                forecast.add(new ForecastPoint(forecastMonth.format(PERIOD_FORMATTER), predicted));
            }
        }

        AnalyticsReport report = new AnalyticsReport();
        report.setHistory(history);
        report.setForecast(forecast);
        report.setTotalStudents(students.size());
        report.setTotalCourses(courses.size());
        report.setMonthsObserved(history.size());
        report.setForecastMonths(FORECAST_MONTHS);
        report.setRegressionAvailable(metrics.available);
        report.setSlope(metrics.slope);
        report.setIntercept(metrics.intercept);
        report.setR2(metrics.r2);
        report.setAverageMonthly(metrics.average);
        report.setTrendLabel(buildTrendLabel(metrics.slope, metrics.available));
        report.setAgeGroups(buildAgeGroups(students));
        report.setCourseAverages(buildCourseAverages(courses, enrollments));
        return report;
    }

    private RegressionMetrics calculateRegression(List<AnalyticsPoint> history) {
        int n = history.size();
        if (n == 0) {
            return new RegressionMetrics(false, 0.0, 0.0, 0.0, 0.0);
        }

        double sumY = 0.0;
        for (AnalyticsPoint point : history) {
            sumY += point.getCount();
        }
        double average = sumY / n;
        if (n < 2) {
            return new RegressionMetrics(false, 0.0, average, 0.0, average);
        }

        double sumX = 0.0;
        double sumXX = 0.0;
        double sumXY = 0.0;
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = history.get(i).getCount();
            sumX += x;
            sumXX += x * x;
            sumXY += x * y;
        }

        double denominator = n * sumXX - sumX * sumX;
        double slope = denominator == 0 ? 0.0 : (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        double ssTot = 0.0;
        double ssRes = 0.0;
        for (int i = 0; i < n; i++) {
            double y = history.get(i).getCount();
            double yHat = slope * i + intercept;
            ssTot += (y - average) * (y - average);
            ssRes += (y - yHat) * (y - yHat);
        }
        double r2 = ssTot == 0 ? 0.0 : 1.0 - (ssRes / ssTot);
        if (Double.isNaN(r2) || Double.isInfinite(r2)) {
            r2 = 0.0;
        }
        r2 = Math.max(0.0, Math.min(1.0, r2));

        return new RegressionMetrics(true, slope, intercept, r2, average);
    }

    private String buildTrendLabel(double slope, boolean available) {
        if (!available) {
            return "Not enough data";
        }
        double threshold = 0.1;
        if (slope > threshold) {
            return "Upward";
        }
        if (slope < -threshold) {
            return "Downward";
        }
        return "Stable";
    }

    private List<AgeGroupCount> buildAgeGroups(List<Student> students) {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("До 18", 0L);
        counts.put("18-20", 0L);
        counts.put("21-25", 0L);
        counts.put("26-30", 0L);
        counts.put("31+", 0L);
        counts.put("Не указан", 0L);

        LocalDate today = LocalDate.now();
        for (Student student : students) {
            String group = resolveAgeGroup(student.getDateOfBirth(), today);
            counts.put(group, counts.getOrDefault(group, 0L) + 1);
        }

        return counts.entrySet().stream()
                .map(entry -> new AgeGroupCount(entry.getKey(), entry.getValue()))
                .toList();
    }

    private String resolveAgeGroup(LocalDate dateOfBirth, LocalDate today) {
        if (dateOfBirth == null) {
            return "Не указан";
        }
        int age = Period.between(dateOfBirth, today).getYears();
        if (age < 18) {
            return "До 18";
        }
        if (age <= 20) {
            return "18-20";
        }
        if (age <= 25) {
            return "21-25";
        }
        if (age <= 30) {
            return "26-30";
        }
        return "31+";
    }

    private List<CourseAverage> buildCourseAverages(List<Course> courses, List<Enrollment> enrollments) {
        Map<Long, IntSummaryStatistics> statsByCourse = new HashMap<>();
        for (Enrollment enrollment : enrollments) {
            Course course = enrollment.getCourse();
            if (course == null || course.getId() == null) {
                continue;
            }
            Integer gradeValue = parseGradeValue(enrollment.getGrade());
            if (gradeValue == null) {
                continue;
            }
            statsByCourse.computeIfAbsent(course.getId(), key -> new IntSummaryStatistics())
                    .accept(gradeValue);
        }

        return courses.stream()
                .map(course -> {
                    IntSummaryStatistics stats = statsByCourse.get(course.getId());
                    if (stats == null || stats.getCount() == 0) {
                        return new CourseAverage(course.getCourseName(), null, 0);
                    }
                    return new CourseAverage(course.getCourseName(), stats.getAverage(), stats.getCount());
                })
                .toList();
    }

    private Integer parseGradeValue(String grade) {
        if (grade == null) {
            return null;
        }
        String normalized = grade.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.contains("не оцен")) {
            return null;
        }
        if (normalized.contains("не сдан")) {
            return 2;
        }
        for (char ch : normalized.toCharArray()) {
            if (Character.isDigit(ch)) {
                int value = ch - '0';
                if (value >= 2 && value <= 5) {
                    return value;
                }
            }
        }
        return null;
    }

    private static class RegressionMetrics {
        private final boolean available;
        private final double slope;
        private final double intercept;
        private final double r2;
        private final double average;

        private RegressionMetrics(boolean available, double slope, double intercept, double r2, double average) {
            this.available = available;
            this.slope = slope;
            this.intercept = intercept;
            this.r2 = r2;
            this.average = average;
        }
    }
}
