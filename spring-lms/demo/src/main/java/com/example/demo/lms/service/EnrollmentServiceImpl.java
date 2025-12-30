package com.example.demo.lms.service;

import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.repository.CourseRepository;
import com.example.demo.lms.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Override
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id).orElse(null);
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudentId(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourseId(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    @Override
    public boolean isStudentEnrolledInCourse(Long studentId, Long courseId) {
        if (studentId == null || courseId == null) {
            return false;
        }
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    @Override
    public Enrollment saveEnrollment(Enrollment enrollment) {
        Course course = null;
        if (enrollment.getCourse() != null && enrollment.getCourse().getId() != null) {
            course = courseRepository.findById(enrollment.getCourse().getId()).orElse(null);
        }
        enrollment.setCourse(course);
        enrollment.setTeacher(course != null ? course.getTeacher() : null);
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public void deleteEnrollment(Long id) {
        enrollmentRepository.deleteById(id);
    }
}
