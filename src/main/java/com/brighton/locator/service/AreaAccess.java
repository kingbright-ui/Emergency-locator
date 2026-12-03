package com.brighton.locator.service;

import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.model.Role;

/** Single place that decides who may manage things in which area. */
public final class AreaAccess {

    private AreaAccess() {}

    public static boolean isAdmin(AppUser actor) {
        return actor != null && actor.getRole() == Role.ADMIN;
    }

    /** Admins manage every area; a volunteer manages only the area assigned to them. */
    public static boolean canManage(AppUser actor, Area area) {
        if (actor == null || area == null) return false;
        if (isAdmin(actor)) return true;
        return actor.getRole() == Role.VOLUNTEER
                && actor.getArea() != null
                && actor.getArea().getId() != null
                && actor.getArea().getId().equals(area.getId());
    }

    /** Text shown at the top of the manage and review pages. */
    public static String scopeLabel(AppUser actor) {
        if (isAdmin(actor)) return "Showing: all areas";
        if (actor == null || actor.getArea() == null) {
            return "No area is assigned to your account yet. Ask an administrator to assign one.";
        }
        return "Showing: " + actor.getArea().getName() + " only";
    }
}
