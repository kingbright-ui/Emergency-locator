package com.brighton.locator.dto;

import com.brighton.locator.model.IncidentType;
import jakarta.validation.constraints.*;

public class IncidentForm {

    @NotNull(message = "Choose what you are reporting")
    private IncidentType type = IncidentType.BLOCKED_ROAD;

    @NotBlank(message = "Describe what is happening")
    @Size(max = 500, message = "Keep the description under 500 characters")
    private String description;

    @NotNull(message = "Set the location on the map")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double latitude;

    @NotNull(message = "Set the location on the map")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double longitude;

    @NotNull(message = "Choose an area")
    private Long areaId;

    public IncidentType getType() { return type; }
    public void setType(IncidentType type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
}
