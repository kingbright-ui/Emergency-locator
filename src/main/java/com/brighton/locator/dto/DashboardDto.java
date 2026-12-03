package com.brighton.locator.dto;

import java.util.List;
import java.util.Map;

/** Numbers behind the Chart.js dashboard. */
public record DashboardDto(
        int totalResources,
        int openResources,
        int fullResources,
        int closedResources,
        int pendingIncidents,
        int verifiedIncidents,
        int activeAlerts,
        List<String> areaNames,
        List<Integer> resourcesPerArea,
        List<Integer> verifiedIncidentsPerArea,
        List<Integer> pendingIncidentsPerArea,
        Map<String, Integer> incidentsByType,
        Map<String, Integer> resourcesByType) {
}
