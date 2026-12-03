package com.brighton.locator.repository;

import com.brighton.locator.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findAllByOrderByCreatedAtDesc();
    List<Alert> findByAreaIdOrderByCreatedAtDesc(Long areaId);
    List<Alert> findByActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime now);
}
