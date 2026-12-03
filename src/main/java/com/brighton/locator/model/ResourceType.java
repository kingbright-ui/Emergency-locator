package com.brighton.locator.model;

public enum ResourceType {
    SHELTER("Shelter"),
    FIRST_AID("First-aid point"),
    FIRE_SERVICE("Fire service"),
    FOOD_WATER("Food and water point"),
    RESCUE_CONTACT("Rescue contact");

    private final String label;

    ResourceType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
