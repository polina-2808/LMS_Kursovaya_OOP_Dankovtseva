package com.example.demo.lms.controller;

import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.service.CourseService;
import com.example.demo.lms.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController// Помечает класс как контроллер, возвращающий данные в формате JSON/XML
@RequestMapping("/api/courses")// Базовый путь для всех запросов этого контроллера
public class CourseController {
    @Autowired// Внедрение зависимости сервиса курсов(автомат подключ Spring)
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;
    // Получение списка всех курсов
    @GetMapping// Обрабатывает GET запросы на /api/courses
    public List<Course> getAllCourses() {
        return courseService.getAllCourses();
    }
    // Получение курса по его ID
    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable Long id) {// @PathVariable извлекает значение {id} из URL
        return courseService.getCourseById(id);
    }
    // Создание нового курса
    @PostMapping// Обрабатывает POST запросы на /api/courses
    public Course createCourse(@RequestBody Course course) {// @RequestBody преобразует JSON из тела запроса в объект Course
        return courseService.saveCourse(course);
    }
    // Обновление существующего курса
    @PutMapping("/{id}")
    public Course updateCourse(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);// Устанавливаем ID курса из URL, чтобы обновить правильную запись
        return courseService.saveCourse(course);
    }
    // Удаление курса по ID
    @DeleteMapping("/{id}")
    public void deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
    }
    // Добавление студента на курс
    @PostMapping("/{courseId}/students/{studentId}")// POST /api/courses/1/students/2 - добавит студента с ID=2 на курс с ID=1
    public Course addStudentToCourse(@PathVariable Long courseId, @PathVariable Long studentId) {
        return courseService.addStudentToCourse(courseId, studentId);
    }
    // Получение всех студентов на конкретном курсе
    @GetMapping("/{courseId}/students")// GET /api/courses/1/students - вернет всех студентов курса с ID=1
    public List<Student> getStudentsOnCourse(@PathVariable Long courseId) {
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByCourseId(courseId);
        Map<Long, Student> studentsById = new LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            if (student != null && student.getId() != null) {
                studentsById.putIfAbsent(student.getId(), student);
            }
        }
        return new ArrayList<>(studentsById.values());
    }
}
