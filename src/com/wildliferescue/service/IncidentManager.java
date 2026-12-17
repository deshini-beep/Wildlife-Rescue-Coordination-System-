package com.wildliferescue.service;

import com.wildliferescue.exception.DuplicateIncidentException;
import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.exception.TeamAssignmentException;
import com.wildliferescue.model.Animal;
import com.wildliferescue.model.Equipment;
import com.wildliferescue.model.IncidentStatus;
import com.wildliferescue.model.Location;
import com.wildliferescue.model.Reporter;
import com.wildliferescue.model.RescueIncident;
import com.wildliferescue.model.RescueSkill;
import com.wildliferescue.model.RescueTeam;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class IncidentManager {

    private final Map<String, RescueIncident> incidents;
    private final Map<String, RescueTeam> teams;
    private final PriorityCalculator priorityCalculator;
    private final TeamMatcher teamMatcher;
    private int lastIncidentNumber;

    public IncidentManager() {
        this.incidents = new LinkedHashMap<>();
        this.teams = new LinkedHashMap<>();
        this.priorityCalculator = new PriorityCalculator();
        this.teamMatcher = new TeamMatcher();
        this.lastIncidentNumber = 0;
    }

    public PriorityCalculator getPriorityCalculator() {
        return priorityCalculator;
    }

    public TeamMatcher getTeamMatcher() {
        return teamMatcher;
    }


    // Teams


    public synchronized void registerTeam(RescueTeam team) {
        if (team == null) {
            throw new InvalidDataException("Cannot register an empty team.");
        }
        if (teams.containsKey(team.getTeamId())) {
            throw new InvalidDataException("A team with ID " + team.getTeamId() + " already exists.");
        }
        teams.put(team.getTeamId(), team);
    }


    public synchronized RescueTeam findTeam(String teamId) {
        if (teamId == null || teamId.isBlank()) {
            throw new InvalidDataException("Please enter a team ID.");
        }
        RescueTeam team = teams.get(teamId.trim().toUpperCase());
        if (team == null) {
            throw new InvalidDataException("No team found with ID " + teamId.trim() + ".");
        }
        return team;
    }


    public synchronized List<RescueTeam> getAllTeams() {
        return new ArrayList<>(teams.values());
    }


    // Incidents: reporting and loading

    private synchronized String generateIncidentId() {
        lastIncidentNumber++;
        return String.format("INC-%04d", lastIncidentNumber);
    }


    public synchronized RescueIncident reportIncident(Animal animal, Location location,
                                                      boolean immediateDanger,
                                                      Set<RescueSkill> requiredSkills,
                                                      Set<Equipment> requiredEquipment,
                                                      Reporter reporter) {
        String id = generateIncidentId();
        RescueIncident incident;
        try {
            incident = new RescueIncident(id, animal, location, immediateDanger,
                    requiredSkills, requiredEquipment, reporter);
        } catch (InvalidDataException e) {
            lastIncidentNumber--;   // the report was invalid, so give the ID back
            throw e;
        }
        priorityCalculator.assess(incident);
        return incident;
    }


    public synchronized void addIncident(RescueIncident incident) {
        if (incident == null) {
            throw new InvalidDataException("Cannot add an empty incident.");
        }
        String id = incident.getIncidentId();
        if (incidents.containsKey(id)) {
            throw new DuplicateIncidentException(id);
        }

        // Restore the team's workload for incidents that are still being worked on
        if (incident.isOpen() && incident.getAssignedTeamId() != null) {
            RescueTeam team = findTeam(incident.getAssignedTeamId());
            team.assignIncident(id);
        }

        incidents.put(id, incident);

        // Make sure new IDs continue after the highest loaded one
        int number = Integer.parseInt(id.substring(4));
        if (number > lastIncidentNumber) {
            lastIncidentNumber = number;
        }
    }


    // Incidents: finding and listing


    public synchronized RescueIncident findIncident(String incidentId) {
        if (incidentId == null || incidentId.isBlank()) {
            throw new InvalidDataException("Please enter an incident ID.");
        }
        RescueIncident incident = incidents.get(incidentId.trim().toUpperCase());
        if (incident == null) {
            throw new InvalidDataException("No incident found with ID " + incidentId.trim() + ".");
        }
        return incident;
    }


    public synchronized List<RescueIncident> getAllIncidents() {
        List<RescueIncident> list = new ArrayList<>(incidents.values());
        Collections.sort(list);   // uses RescueIncident.compareTo()
        return list;
    }


    public synchronized List<RescueIncident> getUnassignedIncidents() {
        List<RescueIncident> list = new ArrayList<>();
        for (RescueIncident incident : incidents.values()) {
            IncidentStatus status = incident.getStatus();
            if (status == IncidentStatus.REPORTED || status == IncidentStatus.PENDING_ASSIGNMENT) {
                list.add(incident);
            }
        }
        Collections.sort(list);
        return list;
    }


    public synchronized List<RescueIncident> getOpenIncidents() {
        List<RescueIncident> list = new ArrayList<>();
        for (RescueIncident incident : incidents.values()) {
            if (incident.isOpen()) {
                list.add(incident);
            }
        }
        Collections.sort(list);
        return list;
    }


    public synchronized List<RescueIncident> getCompletedIncidents() {
        List<RescueIncident> list = new ArrayList<>();
        for (RescueIncident incident : incidents.values()) {
            if (!incident.isOpen()) {
                list.add(incident);
            }
        }
        return list;
    }


    // Team assignment

    public synchronized List<RescueTeam> findSuitableTeams(String incidentId) {
        RescueIncident incident = findIncident(incidentId);
        return teamMatcher.findSuitableTeams(incident, teams.values());
    }


    public synchronized void assignTeam(String incidentId, String teamId) {
        RescueIncident incident = findIncident(incidentId);
        RescueTeam team = findTeam(teamId);

        if (!incident.getStatus().canMoveTo(IncidentStatus.ASSIGNED)) {
            throw new TeamAssignmentException("Incident " + incident.getIncidentId()
                    + " is " + incident.getStatus() + " and cannot be assigned a team.");
        }
        teamMatcher.validateAssignment(team, incident);


        team.assignIncident(incident.getIncidentId());
        incident.assignTeam(team.getTeamId());
    }


    public synchronized RescueTeam autoAssign(String incidentId) {
        RescueIncident incident = findIncident(incidentId);
        List<RescueTeam> suitable = findSuitableTeams(incidentId);

        if (suitable.isEmpty()) {
            if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
                incident.markPendingAssignment();
            }
            return null;
        }

        RescueTeam best = suitable.get(0);
        assignTeam(incidentId, best.getTeamId());
        return best;
    }


    // Status updates

    public synchronized void startRescue(String incidentId) {
        findIncident(incidentId).startRescue();
    }


    public synchronized void completeIncident(String incidentId) {
        RescueIncident incident = findIncident(incidentId);
        String teamId = incident.getAssignedTeamId();
        incident.complete();                       // throws if not In Progress
        findTeam(teamId).releaseIncident(incident.getIncidentId());
    }


    public synchronized void withdrawTeam(String incidentId) {
        RescueIncident incident = findIncident(incidentId);
        if (incident.getStatus() != IncidentStatus.ASSIGNED) {
            throw new TeamAssignmentException("Incident " + incident.getIncidentId() + " is "
                    + incident.getStatus() + ", so there is no assigned team to withdraw.");
        }
        String teamId = incident.getAssignedTeamId();
        incident.markPendingAssignment();
        findTeam(teamId).releaseIncident(incident.getIncidentId());
    }
}