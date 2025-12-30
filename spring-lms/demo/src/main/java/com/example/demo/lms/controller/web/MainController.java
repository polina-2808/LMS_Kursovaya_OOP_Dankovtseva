package com.example.demo.lms.controller.web;

import com.example.demo.lms.service.CourseService;
import com.example.demo.lms.service.StudentService;
import com.example.demo.lms.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private TeacherService teacherService;

    @GetMapping("/")
    public String home(Model model) {
        // Добавляем статистику
        model.addAttribute("courseCount", courseService.getAllCourses().size());
        model.addAttribute("studentCount", studentService.getAllStudents().size());
        model.addAttribute("teacherCount", teacherService.getAllTeachers().size());
        return "main-page";
    }

    @GetMapping("/courses")
    public String redirectToCourses() {
        return "redirect:/web/courses";
    }

    @GetMapping("/students")
    public String redirectToStudents() {
        return "redirect:/web/students";
    }

    @GetMapping("/teachers")
    public String redirectToTeachers() {
        return "redirect:/web/teachers";
    }

    @GetMapping("/enrollments")
    public String redirectToEnrollments() {
        return "redirect:/web/enrollments";
    }

    @GetMapping("/assignments")
    public String redirectToAssignments() {
        return "redirect:/web/assignments";
    }

    @GetMapping("/analytics")
    public String redirectToAnalytics() {
        return "redirect:/web/analytics";
    }

    @GetMapping("/web")
    public String webHome() {
        return "redirect:/";
    }
}
