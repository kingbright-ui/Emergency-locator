package com.brighton.locator.controller;

import com.brighton.locator.dto.ResourceDto;
import com.brighton.locator.model.EmergencyType;
import com.brighton.locator.model.ResourceType;
import com.brighton.locator.service.ResourceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public read-only API used by the map page.
 * Example: /api/resources?type=SHELTER&emergency=FLOOD&lat=-1.29&lng=36.82&radiusKm=5
 */
@RestController
@RequestMapping("/api/resources")
public class ResourceApiController {

    private final ResourceService service;

    public ResourceApiController(ResourceService service) {
        this.service = service;
    }

    @GetMapping
    public List<ResourceDto> search(@RequestParam(required = false) ResourceType type,
                                    @RequestParam(required = false) EmergencyType emergency,
                                    @RequestParam(required = false) Double lat,
                                    @RequestParam(required = false) Double lng,
                                    @RequestParam(required = false) Double radiusKm) {
        return service.search(type, emergency, lat, lng, radiusKm);
    }
}
