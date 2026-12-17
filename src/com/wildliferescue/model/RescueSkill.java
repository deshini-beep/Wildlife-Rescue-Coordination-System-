package com.wildliferescue.model;


public enum RescueSkill {

    HEIGHT_RESCUE("Height rescue"),
    WATER_RESCUE("Water rescue"),
    CONFINED_SPACE_RESCUE("Confined space rescue"),
    VENOMOUS_ANIMAL_HANDLING("Venomous animal handling"),
    LARGE_ANIMAL_HANDLING("Large animal handling"),
    VETERINARY_FIRST_AID("Veterinary first aid");

    private final String displayName;

    RescueSkill(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }


    public static RescueSkill fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Rescue skill cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase().replace(' ', '_');
        for (RescueSkill skill : values()) {
            if (skill.name().equals(cleaned)) {
                return skill;
            }
        }
        throw new IllegalArgumentException("Invalid rescue skill: '" + text.trim()
                + "'. Valid skills are: HEIGHT_RESCUE, WATER_RESCUE, CONFINED_SPACE_RESCUE, "
                + "VENOMOUS_ANIMAL_HANDLING, LARGE_ANIMAL_HANDLING, VETERINARY_FIRST_AID.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}