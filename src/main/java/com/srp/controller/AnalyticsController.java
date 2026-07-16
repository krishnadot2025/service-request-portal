package com.srp.controller;

import com.srp.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        return analyticsService.getOverview();
    }

    @GetMapping("/by-status")
    public List<Map<String, Object>> byStatus() {
        return analyticsService.getByStatus();
    }

    @GetMapping("/by-category")
    public List<Map<String, Object>> byCategory() {
        return analyticsService.getByCategory();
    }

    @GetMapping("/by-department")
    public List<Map<String, Object>> byDepartment() {
        return analyticsService.getByDepartment();
    }

    @GetMapping("/team-performance")
    public List<Map<String, Object>> teamPerformance() {
        return analyticsService.getTeamPerformance();
    }
}
