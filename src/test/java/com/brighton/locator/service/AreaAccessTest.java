package com.brighton.locator.service;

import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.model.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test class for the AreaAccess utility class
class AreaAccessTest {

    // Helper method to create a dummy Area object with a specific ID
    private static Area area(long id) {
        Area a = new Area("Area " + id);
        a.setId(id);
        return a;
    }

    // Helper method to create a dummy AppUser with a specific role and area
    private static AppUser user(Role role, Area area) {
        AppUser u = new AppUser();
        u.setUsername("u");
        u.setRole(role);
        u.setArea(area);
        return u;
    }

    // Test case to verify that an admin can manage any area
    @Test
    void adminCanManageAnyArea() {
        assertTrue(AreaAccess.canManage(user(Role.ADMIN, null), area(1)));
        assertTrue(AreaAccess.canManage(user(Role.ADMIN, null), area(2)));
    }

    // Test case to verify that a volunteer can manage only their own area
    @Test
    void volunteerCanManageOnlyOwnArea() {
        AppUser v = user(Role.VOLUNTEER, area(1));
        assertTrue(AreaAccess.canManage(v, area(1))); // Volunteer can manage their own area
        assertFalse(AreaAccess.canManage(v, area(2))); // Volunteer cannot manage other areas
    }

    // Test case to verify that a volunteer without an assigned area cannot manage any area
    @Test
    void volunteerWithoutAreaCanManageNothing() {
        assertFalse(AreaAccess.canManage(user(Role.VOLUNTEER, null), area(1)));
    }

    // Test case to verify that a resident cannot manage any area
    @Test
    void residentCanManageNothing() {
        assertFalse(AreaAccess.canManage(user(Role.RESIDENT, null), area(1)));
    }
}