package com.wildliferescue.model;


public class Location {

    private final String address;              // e.g. "Behind 12 Galle Road, near the bus stop"
    private final String area;                 // e.g. "Colombo 03"
    private final EnvironmentType environment;


    public Location(String address, String area, EnvironmentType environment) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Location is missing: please describe where the animal is.");
        }
        if (area == null || area.isBlank()) {
            throw new IllegalArgumentException("Location area is missing: please give the area or district.");
        }
        if (environment == null) {
            throw new IllegalArgumentException("Environment type is required.");
        }
        this.address = address.trim();
        this.area = area.trim();
        this.environment = environment;
    }

    public String getAddress() {
        return address;
    }

    public String getArea() {
        return area;
    }

    public EnvironmentType getEnvironment() {
        return environment;
    }


    public boolean isInArea(String otherArea) {
        if (otherArea == null) {
            return false;
        }
        return area.equalsIgnoreCase(otherArea.trim());
    }


    @Override
    public String toString() {
        return address + ", " + area + " (" + environment + ")";
    }
}