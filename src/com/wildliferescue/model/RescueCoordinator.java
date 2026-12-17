package com.wildliferescue.model;


public class RescueCoordinator extends Person {

    private final String coordinatorId;   // e.g. "C001"


    public RescueCoordinator(String coordinatorId, String name, String phone, String email) {
        super(name, phone, email);

        if (coordinatorId == null || coordinatorId.isBlank()) {
            throw new IllegalArgumentException("Coordinator ID is required.");
        }
        String cleanedId = coordinatorId.trim().toUpperCase();
        if (!cleanedId.matches("C\\d+")) {
            throw new IllegalArgumentException("Invalid coordinator ID: '" + coordinatorId.trim()
                    + "'. IDs must be the letter C followed by numbers, e.g. C001.");
        }
        this.coordinatorId = cleanedId;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }


    @Override
    public String getRole() {
        return "Rescue Coordinator";
    }
}