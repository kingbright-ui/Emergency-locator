package com.brighton.locator.dto;

import com.brighton.locator.model.Alert;

import java.time.format.DateTimeFormatter;

/** Public JSON shape for ACTIVE alerts (no author identity is exposed). */
public record AlertDto(
        Long id,
        String title,
        String message,
        String severity,
        String severityLabel,
        String area,
        String createdAt,
        String expiresAt) {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public static AlertDto from(Alert a) {
        return new AlertDto(
                a.getId(),
                a.getTitle(),
                a.getMessage(),
                a.getSeverity().name(),
                a.getSeverity().getLabel(),
                a.getArea() == null ? "All areas" : a.getArea().getName(),
                a.getCreatedAt().format(FMT),
                a.getExpiresAt().format(FMT));
    }
}