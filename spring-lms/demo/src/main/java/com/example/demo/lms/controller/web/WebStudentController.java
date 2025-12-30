package com.example.demo.lms.controller.web;

import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.service.EnrollmentService;
import com.example.demo.lms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequestMapping("/web/students")
public class WebStudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private EnrollmentService enrollmentService;

    // Список всех студентов
    @GetMapping
    public String getAllStudents(@RequestParam(required = false) String query, Model model) {
        String trimmedQuery = query == null ? "" : query.trim();
        List<Student> students = studentService.getAllStudents();
        List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
        Map<Long, List<Course>> coursesByStudent = buildCoursesByStudent(enrollments);
        if (!trimmedQuery.isEmpty()) {
            String normalizedQuery = trimmedQuery.toLowerCase(Locale.ROOT);
            students = students.stream()
                    .filter(student -> containsIgnoreCase(student.getFirstName(), normalizedQuery)
                            || containsIgnoreCase(student.getLastName(), normalizedQuery)
                            || containsIgnoreCase(student.getPatronymic(), normalizedQuery)
                            || containsIgnoreCase(student.getEmail(), normalizedQuery)
                            || containsIgnoreCase(student.getPhoneNumber(), normalizedQuery))
                    .toList();
        }
        model.addAttribute("students", students);
        model.addAttribute("coursesByStudent", coursesByStudent);
        model.addAttribute("student", new Student());
        model.addAttribute("query", trimmedQuery);
        return "students/list";
    }

    // Форма создания студента
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/create";
    }

    // Создание студента
    @PostMapping
    public String createStudent(@ModelAttribute Student student) {
        studentService.saveStudent(student);
        return "redirect:/web/students";
    }

    // Форма редактирования студента (ЭТОГО МЕТОДА РАНЬШЕ НЕ БЫЛО!)
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        if (student == null) {
            return "redirect:/web/students";
        }
        model.addAttribute("student", student);
        return "students/edit";
    }

    // Обновление студента (ЭТОГО МЕТОДА РАНЬШЕ НЕ БЫЛО!)
    @PostMapping("/{id}/update")
    public String updateStudent(@PathVariable Long id,
                                @ModelAttribute Student student) {
        student.setId(id);
        Student existing = studentService.getStudentById(id);
        if (existing != null) {
            if (student.getEnrollmentDate() == null) {
                student.setEnrollmentDate(existing.getEnrollmentDate());
            }
        }
        studentService.saveStudent(student);
        return "redirect:/web/students";
    }

    // Удаление студента
    @GetMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "redirect:/web/students";
    }

    // Удаление студента с курса
    @GetMapping("/{id}/remove-course")
    public String removeStudentFromCourse(@PathVariable Long id) {
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudentId(id);
        for (Enrollment enrollment : enrollments) {
            enrollmentService.deleteEnrollment(enrollment.getId());
        }
        return "redirect:/web/students";
    }

    private boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private Map<Long, List<Course>> buildCoursesByStudent(List<Enrollment> enrollments) {
        Map<Long, Map<Long, Course>> coursesByStudent = new LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            Course course = enrollment.getCourse();
            if (student == null || course == null || student.getId() == null || course.getId() == null) {
                continue;
            }
            coursesByStudent
                    .computeIfAbsent(student.getId(), key -> new LinkedHashMap<>())
                    .putIfAbsent(course.getId(), course);
        }
        Map<Long, List<Course>> result = new LinkedHashMap<>();
        for (Map.Entry<Long, Map<Long, Course>> entry : coursesByStudent.entrySet()) {
            result.put(entry.getKey(), entry.getValue().values().stream().toList());
        }
        return result;
    }

}
