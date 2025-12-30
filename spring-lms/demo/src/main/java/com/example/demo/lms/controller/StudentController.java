package com.example.demo.lms.controller;

import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.service.EnrollmentService;
import com.example.demo.lms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// REST контроллер для работы со студентами
@RestController
@RequestMapping("/api/students")//все начин с апи студентс
public class StudentController {
    @Autowired
    private StudentService studentService;

    @Autowired
    private EnrollmentService enrollmentService;
    // Получение списка всех студентов
    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }
    // Получение студента по ID
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }
    // Создание нового студента
    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return studentService.saveStudent(student);
    }
    // Обновление существующего студента
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student student) {
        student.setId(id);
        return studentService.saveStudent(student);
    }
    // Удаление студента по ID
    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }
    // Удаление студента с курса
    @PutMapping("/{studentId}/remove-course")// PUT /api/students/1/remove-course - удалит студента с ID=1 с курса
    public Student removeStudentFromCourse(@PathVariable Long studentId) {
        Student student = studentService.getStudentById(studentId);
        if (student == null) {
            return null;
        }
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudentId(studentId);
        for (Enrollment enrollment : enrollments) {
            enrollmentService.deleteEnrollment(enrollment.getId());
        }
        return studentService.getStudentById(studentId);
    }
}
