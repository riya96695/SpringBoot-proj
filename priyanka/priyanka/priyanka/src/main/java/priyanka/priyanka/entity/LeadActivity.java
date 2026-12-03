package priyanka.priyanka.entity;

import dev.dev.entity.LeadStage;
import dev.dev.entity.SolarLead;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Audit trail entry for sales calls, notes, assignments, and pipeline stage transitions.
 */
@Entity
@Table(name = "lead_activities")
public class LeadActivity {

    public enum ActivityType {
        NOTE,
        CALL_LOGGED,
        STAGE_CHANGE,
        ASSIGNMENT,
        SPAM_TOGGLE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_id", nullable = false)
    private SolarLead lead;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ActivityType activityType = ActivityType.NOTE;

    @Column(nullable = false, length = 80)
    private String actorUsername;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private LeadStage previousStage;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private LeadStage newStage;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String noteContent;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SolarLead getLead() {
        return lead;
    }

    public void setLead(SolarLead lead) {
        this.lead = lead;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(ActivityType activityType) {
        this.activityType = activityType;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public void setActorUsername(String actorUsername) {
        this.actorUsername = actorUsername;
    }

    public LeadStage getPreviousStage() {
        return previousStage;
    }

    public void setPreviousStage(LeadStage previousStage) {
        this.previousStage = previousStage;
    }

    public LeadStage getNewStage() {
        return newStage;
    }

    public void setNewStage(LeadStage newStage) {
        this.newStage = newStage;
    }

    public String getNoteContent() {
        return noteContent;
    }

    public void setNoteContent(String noteContent) {
        this.noteContent = noteContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
