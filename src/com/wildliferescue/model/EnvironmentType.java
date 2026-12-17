package com.wildliferescue.model;


public enum EnvironmentType {

    MAIN_ROAD("Main road", 15),
    WATERWAY("Waterway", 15),
    ROOFTOP("Rooftop / height", 12),
    CONSTRUCTION_SITE("Construction site", 12),
    DRAIN("Drain / sewer", 10),
    RESIDENTIAL("Residential area", 5),
    PARK("Park / garden", 3);

    private final String displayName;
    private final int riskScore;

    EnvironmentType(String displayName, int riskScore) {
        this.displayName = displayName;
        this.riskScore = riskScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRiskScore() {
        return riskScore;
    }


    public static EnvironmentType fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Environment type cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase().replace(' ', '_');
        for (EnvironmentType environment : values()) {
            if (environment.name().equals(cleaned)) {
                return environment;
            }
        }
        throw new IllegalArgumentException("Invalid environment type: '" + text.trim()
                + "'. Valid types are: MAIN_ROAD, WATERWAY, ROOFTOP, CONSTRUCTION_SITE, "
                + "DRAIN, RESIDENTIAL, PARK.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}