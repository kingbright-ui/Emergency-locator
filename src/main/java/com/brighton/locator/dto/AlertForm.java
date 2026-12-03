package com.brighton.locator.dto;

import com.brighton.locator.model.AlertSeverity;
import jakarta.validation.constraints.*;

public class AlertForm {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Keep the title under 120 characters")
    private String title;

    @NotBlank(message = "Message is required")
    @Size(max = 500, message = "Keep the message under 500 characters")
    private String message;

    @NotNull(message = "Choose a severity")
    private AlertSeverity severity = AlertSeverity.WARNING;

    /** Empty means "all areas" (admins only; enforced in the service). */
    private Long areaId;

    @NotNull(message = "Choose how long the alert stays visible")
    @Min(value = 1, message = "At least 1 hour")
    @Max(value = 168, message = "At most 168 hours (7 days)")
    private Integer hours = 24;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public Integer getHours() { return hours; }
    public void setHours(Integer hours) { this.hours = hours; }
}
