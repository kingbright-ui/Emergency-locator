package com.brighton.locator.service;

import com.brighton.locator.dto.DashboardDto;
import com.brighton.locator.model.*;
import com.brighton.locator.repository.AreaRepository;
import com.brighton.locator.repository.IncidentRepository;
import com.brighton.locator.repository.ResourceRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ResourceRepository resources;
    private final IncidentRepository incidents;
    private final AreaRepository areas;
    private final AlertService alerts;

    public DashboardService(ResourceRepository resources, IncidentRepository incidents,
                            AreaRepository areas, AlertService alerts) {
        this.resources = resources;
        this.incidents = incidents;
        this.areas = areas;
        this.alerts = alerts;
    }

    @Transactional(readOnly = true)
    public DashboardDto build() {
        List<Area> areaList = areas.findAll(Sort.by("name"));
        List<EmergencyResource> rs = resources.findAll();
        List<Incident> is = incidents.findAll();

        Map<Long, Long> resPerArea = rs.stream()
                .collect(Collectors.groupingBy(r -> r.getArea().getId(), Collectors.counting()));
        Map<Long, Long> verifiedPerArea = is.stream()
                .filter(i -> i.getStatus() == IncidentStatus.VERIFIED)
                .collect(Collectors.groupingBy(i -> i.getArea().getId(), Collectors.counting()));
        Map<Long, Long> pendingPerArea = is.stream()
                .filter(i -> i.getStatus() == IncidentStatus.PENDING)
                .collect(Collectors.groupingBy(i -> i.getArea().getId(), Collectors.counting()));

        Function<Map<Long, Long>, List<Integer>> perArea = m -> areaList.stream()
                .map(a -> m.getOrDefault(a.getId(), 0L).intValue())
                .toList();

        Map<String, Integer> incidentsByType = new LinkedHashMap<>();
        for (IncidentType t : IncidentType.values()) {
            int n = (int) is.stream()
                    .filter(i -> i.getType() == t && i.getStatus() != IncidentStatus.REJECTED)
                    .count();
            incidentsByType.put(t.getLabel(), n);
        }

        Map<String, Integer> resourcesByType = new LinkedHashMap<>();
        for (ResourceType t : ResourceType.values()) {
            resourcesByType.put(t.getLabel(), (int) rs.stream().filter(r -> r.getType() == t).count());
        }

        return new DashboardDto(
                rs.size(),
                (int) rs.stream().filter(r -> r.getStatus() == ResourceStatus.OPEN).count(),
                (int) rs.stream().filter(r -> r.getStatus() == ResourceStatus.FULL).count(),
                (int) rs.stream().filter(r -> r.getStatus() == ResourceStatus.CLOSED).count(),
                (int) is.stream().filter(i -> i.getStatus() == IncidentStatus.PENDING).count(),
                (int) is.stream().filter(i -> i.getStatus() == IncidentStatus.VERIFIED).count(),
                alerts.activeForPublic().size(),
                areaList.stream().map(Area::getName).toList(),
                perArea.apply(resPerArea),
                perArea.apply(verifiedPerArea),
                perArea.apply(pendingPerArea),
                incidentsByType,
                resourcesByType);
    }
}
