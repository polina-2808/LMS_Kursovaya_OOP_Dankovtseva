package com.example.demo.lms.service;

import com.example.demo.lms.entity.relational.Course;
import java.util.List;

public interface CourseService {
    List<Course> getAllCourses();
    Course getCourseById(Long id);
    Course saveCourse(Course course);
    void deleteCourse(Long id);
    Course addStudentToCourse(Long courseId, Long studentId);
}