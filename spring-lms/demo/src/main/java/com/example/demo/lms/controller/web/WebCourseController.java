package com.example.demo.lms.controller.web;

import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.entity.relational.Teacher;
import com.example.demo.lms.service.CourseService;
import com.example.demo.lms.service.EnrollmentService;
import com.example.demo.lms.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequestMapping("/web/courses")
public class WebCourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private EnrollmentService enrollmentService;

    // Главная страница с курсами
    @GetMapping
    public String getAllCourses(@RequestParam(required = false) String query, Model model) {
        String trimmedQuery = query == null ? "" : query.trim();
        List<Course> courses = courseService.getAllCourses();
        if (!trimmedQuery.isEmpty()) {
            String normalizedQuery = trimmedQuery.toLowerCase(Locale.ROOT);
            courses = courses.stream()
                    .filter(course -> containsIgnoreCase(course.getCourseName(), normalizedQuery)
                            || containsIgnoreCase(course.getCourseCode(), normalizedQuery)
                            || containsIgnoreCase(course.getDescription(), normalizedQuery))
                    .toList();
        }
        Map<Long, Long> courseStudentCounts = buildCourseStudentCounts();
        model.addAttribute("courses", courses);
        model.addAttribute("courseStudentCounts", courseStudentCounts);
        model.addAttribute("course", new Course());
        model.addAttribute("query", trimmedQuery);
        return "courses/list";
    }

    // Форма создания курса
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("teachers", teacherService.getAllTeachers());
        return "courses/create";
    }

    // Создание курса
    @PostMapping
    public String createCourse(@ModelAttribute Course course,
                               @RequestParam(required = false) Long teacherId) {
        Teacher teacher = teacherId != null ? teacherService.getTeacherById(teacherId) : null;
        course.setTeacher(teacher);
        courseService.saveCourse(course);
        return "redirect:/web/courses";
    }

    // Форма редактирования курса (ЭТОГО МЕТОДА РАНЬШЕ НЕ БЫЛО!)
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Course course = courseService.getCourseById(id);
        if (course == null) {
            return "redirect:/web/courses";
        }
        model.addAttribute("course", course);
        model.addAttribute("teachers", teacherService.getAllTeachers());
        return "courses/edit";
    }

    // Обновление курса (ЭТОГО МЕТОДА РАНЬШЕ НЕ БЫЛО!)
    @PostMapping("/{id}/update")
    public String updateCourse(@PathVariable Long id,
                               @ModelAttribute Course course,
                               @RequestParam(required = false) Long teacherId) {
        Teacher teacher = teacherId != null ? teacherService.getTeacherById(teacherId) : null;
        course.setId(id);
        course.setTeacher(teacher);
        courseService.saveCourse(course);
        return "redirect:/web/courses";
    }

    // Удаление курса
    @GetMapping("/{id}/delete")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/web/courses";
    }

    // Просмотр студентов на курсе
    @GetMapping("/{id}/students")
    public String getCourseStudents(@PathVariable Long id, Model model) {
        Course course = courseService.getCourseById(id);
        if (course == null) {
            return "redirect:/web/courses";
        }
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByCourseId(id);
        Map<Long, Student> studentsById = new LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            if (student != null && student.getId() != null) {
                studentsById.putIfAbsent(student.getId(), student);
            }
        }
        model.addAttribute("course", course);
        model.addAttribute("students", studentsById.values());
        return "courses/students";
    }

    private boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private Map<Long, Long> buildCourseStudentCounts() {
        List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
        Map<Long, Map<Long, Boolean>> counts = new LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getCourse() == null || enrollment.getStudent() == null) {
                continue;
            }
            Long courseId = enrollment.getCourse().getId();
            Long studentId = enrollment.getStudent().getId();
            if (courseId == null || studentId == null) {
                continue;
            }
            counts.computeIfAbsent(courseId, key -> new LinkedHashMap<>())
                    .putIfAbsent(studentId, Boolean.TRUE);
        }
        Map<Long, Long> result = new LinkedHashMap<>();
        for (Map.Entry<Long, Map<Long, Boolean>> entry : counts.entrySet()) {
            result.put(entry.getKey(), (long) entry.getValue().size());
        }
        return result;
    }
}
