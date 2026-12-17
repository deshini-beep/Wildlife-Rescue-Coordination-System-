package com.wildliferescue.model;


public enum Equipment {

    CLIMBING_GEAR("Climbing gear"),
    LADDER("Ladder"),
    ANIMAL_CARRIER("Animal carrier"),
    CATCH_NET("Catch net"),
    SNAKE_HOOK("Snake hook"),
    RESCUE_BOAT("Rescue boat"),
    FIRST_AID_KIT("First aid kit");

    private final String displayName;

    Equipment(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }


    public static Equipment fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Equipment name cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase().replace(' ', '_');
        for (Equipment item : values()) {
            if (item.name().equals(cleaned)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Invalid equipment: '" + text.trim()
                + "'. Valid equipment is: CLIMBING_GEAR, LADDER, ANIMAL_CARRIER, CATCH_NET, "
                + "SNAKE_HOOK, RESCUE_BOAT, FIRST_AID_KIT.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}