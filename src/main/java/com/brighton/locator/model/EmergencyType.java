package com.brighton.locator.model;

public enum EmergencyType {
    FLOOD("Flood"),
    FIRE("Fire"),
    GENERAL("All emergencies");

    private final String label;

    EmergencyType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
