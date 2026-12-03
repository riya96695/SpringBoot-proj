package priyanka.priyanka.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to log a sales note or customer call against a lead.
 */
public class LeadNoteRequest {

    @NotBlank(message = "Note content cannot be empty.")
    @Size(max = 1000, message = "Note cannot exceed 1,000 characters.")
    private String note;

    private String activityType = "NOTE";

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
}
