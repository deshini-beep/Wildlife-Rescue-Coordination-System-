package com.wildliferescue.model;

//Categories of animal thet rescue team handles

import com.wildliferescue.exception.InvalidDataException;

public enum AnimalType {
    BIRD ("Bird"),
    MAMMAL ("Mammal"),
    REPTILE("Reptile"),
    AMPHIBIAN("Amphibian"),
    MARINE("Marine Animal");

    private final String displayName;

    AnimalType (String displayName){
        this.displayName = displayName;
    }
    public static AnimalType fromString(String text){
        if (text == null || text.isBlank()){
            throw new InvalidDataException("Animal Type Cannot be empty.");
        }
        String cleaned = text.trim().toUpperCase();
        for(AnimalType type : values()){
            if (type.name().equals(cleaned)){
                return type;
            }
        }
        throw new InvalidDataException(
                "Invalid animal type: " + text.trim() +
                        ". Valid types are: BIRD, MAMMAL, REPTILE, AMPHIBIAN, MARINE"
        );

    }
    @Override
    public String toString(){
        return displayName;
    }

}
