package com.brighton.locator.model;

public enum IncidentType {
    BLOCKED_ROAD("Blocked road"),
    FLOODING("Flooding"),
    FIRE("Fire"),
    NEED_SHELTER("Family needing shelter"),
    NEED_FOOD_WATER("Need for food or water"),
    NEED_MEDICAL("Need for medical help"),
    OTHER("Other");

    private final String label;

    IncidentType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
