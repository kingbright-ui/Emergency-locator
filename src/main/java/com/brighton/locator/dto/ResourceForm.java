package com.brighton.locator.dto;

import com.brighton.locator.model.EmergencyResource;
import com.brighton.locator.model.EmergencyType;
import com.brighton.locator.model.ResourceStatus;
import com.brighton.locator.model.ResourceType;
import jakarta.validation.constraints.*;

public class ResourceForm {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 150)
    private String name;

    @Size(max = 500, message = "Keep the description under 500 characters")
    private String description;

    @NotNull(message = "Choose a resource type")
    private ResourceType type = ResourceType.SHELTER;

    @NotNull(message = "Choose an emergency type")
    private EmergencyType emergencyType = EmergencyType.GENERAL;

    @NotNull(message = "Choose a status")
    private ResourceStatus status = ResourceStatus.OPEN;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double longitude;

    @Pattern(regexp = "^$|^[0-9+()\\s-]{7,20}$", message = "Enter a valid phone number")
    private String contactPhone;

    @Min(value = 0, message = "Capacity cannot be negative")
    private Integer capacity;

    @NotNull(message = "Choose an area")
    private Long areaId;

    public static ResourceForm fromEntity(EmergencyResource r) {
        ResourceForm f = new ResourceForm();
        f.id = r.getId();
        f.name = r.getName();
        f.description = r.getDescription();
        f.type = r.getType();
        f.emergencyType = r.getEmergencyType();
        f.status = r.getStatus();
        f.latitude = r.getLatitude();
        f.longitude = r.getLongitude();
        f.contactPhone = r.getContactPhone();
        f.capacity = r.getCapacity();
        f.areaId = r.getArea().getId();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ResourceType getType() { return type; }
    public void setType(ResourceType type) { this.type = type; }
    public EmergencyType getEmergencyType() { return emergencyType; }
    public void setEmergencyType(EmergencyType emergencyType) { this.emergencyType = emergencyType; }
    public ResourceStatus getStatus() { return status; }
    public void setStatus(ResourceStatus status) { this.status = status; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
}
