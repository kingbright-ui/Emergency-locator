package com.brighton.locator.repository;

import com.brighton.locator.model.Incident;
import com.brighton.locator.model.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByStatusOrderByCreatedAtDesc(IncidentStatus status);
    List<Incident> findByStatusAndAreaIdOrderByCreatedAtDesc(IncidentStatus status, Long areaId);
    List<Incident> findByReportedByOrderByCreatedAtDesc(String reportedBy);
}
