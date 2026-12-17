package com.wildliferescue.model;

public enum TeamStatus {

    AVAILABLE("Available"),
    ASSIGNED("Assigned"),
    UNAVAILABLE("Unavailable");

    private final String displayName;

    TeamStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }


    public boolean isOnDuty() {
        return this != UNAVAILABLE;
    }


    public static TeamStatus fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Team status cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase();
        for (TeamStatus status : values()) {
            if (status.name().equals(cleaned)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid team status: '" + text.trim()
                + "'. Valid statuses are: AVAILABLE, ASSIGNED, UNAVAILABLE.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}