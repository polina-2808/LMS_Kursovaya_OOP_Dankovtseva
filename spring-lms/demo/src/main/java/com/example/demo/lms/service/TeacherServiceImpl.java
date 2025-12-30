package com.example.demo.lms.service;

import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Teacher;
import com.example.demo.lms.repository.CourseRepository;
import com.example.demo.lms.repository.EnrollmentRepository;
import com.example.demo.lms.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {
    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Override
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @Override
    public Teacher getTeacherById(Long id) {
        return teacherRepository.findById(id).orElse(null);
    }

    @Override
    public Teacher saveTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        if (id == null) {
            return;
        }
        List<Course> courses = courseRepository.findByTeacherId(id);
        if (!courses.isEmpty()) {
            for (Course course : courses) {
                course.setTeacher(null);
            }
            courseRepository.saveAll(courses);
        }
        List<Enrollment> enrollments = enrollmentRepository.findByTeacherId(id);
        if (!enrollments.isEmpty()) {
            for (Enrollment enrollment : enrollments) {
                enrollment.setTeacher(null);
            }
            enrollmentRepository.saveAll(enrollments);
        }
        teacherRepository.deleteById(id);
    }
}
