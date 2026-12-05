package com.shraddha.grievance.controller;

import com.shraddha.grievance.dto.CountResponse;
import com.shraddha.grievance.dto.DashboardSummary;
import com.shraddha.grievance.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public DashboardSummary summary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/by-category")
    public List<CountResponse> byCategory() {
        return dashboardService.getByCategory();
    }

    @GetMapping("/by-area")
    public List<CountResponse> byArea() {
        return dashboardService.getByArea();
    }
}