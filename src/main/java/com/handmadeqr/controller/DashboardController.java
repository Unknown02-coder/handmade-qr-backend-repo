package com.handmadeqr.controller;

import com.handmadeqr.dto.MyDashboardResponse;
import com.handmadeqr.entity.User;
import com.handmadeqr.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/me")
    public ResponseEntity<MyDashboardResponse> getMyDashboard(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getMyDashboard(user));
    }
}
