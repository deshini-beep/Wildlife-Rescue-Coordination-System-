package com.wildliferescue.io;

import com.wildliferescue.exception.DataFileException;
import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.model.IncidentStatus;
import com.wildliferescue.model.PriorityLevel;
import com.wildliferescue.model.RescueIncident;
import com.wildliferescue.model.RescueTeam;
import com.wildliferescue.service.IncidentManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ReportGenerator {

    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final String LINE = "=".repeat(78);
    private static final String THIN_LINE = "-".repeat(78);

    private final Path reportsFolder;


    public ReportGenerator() {
        this(Paths.get("reports"));
    }


    public ReportGenerator(Path reportsFolder) {
        if (reportsFolder == null) {
            throw new InvalidDataException("A reports folder is required.");
        }
        this.reportsFolder = reportsFolder;
    }


    public String buildReport(IncidentManager manager) {
        List<RescueIncident> pending = new ArrayList<>();
        List<RescueIncident> active = new ArrayList<>();
        List<RescueIncident> completed = manager.getCompletedIncidents();

        // getOpenIncidents() is already sorted most urgent first
        for (RescueIncident incident : manager.getOpenIncidents()) {
            IncidentStatus status = incident.getStatus();
            if (status == IncidentStatus.REPORTED || status == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(incident);
            } else {
                active.add(incident);
            }
        }

        StringBuilder report = new StringBuilder();
        report.append(LINE).append("\n");
        report.append("  URBAN WILDLIFE RESCUE - INCIDENT REPORT\n");
        report.append("  Generated: ").append(LocalDateTime.now().format(DISPLAY_TIME)).append("\n");
        report.append(LINE).append("\n\n");

        appendSummary(report, manager, pending, active, completed);
        appendSection(report, "PENDING INCIDENTS (waiting for a team)", pending, false);
        appendSection(report, "ACTIVE INCIDENTS (team assigned or rescue in progress)", active, false);
        appendSection(report, "COMPLETED INCIDENTS", completed, true);

        report.append(LINE).append("\n");
        report.append("  End of report\n");
        report.append(LINE).append("\n");
        return report.toString();
    }


    public Path saveReport(IncidentManager manager) {
        String text = buildReport(manager);
        String fileName = "rescue_report_" + LocalDateTime.now().format(FILE_TIME) + ".txt";
        Path file = reportsFolder.resolve(fileName);
        try {
            Files.createDirectories(reportsFolder);
            Files.writeString(file, text, StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            throw new DataFileException("Could not save the report: " + e.getMessage(), e);
        }
    }


    // Parts of the report

    private void appendSummary(StringBuilder report, IncidentManager manager,
                               List<RescueIncident> pending, List<RescueIncident> active,
                               List<RescueIncident> completed) {
        int total = pending.size() + active.size() + completed.size();

        report.append("SUMMARY\n").append(THIN_LINE).append("\n");
        report.append(String.format("  %-28s %5d%n", "Total incidents:", total));
        report.append(String.format("  %-28s %5d%n", "Pending (no team yet):", pending.size()));
        report.append(String.format("  %-28s %5d%n", "Active (team assigned):", active.size()));
        report.append(String.format("  %-28s %5d%n", "Completed:", completed.size()));
        report.append("\n  Open incidents by priority:\n");

        // Count open incidents at each priority level
        for (PriorityLevel level : PriorityLevel.values()) {
            int count = 0;
            for (RescueIncident incident : pending) {
                if (incident.getPriorityLevel() == level) {
                    count++;
                }
            }
            for (RescueIncident incident : active) {
                if (incident.getPriorityLevel() == level) {
                    count++;
                }
            }
            report.append(String.format("    %-26s %5d%n", level + ":", count));
        }

        report.append("\n  Team workload:\n");
        for (RescueTeam team : manager.getAllTeams()) {
            report.append(String.format("    %-6s %-24s %-12s %d/%d incidents%n",
                    team.getTeamId(), team.getTeamName(), team.getStatus(),
                    team.getCurrentWorkload(), team.getMaxSimultaneousIncidents()));
        }
        report.append("\n");
    }


    private void appendSection(StringBuilder report, String title,
                               List<RescueIncident> incidents, boolean showCompletion) {
        report.append(title).append(" - ").append(incidents.size()).append("\n");
        report.append(THIN_LINE).append("\n");

        if (incidents.isEmpty()) {
            report.append("  None.\n\n");
            return;
        }

        for (RescueIncident incident : incidents) {
            report.append(String.format("  %-9s %-14s %s%n",
                    incident.getIncidentId(), priorityText(incident), incident.getStatus()));
            report.append("            Animal:   ").append(incident.getAnimal()).append("\n");
            report.append("            Location: ").append(incident.getLocation()).append("\n");
            report.append("            Reported: ").append(incident.getReportedAt().format(DISPLAY_TIME))
                    .append(" by ").append(incident.getReporter()).append("\n");

            if (incident.getAssignedTeamId() != null) {
                report.append("            Team:     ").append(incident.getAssignedTeamId()).append("\n");
            }
            if (showCompletion && incident.getCompletedAt() != null) {
                report.append("            Completed: ").append(incident.getCompletedAt().format(DISPLAY_TIME))
                        .append(" (took ").append(timeTaken(incident)).append(")\n");
            }
            report.append("\n");
        }
    }


    // Small formatting helpers

    private String priorityText(RescueIncident incident) {
        if (!incident.isPriorityAssessed()) {
            return "Not assessed";
        }
        return incident.getPriorityLevel() + " (" + incident.getPriorityScore() + ")";
    }


    private String timeTaken(RescueIncident incident) {
        Duration duration = Duration.between(incident.getReportedAt(), incident.getCompletedAt());
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        return hours + "h " + minutes + "m";
    }
}