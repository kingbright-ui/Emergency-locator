package com.brighton.locator.service;

import com.brighton.locator.dto.AlertDto;
import com.brighton.locator.dto.AlertForm;
import com.brighton.locator.model.Alert;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.repository.AlertRepository;
import com.brighton.locator.repository.AreaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alerts;
    private final AreaRepository areas;

    public AlertService(AlertRepository alerts, AreaRepository areas) {
        this.alerts = alerts;
        this.areas = areas;
    }

    /** Areas the actor may choose in the form: all for admins, only their own for volunteers. */
    @Transactional(readOnly = true)
    public List<Area> areasFor(AppUser actor) {
        if (AreaAccess.isAdmin(actor)) return areas.findAll(Sort.by("name"));
        return actor.getArea() == null ? List.of() : List.of(actor.getArea());
    }

    /**
     * Admins may publish for any area or for all areas (no area chosen).
     * A volunteer may publish only for their own area.
     */
    @Transactional
    public Alert publish(AlertForm f, AppUser actor) {
        Area area = null;
        if (f.getAreaId() != null) {
            area = areas.findById(f.getAreaId()).orElseThrow(() -> new IllegalArgumentException("Area not found"));
            if (!AreaAccess.canManage(actor, area)) {
                throw new AccessDeniedException("You can only publish alerts for your own area");
            }
        } else if (!AreaAccess.isAdmin(actor)) {
            throw new AccessDeniedException("Only administrators can publish alerts for all areas");
        }

        Alert a = new Alert();
        a.setTitle(f.getTitle().trim());
        a.setMessage(f.getMessage().trim());
        a.setSeverity(f.getSeverity());
        a.setArea(area);
        a.setActive(true);
        a.setExpiresAt(LocalDateTime.now().plusHours(f.getHours()));
        a.setCreatedBy(actor.getUsername());
        return alerts.save(a);
    }

    /** Admins see every alert; a volunteer sees alerts of their own area. */
    @Transactional(readOnly = true)
    public List<Alert> findAllFor(AppUser actor) {
        if (AreaAccess.isAdmin(actor)) return alerts.findAllByOrderByCreatedAtDesc();
        if (actor.getArea() == null) return List.of();
        return alerts.findByAreaIdOrderByCreatedAtDesc(actor.getArea().getId());
    }

    @Transactional
    public void deactivate(Long id, AppUser actor) {
        Alert a = alerts.findById(id).orElseThrow(() -> new IllegalArgumentException("Alert not found"));
        boolean allowed = a.getArea() == null ? AreaAccess.isAdmin(actor) : AreaAccess.canManage(actor, a.getArea());
        if (!allowed) {
            throw new AccessDeniedException("This alert belongs to another area");
        }
        a.setActive(false);
        alerts.save(a);
    }

    /** Public: alerts that are switched on and not yet expired. */
    @Transactional(readOnly = true)
    public List<AlertDto> activeForPublic() {
        return alerts.findByActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime.now()).stream()
                .map(AlertDto::from)
                .toList();
    }
}
