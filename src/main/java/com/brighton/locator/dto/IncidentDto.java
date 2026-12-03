package com.brighton.locator.dto;

import com.brighton.locator.model.Incident;

import java.time.format.DateTimeFormatter;

/** Public JSON shape for VERIFIED incidents only (no reporter identity is exposed). */
public record IncidentDto(
        Long id,
        String typeLabel,
        String description,
        double latitude,
        double longitude,
        String area,
        String reportedAt) {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public static IncidentDto from(Incident i) {
        return new IncidentDto(
                i.getId(),
                i.getType().getLabel(),
                i.getDescription(),
                i.getLatitude(),
                i.getLongitude(),
                i.getArea().getName(),
                i.getCreatedAt().format(FMT));
    }
}
