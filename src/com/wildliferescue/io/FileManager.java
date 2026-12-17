package com.wildliferescue.io;

import com.wildliferescue.exception.DataFileException;
import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.exception.RescueSystemException;
import com.wildliferescue.model.Animal;
import com.wildliferescue.model.AnimalType;
import com.wildliferescue.model.Condition;
import com.wildliferescue.model.EnvironmentType;
import com.wildliferescue.model.Equipment;
import com.wildliferescue.model.IncidentStatus;
import com.wildliferescue.model.Location;
import com.wildliferescue.model.Reporter;
import com.wildliferescue.model.RescueIncident;
import com.wildliferescue.model.RescueSkill;
import com.wildliferescue.model.RescueTeam;
import com.wildliferescue.model.TeamMember;
import com.wildliferescue.model.TeamStatus;
import com.wildliferescue.service.IncidentManager;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class FileManager {

    public static final String TEAMS_FILE = "teams.csv";
    public static final String MEMBERS_FILE = "team_members.csv";
    public static final String INCIDENTS_FILE = "incidents.csv";

    private static final List<String> TEAMS_HEADER = List.of(
            "teamId", "teamName", "baseArea", "animalTypes", "skills", "equipment",
            "maxIncidents", "status");

    private static final List<String> MEMBERS_HEADER = List.of(
            "teamId", "memberId", "name", "phone", "email", "jobTitle");

    private static final List<String> INCIDENTS_HEADER = List.of(
            "incidentId", "animalType", "species", "animalCount", "condition",
            "address", "area", "environment", "immediateDanger",
            "requiredSkills", "requiredEquipment",
            "reporterName", "reporterPhone", "reporterEmail", "reporterIsStaff",
            "reportedAt", "status", "assignedTeamId", "completedAt");

    private final Path dataFolder;

    public FileManager() {
        this(Paths.get("data"));
    }

    public FileManager(Path dataFolder) {
        if (dataFolder == null) {
            throw new InvalidDataException("A data folder is required.");
        }
        this.dataFolder = dataFolder;
    }

    public Path getDataFolder() {
        return dataFolder;
    }



    public List<String> loadAll(IncidentManager manager) {
        List<String> warnings = new ArrayList<>();
        warnings.addAll(loadTeams(manager));
        warnings.addAll(loadIncidents(manager));
        return warnings;
    }


    public List<String> loadTeams(IncidentManager manager) {
        List<String> warnings = new ArrayList<>();


        Map<String, List<TeamMember>> membersByTeam = new HashMap<>();
        List<String> memberLines = readDataLines(MEMBERS_FILE);
        for (int i = 0; i < memberLines.size(); i++) {
            int lineNumber = i + 2;
            if (memberLines.get(i).isBlank()) {
                continue;
            }
            try {
                List<String> v = splitRow(memberLines.get(i), MEMBERS_HEADER.size());
                String teamId = v.get(0).toUpperCase();
                TeamMember member = new TeamMember(v.get(1), v.get(2), v.get(3), v.get(4), v.get(5));
                membersByTeam.putIfAbsent(teamId, new ArrayList<>());
                membersByTeam.get(teamId).add(member);
            } catch (RescueSystemException e) {
                warnings.add(MEMBERS_FILE + " line " + lineNumber + ": " + e.getMessage());
            }
        }


        List<String> teamLines = readDataLines(TEAMS_FILE);
        for (int i = 0; i < teamLines.size(); i++) {
            int lineNumber = i + 2;
            if (teamLines.get(i).isBlank()) {
                continue;
            }
            try {
                List<String> v = splitRow(teamLines.get(i), TEAMS_HEADER.size());

                Set<AnimalType> animalTypes = EnumSet.noneOf(AnimalType.class);
                for (String item : CsvHelper.splitList(v.get(3))) {
                    animalTypes.add(AnimalType.fromString(item));
                }
                Set<RescueSkill> skills = EnumSet.noneOf(RescueSkill.class);
                for (String item : CsvHelper.splitList(v.get(4))) {
                    skills.add(RescueSkill.fromString(item));
                }
                Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);
                for (String item : CsvHelper.splitList(v.get(5))) {
                    equipment.add(Equipment.fromString(item));
                }
                int maxIncidents = CsvHelper.parseInt(v.get(6), "maxIncidents");
                TeamStatus savedStatus = TeamStatus.fromString(v.get(7));

                List<TeamMember> members = membersByTeam.getOrDefault(v.get(0).toUpperCase(), new ArrayList<>());
                RescueTeam team = new RescueTeam(v.get(0), v.get(1), v.get(2), members,
                        animalTypes, skills, equipment, maxIncidents);

                if (savedStatus == TeamStatus.UNAVAILABLE) {
                    team.markUnavailable();
                }
                manager.registerTeam(team);
            } catch (RescueSystemException e) {
                warnings.add(TEAMS_FILE + " line " + lineNumber + ": " + e.getMessage());
            }
        }
        return warnings;
    }


    public List<String> loadIncidents(IncidentManager manager) {
        List<String> warnings = new ArrayList<>();
        List<String> lines = readDataLines(INCIDENTS_FILE);

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 2;
            if (lines.get(i).isBlank()) {
                continue;
            }
            try {
                RescueIncident incident = incidentFromRow(splitRow(lines.get(i), INCIDENTS_HEADER.size()));
                manager.addIncident(incident);   // throws DuplicateIncidentException for repeated IDs
            } catch (RescueSystemException e) {
                warnings.add(INCIDENTS_FILE + " line " + lineNumber + ": " + e.getMessage());
            }
        }
        return warnings;
    }



    private RescueIncident incidentFromRow(List<String> v) {
        Animal animal = new Animal(
                AnimalType.fromString(v.get(1)),
                v.get(2),
                CsvHelper.parseInt(v.get(3), "animalCount"),
                Condition.fromString(v.get(4)));

        Location location = new Location(v.get(5), v.get(6), EnvironmentType.fromString(v.get(7)));
        boolean immediateDanger = CsvHelper.parseBoolean(v.get(8), "immediateDanger");

        Set<RescueSkill> skills = EnumSet.noneOf(RescueSkill.class);
        for (String item : CsvHelper.splitList(v.get(9))) {
            skills.add(RescueSkill.fromString(item));
        }
        Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);
        for (String item : CsvHelper.splitList(v.get(10))) {
            equipment.add(Equipment.fromString(item));
        }

        Reporter reporter = new Reporter(v.get(11), v.get(12), v.get(13),
                CsvHelper.parseBoolean(v.get(14), "reporterIsStaff"));

        LocalDateTime reportedAt = CsvHelper.parseDateTime(v.get(15), "reportedAt");
        IncidentStatus status = IncidentStatus.fromString(v.get(16));
        LocalDateTime completedAt = CsvHelper.parseDateTime(v.get(18), "completedAt");

        return new RescueIncident(v.get(0), animal, location, immediateDanger, skills, equipment,
                reporter, reportedAt, status, v.get(17), completedAt);
    }


    // Saving

    public void saveAll(IncidentManager manager) {
        saveTeams(manager);
        saveIncidents(manager);
    }

    public void saveTeams(IncidentManager manager) {
        List<String> teamRows = new ArrayList<>();
        List<String> memberRows = new ArrayList<>();

        for (RescueTeam team : manager.getAllTeams()) {
            teamRows.add(CsvHelper.toLine(List.of(
                    team.getTeamId(),
                    team.getTeamName(),
                    team.getBaseArea(),
                    CsvHelper.joinNames(team.getAnimalTypes()),
                    CsvHelper.joinNames(team.getSkills()),
                    CsvHelper.joinNames(team.getEquipment()),
                    String.valueOf(team.getMaxSimultaneousIncidents()),
                    team.getStatus().name())));

            for (TeamMember member : team.getMembers()) {
                memberRows.add(CsvHelper.toLine(List.of(
                        team.getTeamId(),
                        member.getMemberId(),
                        member.getName(),
                        member.getPhone(),
                        member.getEmail(),
                        member.getJobTitle())));
            }
        }
        writeFile(TEAMS_FILE, TEAMS_HEADER, teamRows);
        writeFile(MEMBERS_FILE, MEMBERS_HEADER, memberRows);
    }


    public void saveIncidents(IncidentManager manager) {
        List<String> rows = new ArrayList<>();

        for (RescueIncident incident : manager.getAllIncidents()) {
            Animal animal = incident.getAnimal();
            Location location = incident.getLocation();
            Reporter reporter = incident.getReporter();

            String assignedTeamId = incident.getAssignedTeamId();
            if (assignedTeamId == null) {
                assignedTeamId = "";
            }

            rows.add(CsvHelper.toLine(List.of(
                    incident.getIncidentId(),
                    animal.getType().name(),
                    animal.getSpecies(),
                    String.valueOf(animal.getCount()),
                    animal.getCondition().name(),
                    location.getAddress(),
                    location.getArea(),
                    location.getEnvironment().name(),
                    String.valueOf(incident.isImmediateDanger()),
                    CsvHelper.joinNames(incident.getRequiredSkills()),
                    CsvHelper.joinNames(incident.getRequiredEquipment()),
                    reporter.getName(),
                    reporter.getPhone(),
                    reporter.getEmail(),
                    String.valueOf(reporter.isStaffMember()),
                    CsvHelper.formatDateTime(incident.getReportedAt()),
                    incident.getStatus().name(),
                    assignedTeamId,
                    CsvHelper.formatDateTime(incident.getCompletedAt()))));
        }
        writeFile(INCIDENTS_FILE, INCIDENTS_HEADER, rows);
    }


    // Low-level file reading and writing
    private List<String> readDataLines(String fileName) {
        Path file = dataFolder.resolve(fileName);
        if (!Files.exists(file)) {
            throw new DataFileException("Data file not found: " + file.toAbsolutePath(), null);
        }
        try {
            List<String> allLines = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<String> dataLines = new ArrayList<>();
            for (int i = 1; i < allLines.size(); i++) {   // start at 1 to skip the header
                dataLines.add(allLines.get(i));
            }
            return dataLines;
        } catch (IOException e) {
            throw new DataFileException("Could not read " + fileName + ": " + e.getMessage(), e);
        }
    }


    private List<String> splitRow(String line, int expectedValues) {
        List<String> values = CsvHelper.parseLine(line);
        if (values.size() != expectedValues) {
            throw new InvalidDataException("Expected " + expectedValues + " values but found "
                    + values.size() + ".");
        }
        return values;
    }

    private void writeFile(String fileName, List<String> header, List<String> rows) {
        Path target = dataFolder.resolve(fileName);
        Path temp = dataFolder.resolve(fileName + ".tmp");
        try {
            Files.createDirectories(dataFolder);


            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(CsvHelper.toLine(header));
                writer.newLine();
                for (String row : rows) {
                    writer.write(row);
                    writer.newLine();
                }
            }

            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataFileException("Could not save " + fileName + ": " + e.getMessage(), e);
        }
    }
}