package com.codtech.sms.controller;

import com.codtech.sms.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

/**
 * Handles the main Dashboard view and the About / Project Information page.
 */
@Controller
public class DashboardController {

    private final StudentService studentService;

    public DashboardController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        Map<String, Object> stats = studentService.getDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("recentStudents", studentService.getRecentlyAddedStudents());
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("pageTitle", "Dashboard");
        return "dashboard";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("stats", studentService.getDashboardStats());
        model.addAttribute("activePage", "about");
        model.addAttribute("pageTitle", "About Project");
        return "about";
    }
}
