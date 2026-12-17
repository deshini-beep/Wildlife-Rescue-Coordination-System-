package com.wildliferescue.service;

import com.wildliferescue.exception.InvalidDataException;
import com.wildliferescue.exception.RescueSystemException;
import com.wildliferescue.model.Animal;
import com.wildliferescue.model.Equipment;
import com.wildliferescue.model.Location;
import com.wildliferescue.model.Reporter;
import com.wildliferescue.model.RescueIncident;
import com.wildliferescue.model.RescueSkill;
import com.wildliferescue.model.RescueTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


public class ConcurrentProcessor {

    public static final int DEFAULT_THREAD_COUNT = 4;

    private final IncidentManager manager;
    private final int threadCount;


    public record ReportRequest(Animal animal, Location location, boolean immediateDanger,
                                Set<RescueSkill> requiredSkills, Set<Equipment> requiredEquipment,
                                Reporter reporter) {
    }


    public ConcurrentProcessor(IncidentManager manager) {
        this(manager, DEFAULT_THREAD_COUNT);
    }


    public ConcurrentProcessor(IncidentManager manager, int threadCount) {
        if (manager == null) {
            throw new InvalidDataException("An IncidentManager is required.");
        }
        if (threadCount < 1) {
            throw new InvalidDataException("At least one thread is required.");
        }
        this.manager = manager;
        this.threadCount = threadCount;
    }


    // 7a: process several incoming reports at the same time



    public List<String> processReports(List<ReportRequest> reports) {
        if (reports == null) {
            throw new InvalidDataException("No reports given.");
        }
        List<Callable<String>> tasks = new ArrayList<>();
        for (ReportRequest report : reports) {
            tasks.add(() -> {
                RescueIncident incident = manager.reportIncident(report.animal(), report.location(),
                        report.immediateDanger(), report.requiredSkills(),
                        report.requiredEquipment(), report.reporter());
                return threadName() + " reported " + incident.getIncidentId() + " ["
                        + incident.getPriorityLevel() + " " + incident.getPriorityScore() + "]";
            });
        }
        return runAll(tasks);
    }


    // 7b: calculate priorities at the same time



    public List<String> assessPriorities(List<RescueIncident> incidents) {
        if (incidents == null) {
            throw new InvalidDataException("No incidents given.");
        }
        PriorityCalculator calculator = manager.getPriorityCalculator();
        List<Callable<String>> tasks = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            tasks.add(() -> {
                calculator.assess(incident);
                return threadName() + " assessed " + incident.getIncidentId() + ": "
                        + calculator.explainScore(incident);
            });
        }
        return runAll(tasks);
    }


    // 7c: search for teams for all pending incidents at the same time


    public List<String> findTeamsForUnassigned() {
        List<RescueIncident> unassigned = manager.getUnassignedIncidents();
        List<RescueTeam> teams = manager.getAllTeams();          // a copy, safe to read in parallel
        TeamMatcher matcher = manager.getTeamMatcher();

        List<Callable<String>> tasks = new ArrayList<>();
        for (RescueIncident incident : unassigned) {
            tasks.add(() -> {
                List<RescueTeam> suitable = matcher.findSuitableTeams(incident, teams);
                if (suitable.isEmpty()) {
                    return threadName() + " " + incident.getIncidentId()
                            + ": no suitable team available right now";
                }
                return threadName() + " " + incident.getIncidentId() + ": best team "
                        + suitable.get(0).getTeamId() + " (" + suitable.size() + " suitable)";
            });
        }
        return runAll(tasks);
    }


    // Shared helper - run tasks on a thread pool and collect the results


    private List<String> runAll(List<Callable<String>> tasks) {
        List<String> results = new ArrayList<>();
        if (tasks.isEmpty()) {
            return results;
        }

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<String>> futures = pool.invokeAll(tasks);   // starts all tasks and waits
            for (Future<String> future : futures) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    // The task threw an exception: record it instead of stopping everything
                    results.add("FAILED: " + e.getCause().getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RescueSystemException("Processing was interrupted.", e);
        } finally {
            pool.shutdown();   // always release the threads, even if something went wrong
        }
        return results;
    }


    private String threadName() {
        return "[" + Thread.currentThread().getName() + "]";
    }
}