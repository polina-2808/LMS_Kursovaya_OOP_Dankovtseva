package com.example.demo.lms.controller.web;

import com.example.demo.lms.entity.relational.Teacher;
import com.example.demo.lms.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/web/teachers")
public class WebTeacherController {

    @Autowired
    private TeacherService teacherService;

    @GetMapping
    public String getAllTeachers(@RequestParam(required = false) String query, Model model) {
        String trimmedQuery = query == null ? "" : query.trim();
        List<Teacher> teachers = teacherService.getAllTeachers();
        if (!trimmedQuery.isEmpty()) {
            String normalizedQuery = trimmedQuery.toLowerCase(Locale.ROOT);
            teachers = teachers.stream()
                    .filter(teacher -> containsIgnoreCase(teacher.getFirstName(), normalizedQuery)
                            || containsIgnoreCase(teacher.getLastName(), normalizedQuery)
                            || containsIgnoreCase(teacher.getPatronymic(), normalizedQuery)
                            || containsIgnoreCase(teacher.getEmail(), normalizedQuery)
                            || containsIgnoreCase(teacher.getPhoneNumber(), normalizedQuery))
                    .toList();
        }
        model.addAttribute("teachers", teachers);
        model.addAttribute("query", trimmedQuery);
        return "teachers/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("teacher", new Teacher());
        return "teachers/create";
    }

    @PostMapping
    public String createTeacher(@ModelAttribute Teacher teacher) {
        teacherService.saveTeacher(teacher);
        return "redirect:/web/teachers";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Teacher teacher = teacherService.getTeacherById(id);
        if (teacher == null) {
            return "redirect:/web/teachers";
        }
        model.addAttribute("teacher", teacher);
        return "teachers/edit";
    }

    @PostMapping("/{id}/update")
    public String updateTeacher(@PathVariable Long id, @ModelAttribute Teacher teacher) {
        teacher.setId(id);
        teacherService.saveTeacher(teacher);
        return "redirect:/web/teachers";
    }

    @GetMapping("/{id}/delete")
    public String deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return "redirect:/web/teachers";
    }

    private boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }
}
