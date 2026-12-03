package com.brighton.locator.model;

public enum IncidentStatus {
    PENDING("Pending review"),
    VERIFIED("Verified"),
    REJECTED("Rejected");

    private final String label;

    IncidentStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
