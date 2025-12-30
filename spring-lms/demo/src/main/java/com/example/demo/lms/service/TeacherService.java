package com.example.demo.lms.service;

import com.example.demo.lms.entity.relational.Teacher;
import java.util.List;

public interface TeacherService {
    List<Teacher> getAllTeachers();
    Teacher getTeacherById(Long id);
    Teacher saveTeacher(Teacher teacher);
    void deleteTeacher(Long id);
}