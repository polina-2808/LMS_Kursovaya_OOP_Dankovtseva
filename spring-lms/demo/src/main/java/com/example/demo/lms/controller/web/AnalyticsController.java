package com.example.demo.lms.controller.web;

import com.example.demo.lms.dto.AnalyticsReport;
import com.example.demo.lms.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/web/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @Autowired
    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public String showAnalytics(Model model) {
        AnalyticsReport report = analyticsService.buildEnrollmentForecastReport();
        model.addAttribute("report", report);
        return "analytics/overview";
    }
}
