package com.mohsinon.modules.volunteers.domain;

import com.mohsinon.core.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing an individual volunteer's application for a specific opportunity.
 * Enforces one application per volunteer per opportunity.
 */
@Entity
@Table(
        name = "volunteer_applications",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_volunteer_applications_opp_volunteer", columnNames = {"opportunity_id", "volunteer_id"})
        },
        indexes = {
                @Index(name = "idx_volunteer_apps_opp_id", columnList = "opportunity_id"),
                @Index(name = "idx_volunteer_apps_volunteer_id", columnList = "volunteer_id"),
                @Index(name = "idx_volunteer_apps_status", columnList = "status")
        }
)
public class VolunteerApplication extends BaseEntity {

    public static final int MAX_NOTES_LENGTH = 1000;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private VolunteerOpportunity opportunity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private VolunteerProfile volunteer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt = Instant.now();

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "reviewer_id")
    private UUID reviewerId;

    @Column(name = "notes", length = MAX_NOTES_LENGTH)
    private String notes;

    protected VolunteerApplication() {
    }

    public VolunteerApplication(VolunteerOpportunity opportunity, VolunteerProfile volunteer) {
        setOpportunity(opportunity);
        setVolunteer(volunteer);
        this.status = ApplicationStatus.APPLIED;
        this.appliedAt = Instant.now();
    }

    public VolunteerOpportunity getOpportunity() {
        return opportunity;
    }

    public void setOpportunity(VolunteerOpportunity opportunity) {
        if (opportunity == null) {
            throw new IllegalArgumentException("Opportunity must not be null");
        }
        this.opportunity = opportunity;
    }

    public VolunteerProfile getVolunteer() {
        return volunteer;
    }

    public void setVolunteer(VolunteerProfile volunteer) {
        if (volunteer == null) {
            throw new IllegalArgumentException("Volunteer profile must not be null");
        }
        this.volunteer = volunteer;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Application status must not be null");
        }
        this.status = status;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(Instant appliedAt) {
        if (appliedAt == null) {
            throw new IllegalArgumentException("Applied at must not be null");
        }
        this.appliedAt = appliedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public UUID getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(UUID reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        if (notes != null && notes.length() > MAX_NOTES_LENGTH) {
            throw new IllegalArgumentException("Notes exceed maximum length of " + MAX_NOTES_LENGTH);
        }
        this.notes = notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VolunteerApplication that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(opportunity, that.opportunity) && Objects.equals(volunteer, that.volunteer);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
