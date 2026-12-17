package com.wildliferescue.service;

import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.exception.TeamAssignmentException;
import com.wildliferescue.model.Equipment;
import com.wildliferescue.model.RescueIncident;
import com.wildliferescue.model.RescueSkill;
import com.wildliferescue.model.RescueTeam;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;


public class TeamMatcher {

    public static final int SAME_AREA_POINTS = 50;
    public static final int POINTS_PER_FREE_SLOT = 10;


    public List<RescueTeam> findSuitableTeams(RescueIncident incident, Collection<RescueTeam> teams) {
        if (incident == null || teams == null) {
            throw new InvalidDataException("An incident and a list of teams are needed to find a match.");
        }

        List<RescueTeam> suitable = new ArrayList<>();
        for (RescueTeam team : teams) {
            if (isSuitable(team, incident)) {
                suitable.add(team);
            }
        }

        // Sort by match score, highest first
        suitable.sort((teamA, teamB) ->
                Integer.compare(matchScore(teamB, incident), matchScore(teamA, incident)));
        return suitable;
    }


    public boolean isSuitable(RescueTeam team, RescueIncident incident) {
        return findProblem(team, incident) == null;
    }

    public void validateAssignment(RescueTeam team, RescueIncident incident) {
        String problem = findProblem(team, incident);
        if (problem != null) {
            throw new TeamAssignmentException("Cannot assign team " + team.getTeamId() + " to incident "
                    + incident.getIncidentId() + ": " + problem);
        }
    }


    public int matchScore(RescueTeam team, RescueIncident incident) {
        int score = 0;
        if (incident.getLocation().isInArea(team.getBaseArea())) {
            score = score + SAME_AREA_POINTS;
        }
        int freeSlots = team.getMaxSimultaneousIncidents() - team.getCurrentWorkload();
        score = score + freeSlots * POINTS_PER_FREE_SLOT;
        return score;
    }


    private String findProblem(RescueTeam team, RescueIncident incident) {
        if (team == null || incident == null) {
            throw new InvalidDataException("A team and an incident are both required.");
        }

        // 1. Animal type
        if (!team.canHandle(incident.getAnimal().getType())) {
            return "the team does not handle " + incident.getAnimal().getType() + " rescues.";
        }

        // 2. Skills
        if (!team.hasAllSkills(incident.getRequiredSkills())) {
            Set<RescueSkill> missingSkills = EnumSet.noneOf(RescueSkill.class);
            for (RescueSkill skill : incident.getRequiredSkills()) {
                if (!team.getSkills().contains(skill)) {
                    missingSkills.add(skill);
                }
            }
            return "the team is missing the required skill(s): " + missingSkills + ".";
        }

        // 3. Equipment
        if (!team.hasAllEquipment(incident.getRequiredEquipment())) {
            Set<Equipment> missing = team.getMissingEquipment(incident.getRequiredEquipment());
            return "the team is missing the required equipment: " + missing + ".";
        }

        // 4. Availability and workload
        if (!team.getStatus().isOnDuty()) {
            return "the team is unavailable.";
        }
        if (!team.hasCapacity()) {
            return "the team is already at its maximum of "
                    + team.getMaxSimultaneousIncidents() + " incident(s).";
        }

        return null;
    }
}