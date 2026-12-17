package com.wildliferescue.model;

public enum PriorityLevel {

    CRITICAL("Critical", 70),
    HIGH("High", 50),
    MEDIUM("Medium", 30),
    LOW("Low", 0);

    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 100;

    private final String displayName;
    private final int minimumScore;   // lowest score that still counts as this level

    PriorityLevel(String displayName, int minimumScore) {
        this.displayName = displayName;
        this.minimumScore = minimumScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMinimumScore() {
        return minimumScore;
    }

    public static PriorityLevel fromScore(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException("Invalid priority score: " + score
                    + ". Score must be between " + MIN_SCORE + " and " + MAX_SCORE + ".");
        }
        // Checked from CRITICAL downwards, so the first match is the highest level reached
        for (PriorityLevel level : values()) {
            if (score >= level.minimumScore) {
                return level;
            }
        }
        return LOW; // never reached, because LOW starts at 0
    }


    public static PriorityLevel fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Priority level cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase();
        for (PriorityLevel level : values()) {
            if (level.name().equals(cleaned)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid priority level: '" + text.trim()
                + "'. Valid levels are: CRITICAL, HIGH, MEDIUM, LOW.");
    }

    @Override
    public String toString() {
        return displayName;
    }
}