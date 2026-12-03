package priyanka.priyanka.dto;

import dev.dev.entity.LeadStage;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Admin form / REST request for advancing a lead's pipeline stage and owner.
 */
public class StageUpdateRequest {

    @NotNull(message = "Pipeline stage is required.")
    private LeadStage newStage;

    @Size(max = 80)
    private String assignedSalesRep;

    private LocalDate nextFollowUpDate;

    @Size(max = 1000)
    private String note;

    public LeadStage getNewStage() {
        return newStage;
    }

    public void setNewStage(LeadStage newStage) {
        this.newStage = newStage;
    }

    public String getAssignedSalesRep() {
        return assignedSalesRep;
    }

    public void setAssignedSalesRep(String assignedSalesRep) {
        this.assignedSalesRep = assignedSalesRep;
    }

    public LocalDate getNextFollowUpDate() {
        return nextFollowUpDate;
    }

    public void setNextFollowUpDate(LocalDate nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
