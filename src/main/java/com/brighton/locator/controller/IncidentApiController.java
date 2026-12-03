package com.brighton.locator.controller;

import com.brighton.locator.dto.IncidentDto;
import com.brighton.locator.service.IncidentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Public read-only API: only VERIFIED incidents are returned. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentApiController {

    private final IncidentService service;

    public IncidentApiController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public List<IncidentDto> verified() {
        return service.verifiedForMap();
    }
}
