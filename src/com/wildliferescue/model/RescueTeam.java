package com.wildliferescue.model;

import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.exception.TeamAssignmentException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;


public class RescueTeam {



    private final String teamId;
    private final String teamName;
    private final String baseArea;
    private final List<TeamMember> members;
    private final Set<AnimalType> animalTypes;
    private final Set<RescueSkill> skills;
    private final Set<Equipment> equipment;
    private final int maxSimultaneousIncidents;
    private final List<String> activeIncidentIds;
    private TeamStatus status;

    //  Constructor


    public RescueTeam(String teamId, String teamName, String baseArea,
                      List<TeamMember> members, Set<AnimalType> animalTypes,
                      Set<RescueSkill> skills, Set<Equipment> equipment,
                      int maxSimultaneousIncidents) {

        if (teamId == null || teamId.isBlank()) {
            throw new InvalidDataException("Team ID is required.");
        }
        String cleanedId = teamId.trim().toUpperCase();
        if (!cleanedId.matches("T\\d+")) {
            throw new InvalidDataException("Invalid team ID: '" + teamId.trim()
                    + "'. IDs must be the letter T followed by numbers, e.g. T001.");
        }
        if (teamName == null || teamName.isBlank()) {
            throw new InvalidDataException("Team name is required for team " + cleanedId + ".");
        }
        if (baseArea == null || baseArea.isBlank()) {
            throw new InvalidDataException("Base area is required for team " + cleanedId + ".");
        }
        if (members == null || members.isEmpty()) {
            throw new InvalidDataException("Team " + cleanedId + " must have at least one member.");
        }
        if (animalTypes == null || animalTypes.isEmpty()) {
            throw new InvalidDataException("Team " + cleanedId
                    + " must be able to handle at least one animal type.");
        }
        if (maxSimultaneousIncidents < 1) {
            throw new InvalidDataException("Team " + cleanedId
                    + " must be able to handle at least 1 incident at a time.");
        }

        this.teamId = cleanedId;
        this.teamName = teamName.trim();
        this.baseArea = baseArea.trim();
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;


        this.members = new ArrayList<>(members);

        this.animalTypes = EnumSet.noneOf(AnimalType.class);
        this.animalTypes.addAll(animalTypes);

        this.skills = EnumSet.noneOf(RescueSkill.class);
        if (skills != null) {
            this.skills.addAll(skills);
        }

        this.equipment = EnumSet.noneOf(Equipment.class);
        if (equipment != null) {
            this.equipment.addAll(equipment);
        }

        this.activeIncidentIds = new ArrayList<>();
        this.status = TeamStatus.AVAILABLE;
    }

    //  Getters

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getBaseArea() {
        return baseArea;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public TeamStatus getStatus() {
        return status;
    }


    public List<TeamMember> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public Set<AnimalType> getAnimalTypes() {
        return Collections.unmodifiableSet(animalTypes);
    }

    public Set<RescueSkill> getSkills() {
        return Collections.unmodifiableSet(skills);
    }

    public Set<Equipment> getEquipment() {
        return Collections.unmodifiableSet(equipment);
    }

    public List<String> getActiveIncidentIds() {
        return Collections.unmodifiableList(activeIncidentIds);
    }

    //  Capability checks


    public boolean canHandle(AnimalType type) {
        return animalTypes.contains(type);
    }


    public boolean hasAllSkills(Set<RescueSkill> requiredSkills) {
        return skills.containsAll(requiredSkills);
    }


    public boolean hasAllEquipment(Set<Equipment> requiredEquipment) {
        return equipment.containsAll(requiredEquipment);
    }


    public Set<Equipment> getMissingEquipment(Set<Equipment> requiredEquipment) {
        Set<Equipment> missing = EnumSet.noneOf(Equipment.class);
        for (Equipment item : requiredEquipment) {
            if (!equipment.contains(item)) {
                missing.add(item);
            }
        }
        return missing;
    }

    //  Workload


    public int getCurrentWorkload() {
        return activeIncidentIds.size();
    }


    public boolean hasCapacity() {
        return getCurrentWorkload() < maxSimultaneousIncidents;
    }


    public boolean canTakeIncident() {
        return status.isOnDuty() && hasCapacity();
    }


    public void assignIncident(String incidentId) {
        if (!status.isOnDuty()) {
            throw new TeamAssignmentException("Team " + teamId + " is unavailable and cannot be assigned.");
        }
        if (!hasCapacity()) {
            throw new TeamAssignmentException("Team " + teamId + " is already handling the maximum of "
                    + maxSimultaneousIncidents + " incident(s).");
        }
        if (activeIncidentIds.contains(incidentId)) {
            throw new TeamAssignmentException("Incident " + incidentId
                    + " is already assigned to team " + teamId + ".");
        }
        activeIncidentIds.add(incidentId);
        status = TeamStatus.ASSIGNED;
    }


    public void releaseIncident(String incidentId) {
        if (!activeIncidentIds.remove(incidentId)) {
            throw new InvalidDataException("Team " + teamId
                    + " is not working on incident " + incidentId + ".");
        }
        if (activeIncidentIds.isEmpty() && status == TeamStatus.ASSIGNED) {
            status = TeamStatus.AVAILABLE;
        }
    }

    //  Duty status


    public void markUnavailable() {
        if (!activeIncidentIds.isEmpty()) {
            throw new TeamAssignmentException("Team " + teamId + " cannot go off duty while it has "
                    + getCurrentWorkload() + " active incident(s).");
        }
        status = TeamStatus.UNAVAILABLE;
    }


    public void markOnDuty() {
        if (activeIncidentIds.isEmpty()) {
            status = TeamStatus.AVAILABLE;
        } else {
            status = TeamStatus.ASSIGNED;
        }
    }


    @Override
    public String toString() {
        return teamId + " " + teamName + " [" + status + ", " + getCurrentWorkload() + "/"
                + maxSimultaneousIncidents + " incidents, base: " + baseArea + "]";
    }
}