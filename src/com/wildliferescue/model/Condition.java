package com.wildliferescue.model;

public enum Condition {
    INJURED ("INJURED", 40),
    TRAPPED("Trapped",40),
    ABANDONED("Abandoned",20),
    DISPLACED("Displaced",10);

    private final String displayName;
    private final int severityScore;

    Condition(String displayName, int severityScore){
        this.displayName = displayName;
        this.severityScore = severityScore;
    }

    public String getDisplayName(){
        return displayName;
    }
    public int getSeverityScore(){
        return severityScore;
    }

    public static Condition fromString(String text){
        if (text == null || text.isBlank()){
            throw new IllegalArgumentException("Condition Cannot be empty,");
        }
        String cleaned = text.trim().toUpperCase();
        for (Condition condition : values()){
            if (condition.name().equals(cleaned)){
                return condition;
            }
        }
        throw new IllegalArgumentException("Invalid condition: '" + text.trim()
                + "'. Valid conditions are: INJURED, TRAPPED, ABANDONED, DISPLACED.");
    }
    @Override
    public String toString(){
        return displayName;
    }

}
