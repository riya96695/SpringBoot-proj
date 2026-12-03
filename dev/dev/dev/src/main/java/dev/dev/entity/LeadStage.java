package dev.dev.entity;

/**
 * Sales pipeline stages for customer solar enquiries.
 */
public enum LeadStage {
    NEW("New Enquiry", "badge-new"),
    CONTACTED("Contacted", "badge-contacted"),
    SITE_SURVEY_SCHEDULED("Site Survey Scheduled", "badge-survey"),
    PROPOSAL_SENT("Proposal Sent", "badge-proposal"),
    WON("Won / Installed", "badge-won"),
    LOST("Closed / Lost", "badge-lost");

    private final String displayName;
    private final String badgeClass;

    LeadStage(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
