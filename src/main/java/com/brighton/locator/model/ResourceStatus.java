package com.brighton.locator.model;

public enum ResourceStatus {
    OPEN("Open"),
    FULL("Full"),
    CLOSED("Closed");

    private final String label;

    ResourceStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
