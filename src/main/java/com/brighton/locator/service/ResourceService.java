package com.brighton.locator.service;

import com.brighton.locator.dto.ResourceDto;
import com.brighton.locator.dto.ResourceForm;
import com.brighton.locator.model.*;
import com.brighton.locator.repository.AreaRepository;
import com.brighton.locator.repository.ResourceRepository;
import com.brighton.locator.util.GeoUtils;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class ResourceService {

    private final ResourceRepository resources;
    private final AreaRepository areas;

    public ResourceService(ResourceRepository resources, AreaRepository areas) {
        this.resources = resources;
        this.areas = areas;
    }

    /** Public search: hides CLOSED resources, filters by type, and (if lat/lng given) sorts nearest first. */
    @Transactional(readOnly = true)
    public List<ResourceDto> search(ResourceType type, EmergencyType emergency,
                                    Double lat, Double lng, Double radiusKm) {
        boolean hasPosition = lat != null && lng != null;

        return resources.findByStatusNot(ResourceStatus.CLOSED).stream()
                .filter(r -> type == null || r.getType() == type)
                .filter(r -> emergency == null
                        || r.getEmergencyType() == emergency
                        || r.getEmergencyType() == EmergencyType.GENERAL)
                .map(r -> {
                    Double d = hasPosition
                            ? GeoUtils.distanceKm(lat, lng, r.getLatitude(), r.getLongitude())
                            : null;
                    return new Object[]{r, d};
                })
                .filter(p -> !hasPosition || radiusKm == null || (Double) p[1] <= radiusKm)
                .sorted(hasPosition
                        ? Comparator.comparingDouble((Object[] p) -> (Double) p[1])
                        : Comparator.comparing((Object[] p) -> ((EmergencyResource) p[0]).getName()))
                .map(p -> ResourceDto.from((EmergencyResource) p[0], (Double) p[1]))
                .toList();
    }

    /** Admins see every resource; a volunteer sees only the resources in their own area. */
    @Transactional(readOnly = true)
    public List<EmergencyResource> findAllFor(AppUser actor) {
        if (AreaAccess.isAdmin(actor)) return resources.findAllByOrderByLastUpdatedDesc();
        if (actor.getArea() == null) return List.of();
        return resources.findByAreaIdOrderByLastUpdatedDesc(actor.getArea().getId());
    }

    /** Areas the actor may choose in the form. */
    @Transactional(readOnly = true)
    public List<Area> areasFor(AppUser actor) {
        if (AreaAccess.isAdmin(actor)) return areas.findAll(Sort.by("name"));
        return actor.getArea() == null ? List.of() : List.of(actor.getArea());
    }

    /** Loads a resource for editing; refuses if it belongs to another area. */
    @Transactional(readOnly = true)
    public EmergencyResource getForEdit(Long id, AppUser actor) {
        EmergencyResource r = resources.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found (ID: " + id + ")."));
        if (!AreaAccess.canManage(actor, r.getArea())) {
            throw new AccessDeniedException("Access denied: This facility belongs to another area.");
        }
        return r;
    }

    @Transactional
    public EmergencyResource save(ResourceForm f, AppUser actor) {
        if (f.getLatitude() == null || f.getLatitude() < -90.0 || f.getLatitude() > 90.0) {
            throw new IllegalArgumentException("Invalid latitude: must be between -90 and 90.");
        }
        if (f.getLongitude() == null || f.getLongitude() < -180.0 || f.getLongitude() > 180.0) {
            throw new IllegalArgumentException("Invalid longitude: must be between -180 and 180.");
        }
        if (f.getCapacity() != null && f.getCapacity() < 0) {
            throw new IllegalArgumentException("Invalid capacity: value cannot be negative.");
        }

        EmergencyResource r;
        if (f.getId() == null) {
            r = new EmergencyResource();
        } else {
            r = resources.findById(f.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Cannot update: Facility no longer exists."));
            if (!AreaAccess.canManage(actor, r.getArea())) {
                throw new AccessDeniedException("Access denied: This facility belongs to another area.");
            }
        }

        Area area = areas.findById(f.getAreaId())
                .orElseThrow(() -> new IllegalArgumentException("Selected area was not found."));
        if (!AreaAccess.canManage(actor, area)) {
            throw new AccessDeniedException("Access denied: You can only manage facilities in your assigned area.");
        }

        r.setName(f.getName().trim());
        r.setDescription(f.getDescription() == null ? null : f.getDescription().trim());
        r.setType(f.getType());
        r.setEmergencyType(f.getEmergencyType());
        r.setStatus(f.getStatus());
        r.setLatitude(f.getLatitude());
        r.setLongitude(f.getLongitude());
        r.setContactPhone(f.getContactPhone() == null || f.getContactPhone().isBlank() ? null : f.getContactPhone().trim());
        r.setCapacity(f.getCapacity());
        r.setArea(area);
        r.setLastUpdatedBy(actor.getUsername());
        return resources.save(r);
    }

    @Transactional
    public EmergencyResource setStatus(Long id, ResourceStatus status, AppUser actor) {
        EmergencyResource r = resources.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found (ID: " + id + ")."));
        if (!AreaAccess.canManage(actor, r.getArea())) {
            throw new AccessDeniedException("Access denied: This facility belongs to another area.");
        }
        r.setStatus(status);
        r.setLastUpdatedBy(actor.getUsername());
        return resources.save(r);
    }

    @Transactional
    public String delete(Long id) {
        EmergencyResource r = resources.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cannot delete: Facility not found or already removed."));
        String name = r.getName();
        resources.delete(r);
        return name;
    }
}
