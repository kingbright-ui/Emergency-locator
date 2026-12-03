package com.brighton.locator.repository;

import com.brighton.locator.model.EmergencyResource;
import com.brighton.locator.model.ResourceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResourceRepository extends JpaRepository<EmergencyResource, Long> {
    List<EmergencyResource> findByStatusNot(ResourceStatus status);
    List<EmergencyResource> findAllByOrderByLastUpdatedDesc();
    List<EmergencyResource> findByAreaIdOrderByLastUpdatedDesc(Long areaId);
}
