package com.example.demo.lms.controller.web;

import com.example.demo.lms.entity.relational.Assignment;
import com.example.demo.lms.entity.relational.Course;
import com.example.demo.lms.entity.relational.Enrollment;
import com.example.demo.lms.entity.relational.Student;
import com.example.demo.lms.service.AssignmentService;
import com.example.demo.lms.service.CourseService;
import com.example.demo.lms.service.EnrollmentService;
import com.example.demo.lms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/web/assignments")
public class WebAssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @GetMapping
    public String getAllAssignments(@RequestParam(required = false) String query,
                                    @RequestParam(required = false) String grade,
                                    Model model) {
        String trimmedQuery = query == null ? "" : query.trim();
        String trimmedGrade = grade == null ? "" : grade.trim();
        List<Assignment> assignments = assignmentService.getAllAssignments();
        if (!trimmedQuery.isEmpty()) {
            String normalizedQuery = trimmedQuery.toLowerCase(Locale.ROOT);
            assignments = assignments.stream()
                    .filter(assignment -> matchesQuery(assignment, normalizedQuery))
                    .collect(Collectors.toList());
        }
        if (!trimmedGrade.isEmpty()) {
            assignments = assignments.stream()
                    .filter(assignment -> matchesGradeFilter(assignment, trimmedGrade))
                    .collect(Collectors.toList());
        }
        Comparator<Assignment> assignmentComparator = Comparator
                .comparingInt((Assignment assignment) -> gradeRank(assignment.getGrade()))
                .thenComparing(assignment -> assignment.getDueDate() != null ? assignment.getDueDate() : LocalDate.MAX)
                .thenComparing(assignment -> assignment.getId() != null ? assignment.getId() : Long.MAX_VALUE);
        assignments = assignments.stream()
                .sorted(assignmentComparator)
                .collect(Collectors.toList());
        model.addAttribute("assignments", assignments);
        model.addAttribute("query", trimmedQuery);
        model.addAttribute("gradeFilter", trimmedGrade);
        return "assignments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) String error, Model model) {
        model.addAttribute("assignment", new Assignment());
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("courseIdsByStudent", buildCourseIdsByStudent(enrollmentService.getAllEnrollments()));
        applyErrorMessage(model, error);
        return "assignments/create";
    }

    @PostMapping
    public String createAssignment(@ModelAttribute Assignment assignment,
                                   @RequestParam Long studentId,
                                   @RequestParam Long courseId) {
        Student student = studentService.getStudentById(studentId);
        Course course = courseService.getCourseById(courseId);
        if (student == null || course == null) {
            return "redirect:/web/assignments";
        }
        if (!enrollmentService.isStudentEnrolledInCourse(studentId, courseId)) {
            return "redirect:/web/assignments/new?error=not-enrolled";
        }
        assignment.setStudent(student);
        assignment.setCourse(course);
        assignmentService.saveAssignment(assignment);
        return "redirect:/web/assignments";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id,
                               @RequestParam(required = false) String error,
                               Model model) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        if (assignment == null) {
            return "redirect:/web/assignments";
        }
        model.addAttribute("assignment", assignment);
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("courseIdsByStudent", buildCourseIdsByStudent(enrollmentService.getAllEnrollments()));
        applyErrorMessage(model, error);
        return "assignments/edit";
    }

    @PostMapping("/{id}/update")
    public String updateAssignment(@PathVariable Long id,
                                   @ModelAttribute Assignment assignment,
                                   @RequestParam Long studentId,
                                   @RequestParam Long courseId) {
        Student student = studentService.getStudentById(studentId);
        Course course = courseService.getCourseById(courseId);
        if (student == null || course == null) {
            return "redirect:/web/assignments";
        }
        if (!enrollmentService.isStudentEnrolledInCourse(studentId, courseId)) {
            return "redirect:/web/assignments/" + id + "/edit?error=not-enrolled";
        }
        assignment.setId(id);
        assignment.setStudent(student);
        assignment.setCourse(course);
        assignmentService.saveAssignment(assignment);
        return "redirect:/web/assignments";
    }

    @GetMapping("/{id}/delete")
    public String deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return "redirect:/web/assignments";
    }

    private boolean matchesQuery(Assignment assignment, String normalizedQuery) {
        if (assignment == null) {
            return false;
        }
        if (containsIgnoreCase(assignment.getTitle(), normalizedQuery)
                || containsIgnoreCase(assignment.getDescription(), normalizedQuery)) {
            return true;
        }
        Student student = assignment.getStudent();
        if (student != null) {
            if (containsIgnoreCase(student.getFirstName(), normalizedQuery)
                    || containsIgnoreCase(student.getLastName(), normalizedQuery)
                    || containsIgnoreCase(student.getPatronymic(), normalizedQuery)
                    || containsIgnoreCase(student.getEmail(), normalizedQuery)
                    || containsIgnoreCase(student.getPhoneNumber(), normalizedQuery)) {
                return true;
            }
        }
        Course course = assignment.getCourse();
        if (course != null) {
            if (containsIgnoreCase(course.getCourseName(), normalizedQuery)
                    || containsIgnoreCase(course.getCourseCode(), normalizedQuery)
                    || containsIgnoreCase(course.getDescription(), normalizedQuery)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private Map<Long, String> buildCourseIdsByStudent(List<Enrollment> enrollments) {
        Map<Long, LinkedHashSet<Long>> courseIdsByStudent = new LinkedHashMap<>();
        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            Course course = enrollment.getCourse();
            if (student == null || course == null || student.getId() == null || course.getId() == null) {
                continue;
            }
            courseIdsByStudent
                    .computeIfAbsent(student.getId(), key -> new LinkedHashSet<>())
                    .add(course.getId());
        }
        Map<Long, String> result = new LinkedHashMap<>();
        for (Map.Entry<Long, LinkedHashSet<Long>> entry : courseIdsByStudent.entrySet()) {
            String joined = entry.getValue().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            result.put(entry.getKey(), joined);
        }
        return result;
    }

    private void applyErrorMessage(Model model, String error) {
        if ("not-enrolled".equals(error)) {
            model.addAttribute("errorMessage", "Студент не записан на выбранный курс. Сначала добавьте запись.");
        }
    }

    private boolean matchesGradeFilter(Assignment assignment, String gradeFilter) {
        if (assignment == null) {
            return false;
        }
        String grade = assignment.getGrade();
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

    private int gradeRank(String grade) {
        if (grade == null) {
            return 0;
        }
        String normalized = grade.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.contains("не оцен")) {
            return 0;
        }
        if (normalized.contains("не сдан") || normalized.equals("2")) {
            return 1;
        }
        if (normalized.equals("3")) {
            return 2;
        }
        if (normalized.equals("4")) {
            return 3;
        }
        if (normalized.equals("5")) {
            return 4;
        }
        return 5;
    }
}
