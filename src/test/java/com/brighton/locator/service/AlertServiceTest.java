// Declares the package for this test class
package com.brighton.locator.service;

// Import DTOs, domain models, and repositories used in the tests
import com.brighton.locator.dto.AlertForm;
import com.brighton.locator.model.Alert;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.model.Role;
import com.brighton.locator.repository.AlertRepository;
import com.brighton.locator.repository.AreaRepository;

// Import JUnit 5, Mockito, and Spring Security classes
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

// Import standard Java time and Optional utilities
import java.time.LocalDateTime;
import java.util.Optional;

// Import static assertion and Mockito helper methods
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Enables Mockito annotations (@Mock, @InjectMocks) in JUnit 5
@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    // Creates a mock instance of AlertRepository
    @Mock
    private AlertRepository alerts;

    // Creates a mock instance of AreaRepository
    @Mock
    private AreaRepository areas;

    // Creates an instance of AlertService and injects the mocks above into it
    @InjectMocks
    private AlertService service;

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

    // Helper method to create a dummy AlertForm with a specific area ID and duration in hours
    private static AlertForm form(Long areaId, int hours) {
        AlertForm f = new AlertForm();
        f.setTitle("  River rising  "); // Intentionally includes extra whitespace to test trimming
        f.setMessage("Move to higher ground.");
        f.setAreaId(areaId);
        f.setHours(hours);
        return f;
    }

    // Test case to verify that an admin can publish an alert for all areas
    @Test
    void adminCanPublishForAllAreas() {
        // Mock the save method of the alerts repository to return the alert passed to it
        when(alerts.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        // Call the publish method of the service with a form for all areas and an admin user
        Alert a = service.publish(form(null, 24), admin());

        // Verify that the alert has no specific area, has the correct title, was created by the admin, and is active
        assertNull(a.getArea());
        assertEquals("River rising", a.getTitle());
        assertEquals("admin", a.getCreatedBy());
        assertTrue(a.isActive());
    }

    // Test case to verify that a volunteer cannot publish an alert for all areas
    @Test
    void volunteerCannotPublishForAllAreas() {
        // Attempt to publish an alert for all areas as a volunteer and expect an AccessDeniedException
        assertThrows(AccessDeniedException.class, () -> service.publish(form(null, 24), volunteerIn(1)));

        // Verify that the save method of the alerts repository was never called
        verify(alerts, never()).save(any());
    }

    // Test case to verify that a volunteer can publish an alert for their own area
    @Test
    void volunteerCanPublishForOwnArea() {
        // Mock the findById method of the areas repository to return an area with ID 1
        when(areas.findById(1L)).thenReturn(Optional.of(area(1)));
        when(alerts.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        // Call the publish method of the service with a form for area 1 and a volunteer in area 1
        Alert a = service.publish(form(1L, 24), volunteerIn(1));

        // Verify that the alert has the correct area ID
        assertEquals(1L, a.getArea().getId());
    }


    // Test case to verify that a volunteer cannot publish an alert for another area
    @Test
    void volunteerCannotPublishForAnotherArea() {
        // Mock the findById method of the areas repository to return an area with ID 2
        when(areas.findById(2L)).thenReturn(Optional.of(area(2)));

        // Attempt to publish an alert for area 2 as a volunteer in area 1 and expect an AccessDeniedException
        assertThrows(AccessDeniedException.class, () -> service.publish(form(2L, 24), volunteerIn(1)));
        verify(alerts, never()).save(any());
    }

    // Test case to verify that the expiry time of an alert is set correctly based on the specified number of hours
    @Test
    void expiryIsSetFromHours() {
        // Mock the save method of the alerts repository to return the alert passed to it
        when(alerts.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        // Record the current time before publishing the alert
        LocalDateTime before = LocalDateTime.now();
        Alert a = service.publish(form(null, 6), admin());

        // Verify that the expiry time of the alert is between 5 and 7 hours from the recorded time
        assertTrue(a.getExpiresAt().isAfter(before.plusHours(5)));
        assertTrue(a.getExpiresAt().isBefore(before.plusHours(7)));
    }

    // Test case to verify that a volunteer cannot deactivate an alert from another area
    @Test
    void volunteerCannotDeactivateAlertOfAnotherArea() {
        // Mock the findById method of the alerts repository to return an alert with area ID 2
        Alert other = new Alert();
        other.setArea(area(2));
        when(alerts.findById(7L)).thenReturn(Optional.of(other));

        // Attempt to deactivate the alert as a volunteer in area 1 and expect an AccessDeniedException
        assertThrows(AccessDeniedException.class, () -> service.deactivate(7L, volunteerIn(1)));

        // Verify that the alert is still active after the failed deactivation attempt
        assertTrue(other.isActive());
    }

    // Test case to verify that a volunteer cannot deactivate an alert that applies to all areas
    @Test
    void volunteerCannotDeactivateAllAreasAlert() {
        // Mock the findById method of the alerts repository to return a global alert (area == null)
        Alert global = new Alert(); // area == null
        when(alerts.findById(8L)).thenReturn(Optional.of(global));

        // Attempt to deactivate the global alert as a volunteer in area 1 and expect an AccessDeniedException
        assertThrows(AccessDeniedException.class, () -> service.deactivate(8L, volunteerIn(1)));
    }

    // Test case to verify that an admin can deactivate any alert, regardless of area
    @Test
    void adminCanDeactivateAnyAlert() {
        // Mock the findById method of the alerts repository to return an alert with area ID 2
        Alert other = new Alert();
        other.setArea(area(2));
        when(alerts.findById(9L)).thenReturn(Optional.of(other));

        // Call the deactivate method of the service with an admin user
        service.deactivate(9L, admin());

        // Verify that the alert is no longer active and that the save method of the alerts repository was called
        assertFalse(other.isActive());
        verify(alerts).save(other);
    }
}