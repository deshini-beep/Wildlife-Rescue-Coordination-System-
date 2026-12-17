package com.wildliferescue.model;


public class Animal {

    public static final int MAX_ANIMAL_COUNT = 100;

    private final AnimalType type;
    private final String species;
    private final int count;
    private Condition condition;


    public Animal(AnimalType type, String species, int count, Condition condition) {
        if (type == null) {
            throw new IllegalArgumentException("Animal type is required.");
        }
        if (count < 1 || count > MAX_ANIMAL_COUNT) {
            throw new IllegalArgumentException("Number of animals must be between 1 and "
                    + MAX_ANIMAL_COUNT + ", but was " + count + ".");
        }
        this.type = type;
        if (species == null || species.isBlank()) {
            this.species = "Unknown";
        } else {
            this.species = species.trim();
        }
        this.count = count;
        setCondition(condition);
    }


    public Animal(AnimalType type, int count, Condition condition) {
        this(type, "Unknown", count, condition);
    }

    public AnimalType getType() {
        return type;
    }

    public String getSpecies() {
        return species;
    }

    public int getCount() {
        return count;
    }

    public Condition getCondition() {
        return condition;
    }


    public void setCondition(Condition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Animal condition is required.");
        }
        this.condition = condition;
    }


    @Override
    public String toString() {
        return count + " x " + type + " (" + species + ") - " + condition;
    }
}