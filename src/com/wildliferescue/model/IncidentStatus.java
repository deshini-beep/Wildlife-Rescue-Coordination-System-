package com.wildliferescue.model;


public enum IncidentStatus {

    REPORTED("Reported"),
    PENDING_ASSIGNMENT("Pending Assignment"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String displayName;

    IncidentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }


    public boolean canMoveTo(IncidentStatus next) {
        return switch (this) {
            case REPORTED -> next == ASSIGNED || next == PENDING_ASSIGNMENT;
            case PENDING_ASSIGNMENT -> next == ASSIGNED;
            case ASSIGNED -> next == IN_PROGRESS || next == PENDING_ASSIGNMENT;
            case IN_PROGRESS -> next == COMPLETED;
            case COMPLETED -> false;
        };
    }

    public static IncidentStatus fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Incident status cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase().replace(' ', '_');
        for (IncidentStatus status : values()) {
            if (status.name().equals(cleaned)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid incident status: '" + text.trim()
                + "'. Valid statuses are: REPORTED, PENDING_ASSIGNMENT, ASSIGNED, IN_PROGRESS, COMPLETED.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}