package com.wildliferescue.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class RescueIncident implements Comparable<RescueIncident> {

    // Fields

    private final String incidentId;
    private final Animal animal;
    private final Location location;
    private final boolean immediateDanger;
    private final Set<RescueSkill> requiredSkills;
    private final Set<Equipment> requiredEquipment;
    private final Reporter reporter;
    private final LocalDateTime reportedAt;

    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private String assignedTeamId;
    private LocalDateTime completedAt;

    //  Constructors


    public RescueIncident(String incidentId, Animal animal, Location location,
                          boolean immediateDanger, Set<RescueSkill> requiredSkills,
                          Set<Equipment> requiredEquipment, Reporter reporter) {
        this(incidentId, animal, location, immediateDanger, requiredSkills, requiredEquipment,
                reporter, LocalDateTime.now(), IncidentStatus.REPORTED, null, null);
    }

    public RescueIncident(String incidentId, Animal animal, Location location,
                          boolean immediateDanger, Set<RescueSkill> requiredSkills,
                          Set<Equipment> requiredEquipment, Reporter reporter,
                          LocalDateTime reportedAt, IncidentStatus status,
                          String assignedTeamId, LocalDateTime completedAt) {

        if (incidentId == null || incidentId.isBlank()) {
            throw new IllegalArgumentException("Incident ID is required.");
        }
        String cleanedId = incidentId.trim().toUpperCase();
        if (!cleanedId.matches("INC-\\d+")) {
            throw new IllegalArgumentException("Invalid incident ID: '" + incidentId.trim()
                    + "'. IDs must look like INC-0001.");
        }
        if (animal == null) {
            throw new IllegalArgumentException("Animal details are required for incident " + cleanedId + ".");
        }
        if (location == null) {
            throw new IllegalArgumentException("Location is missing for incident " + cleanedId + ".");
        }
        if (reporter == null) {
            throw new IllegalArgumentException("Reporter details are required for incident " + cleanedId + ".");
        }
        if (reportedAt == null || status == null) {
            throw new IllegalArgumentException("Report time and status are required for incident "
                    + cleanedId + ".");
        }


        boolean hasTeam = assignedTeamId != null && !assignedTeamId.isBlank();
        boolean needsTeam = status == IncidentStatus.ASSIGNED
                || status == IncidentStatus.IN_PROGRESS
                || status == IncidentStatus.COMPLETED;
        if (needsTeam && !hasTeam) {
            throw new IllegalArgumentException("Incident " + cleanedId + " is " + status
                    + " but has no assigned team.");
        }
        if (!needsTeam && hasTeam) {
            throw new IllegalArgumentException("Incident " + cleanedId + " is " + status
                    + " and should not have an assigned team.");
        }

        this.incidentId = cleanedId;
        this.animal = animal;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.reporter = reporter;
        this.reportedAt = reportedAt;
        this.status = status;
        if (hasTeam) {
            this.assignedTeamId = assignedTeamId.trim().toUpperCase();
        } else {
            this.assignedTeamId = null;
        }
        this.completedAt = completedAt;

        this.requiredSkills = EnumSet.noneOf(RescueSkill.class);
        if (requiredSkills != null) {
            this.requiredSkills.addAll(requiredSkills);
        }
        this.requiredEquipment = EnumSet.noneOf(Equipment.class);
        if (requiredEquipment != null) {
            this.requiredEquipment.addAll(requiredEquipment);
        }

        this.priorityScore = 0;
        this.priorityLevel = null;
    }

    //  Getters

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Location getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public Set<RescueSkill> getRequiredSkills() {
        return Collections.unmodifiableSet(requiredSkills);
    }

    public Set<Equipment> getRequiredEquipment() {
        return Collections.unmodifiableSet(requiredEquipment);
    }

    public Reporter getReporter() {
        return reporter;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public String getAssignedTeamId() {
        return assignedTeamId;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    //  Priority


    public void setPriority(int score) {
        this.priorityLevel = PriorityLevel.fromScore(score);   // throws if invalid
        this.priorityScore = score;
    }


    public boolean isPriorityAssessed() {
        return priorityLevel != null;
    }

    //  Status changes


    public void assignTeam(String teamId) {
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("A team ID is required to assign incident " + incidentId + ".");
        }
        changeStatus(IncidentStatus.ASSIGNED);
        this.assignedTeamId = teamId.trim().toUpperCase();
    }


    public void markPendingAssignment() {
        changeStatus(IncidentStatus.PENDING_ASSIGNMENT);
        this.assignedTeamId = null;
    }


    public void startRescue() {
        changeStatus(IncidentStatus.IN_PROGRESS);
    }


    public void complete() {
        changeStatus(IncidentStatus.COMPLETED);
        this.completedAt = LocalDateTime.now();
    }


    public boolean isOpen() {
        return status != IncidentStatus.COMPLETED;
    }


    private void changeStatus(IncidentStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Incident " + incidentId + " cannot move from "
                    + status + " to " + next + ".");
        }
        this.status = next;
    }

    //  Sorting and display


    @Override
    public int compareTo(RescueIncident other) {
        if (this.isPriorityAssessed() && !other.isPriorityAssessed()) {
            return -1;   // this one goes first
        }
        if (!this.isPriorityAssessed() && other.isPriorityAssessed()) {
            return 1;    // the other one goes first
        }
        if (this.priorityScore != other.priorityScore) {
            return Integer.compare(other.priorityScore, this.priorityScore);   // higher first
        }
        return this.reportedAt.compareTo(other.reportedAt);                    // earlier first
    }


    @Override
    public String toString() {
        String priorityText;
        if (isPriorityAssessed()) {
            priorityText = priorityLevel + " " + priorityScore;
        } else {
            priorityText = "Not assessed";
        }

        String teamText;
        if (assignedTeamId == null) {
            teamText = "";
        } else {
            teamText = " (team " + assignedTeamId + ")";
        }

        return incidentId + " [" + priorityText + "] " + animal + " at " + location
                + " - " + status + teamText;
    }
}