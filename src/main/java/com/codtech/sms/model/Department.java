package com.codtech.sms.model;

/**
 * Supported academic departments for student enrollment.
 */
public enum Department {
    CSE("Computer Science and Engineering", "CSE"),
    IT("Information Technology", "IT"),
    ECE("Electronics and Communication Engineering", "ECE"),
    EEE("Electrical and Electronics Engineering", "EEE"),
    MECH("Mechanical Engineering", "MECH");

    private final String fullName;
    private final String shortCode;

    Department(String fullName, String shortCode) {
        this.fullName = fullName;
        this.shortCode = shortCode;
    }

    public String getFullName() {
        return fullName;
    }

    public String getShortCode() {
        return shortCode;
    }
}
