package com.brighton.locator.dto;

import com.brighton.locator.model.EmergencyResource;

import java.time.format.DateTimeFormatter;

/** JSON shape returned by /api/resources and consumed by the Leaflet map. */
public record ResourceDto(
        Long id,
        String name,
        String description,
        String typeLabel,
        String emergencyLabel,
        String status,
        String statusLabel,
        double latitude,
        double longitude,
        String phone,
        Integer capacity,
        String area,
        String lastUpdated,
        String lastUpdatedBy,
        Double distanceKm) {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public static ResourceDto from(EmergencyResource r, Double distanceKm) {
        return new ResourceDto(
                r.getId(),
                r.getName(),
                r.getDescription(),
                r.getType().getLabel(),
                r.getEmergencyType().getLabel(),
                r.getStatus().name(),
                r.getStatus().getLabel(),
                r.getLatitude(),
                r.getLongitude(),
                r.getContactPhone(),
                r.getCapacity(),
                r.getArea().getName(),
                r.getLastUpdated() == null ? "" : r.getLastUpdated().format(FMT),
                r.getLastUpdatedBy(),
                distanceKm == null ? null : Math.round(distanceKm * 100.0) / 100.0);
    }
}
