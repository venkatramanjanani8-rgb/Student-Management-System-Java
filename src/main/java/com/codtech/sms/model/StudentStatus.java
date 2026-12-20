package com.codtech.sms.model;

/**
 * Represents the simplified lifecycle status of a student record.
 */
public enum StudentStatus {
    ACTIVE("Active", "status-active"),
    GRADUATED("Graduated", "status-graduated"),
    ON_HOLD("On Hold", "status-on-hold");

    private final String displayName;
    private final String cssClass;

    StudentStatus(String displayName, String cssClass) {
        this.displayName = displayName;
        this.cssClass = cssClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCssClass() {
        return cssClass;
    }
}
