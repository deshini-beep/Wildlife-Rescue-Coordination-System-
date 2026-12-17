package com.wildliferescue.service;

import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.model.PriorityLevel;
import com.wildliferescue.model.RescueIncident;


public class PriorityCalculator {

    public static final int DANGER_POINTS = 30;
    public static final int MAX_ANIMAL_POINTS = 15;


    public int calculateScore(RescueIncident incident) {
        if (incident == null) {
            throw new InvalidDataException("Cannot calculate priority: no incident given.");
        }
        int score = conditionPoints(incident)
                + dangerPoints(incident)
                + animalCountPoints(incident)
                + locationPoints(incident);

        // Safety net: never go above the maximum
        if (score > PriorityLevel.MAX_SCORE) {
            score = PriorityLevel.MAX_SCORE;
        }
        return score;
    }


    public PriorityLevel assess(RescueIncident incident) {
        int score = calculateScore(incident);
        incident.setPriority(score);
        return incident.getPriorityLevel();
    }


    public String explainScore(RescueIncident incident) {
        int total = calculateScore(incident);
        return "Condition " + conditionPoints(incident)
                + " + Danger " + dangerPoints(incident)
                + " + Animals " + animalCountPoints(incident)
                + " + Location " + locationPoints(incident)
                + " = " + total + " (" + PriorityLevel.fromScore(total) + ")";
    }

    //  One private method per factor


    private int conditionPoints(RescueIncident incident) {
        return incident.getAnimal().getCondition().getSeverityScore();
    }


    private int dangerPoints(RescueIncident incident) {
        if (incident.isImmediateDanger()) {
            return DANGER_POINTS;
        }
        return 0;
    }


    private int animalCountPoints(RescueIncident incident) {
        int count = incident.getAnimal().getCount();
        if (count >= 10) {
            return MAX_ANIMAL_POINTS;
        } else if (count >= 4) {
            return 10;
        } else if (count >= 2) {
            return 5;
        } else {
            return 0;
        }
    }


    private int locationPoints(RescueIncident incident) {
        return incident.getLocation().getEnvironment().getRiskScore();
    }
}