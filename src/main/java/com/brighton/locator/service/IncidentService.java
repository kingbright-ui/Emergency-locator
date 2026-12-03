package com.brighton.locator.service;

import com.brighton.locator.dto.IncidentDto;
import com.brighton.locator.dto.IncidentForm;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.model.Incident;
import com.brighton.locator.model.IncidentStatus;
import com.brighton.locator.repository.AreaRepository;
import com.brighton.locator.repository.IncidentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IncidentService {

    private final IncidentRepository incidents;
    private final AreaRepository areas;

    public IncidentService(IncidentRepository incidents, AreaRepository areas) {
        this.incidents = incidents;
        this.areas = areas;
    }

    @Transactional(readOnly = true)
    public List<Area> findAreas() { return areas.findAll(Sort.by("name")); }

    /** New reports always start as PENDING; they are not public until a volunteer or admin verifies them. */
    @Transactional
    public Incident report(IncidentForm f, String username) {
        Area area = areas.findById(f.getAreaId()).orElseThrow(() -> new IllegalArgumentException("Area not found"));
        Incident i = new Incident();
        i.setType(f.getType());
        i.setDescription(f.getDescription().trim());
        i.setLatitude(f.getLatitude());
        i.setLongitude(f.getLongitude());
        i.setArea(area);
        i.setReportedBy(username);
        i.setStatus(IncidentStatus.PENDING);
        return incidents.save(i);
    }

    @Transactional(readOnly = true)
    public List<IncidentDto> verifiedForMap() {
        return incidents.findByStatusOrderByCreatedAtDesc(IncidentStatus.VERIFIED).stream()
                .map(IncidentDto::from)
                .toList();
    }

    /** Admins see all pending reports; a volunteer sees only pending reports in their own area. */
    @Transactional(readOnly = true)
    public List<Incident> pendingFor(AppUser actor) {
        if (AreaAccess.isAdmin(actor)) {
            return incidents.findByStatusOrderByCreatedAtDesc(IncidentStatus.PENDING);
        }
        if (actor.getArea() == null) return List.of();
        return incidents.findByStatusAndAreaIdOrderByCreatedAtDesc(IncidentStatus.PENDING, actor.getArea().getId());
    }

    @Transactional(readOnly = true)
    public List<Incident> mine(String username) {
        return incidents.findByReportedByOrderByCreatedAtDesc(username);
    }

    /**
     * Verify or reject a PENDING report. The reviewer must manage the report's area.
     * A report that was already reviewed cannot be changed.
     */
    @Transactional
    public void review(Long id, boolean approve, AppUser reviewer) {
        Incident i = incidents.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found"));
        if (!AreaAccess.canManage(reviewer, i.getArea())) {
            throw new AccessDeniedException("This report belongs to another area");
        }
        if (i.getStatus() != IncidentStatus.PENDING) {
            throw new IllegalStateException("This report has already been reviewed");
        }
        i.setStatus(approve ? IncidentStatus.VERIFIED : IncidentStatus.REJECTED);
        i.setReviewedBy(reviewer.getUsername());
        i.setReviewedAt(LocalDateTime.now());
        incidents.save(i);
    }
}
