package com.brighton.locator.service;

import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.model.Incident;
import com.brighton.locator.model.IncidentStatus;
import com.brighton.locator.model.Role;
import com.brighton.locator.repository.AreaRepository;
import com.brighton.locator.repository.IncidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Enables Mockito annotations (@Mock, @InjectMocks) in JUnit 5
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    // Creates a mock instance of IncidentRepository
    @Mock
    private IncidentRepository incidents;

    // Creates a mock instance of AreaRepository
    @Mock
    private AreaRepository areas;

    // Creates an instance of IncidentService and injects the mocks above into it
    @InjectMocks
    private IncidentService service;

    // Helper method to create a dummy Area object with a specific ID
    private static Area area(long id) {
        Area a = new Area("Area " + id);
        a.setId(id);
        return a;
    }

    // Helper method to create a dummy AppUser with admin role
    private static AppUser admin() {
        AppUser u = new AppUser();
        u.setUsername("admin");
        u.setRole(Role.ADMIN);
        return u;
    }

    // Helper method to create a dummy AppUser with volunteer role in a specific area
    private static AppUser volunteerIn(long areaId) {
        AppUser u = new AppUser();
        u.setUsername("volunteer1");
        u.setRole(Role.VOLUNTEER);
        u.setArea(area(areaId));
        return u;
    }

    // Helper method to create a dummy Incident with PENDING status in a specific area
    private static Incident pendingIn(long areaId) {
        Incident i = new Incident();
        i.setArea(area(areaId));
        return i;
    }

    // Test case to verify that an admin can review a pending incident and mark it as verified
    @Test
    void adminVerifyingPendingReportMarksItVerified() {
        Incident i = pendingIn(1);
        when(incidents.findById(1L)).thenReturn(Optional.of(i));

        service.review(1L, true, admin());

        assertEquals(IncidentStatus.VERIFIED, i.getStatus());
        assertEquals("admin", i.getReviewedBy());
        assertNotNull(i.getReviewedAt());
        verify(incidents).save(i);
    }

    // Test case to verify that a volunteer can review a pending incident in their own area and mark it as rejected
    @Test
    void volunteerCanReviewReportInOwnArea() {
        Incident i = pendingIn(1);
        when(incidents.findById(2L)).thenReturn(Optional.of(i));

        service.review(2L, false, volunteerIn(1));

        assertEquals(IncidentStatus.REJECTED, i.getStatus());
        assertEquals("volunteer1", i.getReviewedBy());
    }

    // Test case to verify that a volunteer cannot review a pending incident in another area
    @Test
    void volunteerCannotReviewReportInAnotherArea() {
        Incident i = pendingIn(2);
        when(incidents.findById(3L)).thenReturn(Optional.of(i));

        assertThrows(AccessDeniedException.class, () -> service.review(3L, true, volunteerIn(1)));
        assertEquals(IncidentStatus.PENDING, i.getStatus()); // Status should remain PENDING since the review was denied
        verify(incidents, never()).save(any());
    }

    // Test case to verify that an already reviewed incident cannot be reviewed again
    @Test
    void alreadyReviewedReportCannotBeReviewedAgain() {
        Incident i = pendingIn(1);
        i.setStatus(IncidentStatus.VERIFIED);
        when(incidents.findById(4L)).thenReturn(Optional.of(i));

        assertThrows(IllegalStateException.class, () -> service.review(4L, false, admin()));
        verify(incidents, never()).save(any());
    }

    // Test case to verify that attempting to review a non-existent incident throws an exception
    @Test
    void unknownReportThrows() {
        when(incidents.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.review(99L, true, admin()));
    }
}