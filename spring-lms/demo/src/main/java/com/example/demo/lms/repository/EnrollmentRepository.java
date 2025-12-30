package com.example.demo.lms.repository;

import com.example.demo.lms.entity.relational.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findByCourseId(Long courseId);
    List<Enrollment> findByTeacherId(Long teacherId);
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}
