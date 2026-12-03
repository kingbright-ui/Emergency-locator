package com.brighton.locator.controller;

import com.brighton.locator.dto.DashboardDto;
import com.brighton.locator.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Volunteers and admins only (see SecurityConfig). */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    private final DashboardService service;

    public DashboardApiController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardDto dashboard() {
        return service.build();
    }
}
