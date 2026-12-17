package com.wildliferescue.exception;


public class DuplicateIncidentException extends RescueSystemException {

    public DuplicateIncidentException(String incidentId) {
        super("An incident with ID " + incidentId + " already exists.");
    }
}