package com.brighton.locator.controller;

import com.brighton.locator.dto.AlertDto;
import com.brighton.locator.service.AlertService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Public read-only API: only active, unexpired alerts. */
@RestController
@RequestMapping("/api/alerts")
public class AlertApiController {

    private final AlertService service;

    public AlertApiController(AlertService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlertDto> active() {
        return service.activeForPublic();
    }
}
