package com.wildliferescue.model;


public class TeamMember extends Person {

    private final String memberId;   // e.g. "M001"
    private final String jobTitle;   // e.g. "Team Leader", "Vet", "Handler"


    public TeamMember(String memberId, String name, String phone, String email, String jobTitle) {
        super(name, phone, email);   // Person checks name, phone and email

        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Team member ID is required.");
        }
        String cleanedId = memberId.trim().toUpperCase();
        if (!cleanedId.matches("M\\d+")) {
            throw new IllegalArgumentException("Invalid team member ID: '" + memberId.trim()
                    + "'. IDs must be the letter M followed by numbers, e.g. M001.");
        }
        if (jobTitle == null || jobTitle.isBlank()) {
            throw new IllegalArgumentException("Job title is required for team member " + cleanedId + ".");
        }

        this.memberId = cleanedId;
        this.jobTitle = jobTitle.trim();
    }

    public String getMemberId() {
        return memberId;
    }

    public String getJobTitle() {
        return jobTitle;
    }


    @Override
    public String getRole() {
        return "Team Member - " + jobTitle;
    }

    @Override
    public String toString() {
        return memberId + " | " + super.toString();
    }
}