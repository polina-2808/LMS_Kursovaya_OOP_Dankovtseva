package com.example.demo.lms.service;

import com.example.demo.lms.entity.relational.Enrollment;
import java.util.List;

public interface EnrollmentService {
    List<Enrollment> getAllEnrollments();
    Enrollment getEnrollmentById(Long id);
    List<Enrollment> getEnrollmentsByStudentId(Long studentId);
    List<Enrollment> getEnrollmentsByCourseId(Long courseId);
    boolean isStudentEnrolledInCourse(Long studentId, Long courseId);
    Enrollment saveEnrollment(Enrollment enrollment);
    void deleteEnrollment(Long id);
}
