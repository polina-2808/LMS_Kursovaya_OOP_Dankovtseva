package com.example.demo.lms.controller.web;

import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.entity.relational.Teacher;
import com.example.demo.lms.service.CourseService;
import com.example.demo.lms.service.EnrollmentService;
import com.example.demo.lms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/web/enrollments")
public class WebEnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @GetMapping
    public String getAllEnrollments(@RequestParam(required = false) String query,
                                    @RequestParam(required = false) String grade,
                                    Model model) {
        String trimmedQuery = query == null ? "" : query.trim();
        String trimmedGrade = grade == null ? "" : grade.trim();
        List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
        if (!trimmedQuery.isEmpty()) {
            String normalizedQuery = trimmedQuery.toLowerCase(Locale.ROOT);
            enrollments = enrollments.stream()
                    .filter(enrollment -> matchesQuery(enrollment, normalizedQuery))
                    .toList();
        }
        if (!trimmedGrade.isEmpty()) {
            enrollments = enrollments.stream()
                    .filter(enrollment -> matchesGradeFilter(enrollment, trimmedGrade))
                    .toList();
        }
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("query", trimmedQuery);
        model.addAttribute("gradeFilter", trimmedGrade);
        return "enrollments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("enrollment", new Enrollment());
        model.addAttribute("students", students);
        model.addAttribute("courses", courseService.getAllCourses());
        return "enrollments/create";
    }

    @PostMapping
    public String createEnrollment(@ModelAttribute Enrollment enrollment,
                                   @RequestParam Long studentId,
                                   @RequestParam Long courseId) {
        Student student = studentService.getStudentById(studentId);
        Course course = courseService.getCourseById(courseId);
        if (student == null || course == null) {
            return "redirect:/web/enrollments";
        }
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setTeacher(course.getTeacher());
        enrollmentService.saveEnrollment(enrollment);
        return "redirect:/web/enrollments";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Enrollment enrollment = enrollmentService.getEnrollmentById(id);
        if (enrollment == null) {
            return "redirect:/web/enrollments";
        }
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("students", students);
        model.addAttribute("courses", courseService.getAllCourses());
        return "enrollments/edit";
    }

    @PostMapping("/{id}/update")
    public String updateEnrollment(@PathVariable Long id,
                                   @ModelAttribute Enrollment enrollment,
                                   @RequestParam Long studentId,
                                   @RequestParam Long courseId) {
        Student student = studentService.getStudentById(studentId);
        Course course = courseService.getCourseById(courseId);
        if (student == null || course == null) {
            return "redirect:/web/enrollments";
        }
        enrollment.setId(id);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setTeacher(course.getTeacher());
        enrollmentService.saveEnrollment(enrollment);
        return "redirect:/web/enrollments";
    }

    @GetMapping("/{id}/delete")
    public String deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return "redirect:/web/enrollments";
    }

    private boolean matchesQuery(Enrollment enrollment, String normalizedQuery) {
        if (enrollment == null) {
            return false;
        }
        if (containsIgnoreCase(enrollment.getGrade(), normalizedQuery)) {
            return true;
        }
        if (enrollment.getRegistrationDate() != null
                && enrollment.getRegistrationDate().toString().contains(normalizedQuery)) {
            return true;
        }
        Student student = enrollment.getStudent();
        if (student != null) {
            if (containsIgnoreCase(student.getFirstName(), normalizedQuery)
                    || containsIgnoreCase(student.getLastName(), normalizedQuery)
                    || containsIgnoreCase(student.getPatronymic(), normalizedQuery)
                    || containsIgnoreCase(student.getEmail(), normalizedQuery)
                    || containsIgnoreCase(student.getPhoneNumber(), normalizedQuery)) {
                return true;
            }
        }
        Course course = enrollment.getCourse();
        if (course != null) {
            if (containsIgnoreCase(course.getCourseName(), normalizedQuery)
                    || containsIgnoreCase(course.getCourseCode(), normalizedQuery)
                    || containsIgnoreCase(course.getDescription(), normalizedQuery)) {
                return true;
            }
        }
        Teacher teacher = enrollment.getTeacher();
        if (teacher != null) {
            if (containsIgnoreCase(teacher.getFirstName(), normalizedQuery)
                    || containsIgnoreCase(teacher.getLastName(), normalizedQuery)
                    || containsIgnoreCase(teacher.getPatronymic(), normalizedQuery)
                    || containsIgnoreCase(teacher.getEmail(), normalizedQuery)
                    || containsIgnoreCase(teacher.getPhoneNumber(), normalizedQuery)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private boolean matchesGradeFilter(Enrollment enrollment, String gradeFilter) {
        if (enrollment == null) {
            return false;
        }
        String grade = enrollment.getGrade();
        String normalized = grade == null ? "" : grade.trim().toLowerCase(Locale.ROOT);
        if ("not_graded".equals(gradeFilter)) {
            return normalized.isEmpty() || normalized.contains("не оцен");
        }
        if (normalized.isEmpty()) {
            return false;
        }
        if ("2".equals(gradeFilter)) {
            return normalized.equals("2") || normalized.contains("не сдан");
        }
        return normalized.equals(gradeFilter);
    }
}
