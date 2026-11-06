package com.mohsinon.modules.volunteers.domain;

import com.mohsinon.core.domain.BaseEntity;
import com.mohsinon.core.domain.GeoLocation;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain entity representing a volunteer opportunity in Mohsinon.
 * Supports community-wide or mosque-anchored volunteer initiatives,
 * with capacity management, enrolled volunteer counts, and optimistic locking.
 */
@Entity
@Table(
        name = "volunteer_opportunities",
        indexes = {
                @Index(name = "idx_volunteer_opp_status", columnList = "status"),
                @Index(name = "idx_volunteer_opp_organizer_id", columnList = "organizer_id"),
                @Index(name = "idx_volunteer_opp_mosque_id", columnList = "mosque_id"),
                @Index(name = "idx_volunteer_opp_city", columnList = "city"),
                @Index(name = "idx_volunteer_opp_location", columnList = "latitude, longitude"),
                @Index(name = "idx_volunteer_opp_required_skill", columnList = "required_skill_id")
        }
)
public class VolunteerOpportunity extends BaseEntity {

    public static final int MAX_TITLE_LENGTH = 150;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;

    @Column(name = "title", nullable = false, length = MAX_TITLE_LENGTH)
    private String title;

    @Column(name = "description", length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private OpportunityStatus status = OpportunityStatus.DRAFT;

    @Column(name = "organizer_id", nullable = false)
    private UUID organizerId;

    @Column(name = "mosque_id")
    private UUID mosqueId;

    @Column(name = "capacity", nullable = false)
    private Integer capacity = 1;

    @Column(name = "enrolled_count", nullable = false)
    private Integer enrolledCount = 0;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "longitude")),
            @AttributeOverride(name = "city", column = @Column(name = "city", length = 100)),
            @AttributeOverride(name = "countryCode", column = @Column(name = "country_code", length = 3))
    })
    private GeoLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "required_skill_id")
    private Skill requiredSkill;

    protected VolunteerOpportunity() {
    }

    public VolunteerOpportunity(String title, UUID organizerId, Integer capacity) {
        setTitle(title);
        setOrganizerId(organizerId);
        setCapacity(capacity);
        this.enrolledCount = 0;
        this.status = OpportunityStatus.DRAFT;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Opportunity title must not be blank");
        }
        String trimmed = title.trim();
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Opportunity title exceeds maximum length of " + MAX_TITLE_LENGTH);
        }
        this.title = trimmed;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Opportunity description exceeds maximum length of " + MAX_DESCRIPTION_LENGTH);
        }
        this.description = description;
    }

    public OpportunityStatus getStatus() {
        return status;
    }

    public void setStatus(OpportunityStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Opportunity status must not be null");
        }
        this.status = status;
    }

    public UUID getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(UUID organizerId) {
        if (organizerId == null) {
            throw new IllegalArgumentException("Organizer ID must not be null");
        }
        this.organizerId = organizerId;
    }

    public UUID getMosqueId() {
        return mosqueId;
    }

    public void setMosqueId(UUID mosqueId) {
        this.mosqueId = mosqueId;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        if (capacity == null || capacity < 1) {
            throw new IllegalArgumentException("Opportunity capacity must be at least 1");
        }
        if (this.enrolledCount != null && enrolledCount > capacity) {
            throw new IllegalStateException("Capacity (" + capacity + ") cannot be less than current enrolled count (" + enrolledCount + ")");
        }
        this.capacity = capacity;
    }

    public Integer getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(Integer enrolledCount) {
        if (enrolledCount == null || enrolledCount < 0) {
            throw new IllegalArgumentException("Enrolled count cannot be negative");
        }
        if (this.capacity != null && enrolledCount > this.capacity) {
            throw new IllegalStateException("Enrolled count (" + enrolledCount + ") cannot exceed capacity (" + this.capacity + ")");
        }
        this.enrolledCount = enrolledCount;
    }

    public void incrementEnrolled() {
        if (this.enrolledCount >= this.capacity) {
            throw new IllegalStateException("Cannot increment: opportunity capacity reached (" + this.capacity + ")");
        }
        this.enrolledCount++;
        if (this.enrolledCount.equals(this.capacity) && this.status == OpportunityStatus.OPEN) {
            this.status = OpportunityStatus.FILLED;
        }
    }

    public void decrementEnrolled() {
        if (this.enrolledCount <= 0) {
            throw new IllegalStateException("Cannot decrement: enrolled count is already 0");
        }
        this.enrolledCount--;
        if (this.status == OpportunityStatus.FILLED && this.enrolledCount < this.capacity) {
            this.status = OpportunityStatus.OPEN;
        }
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        if (endDate != null && startDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.endDate = endDate;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public void setLocation(GeoLocation location) {
        this.location = location;
    }

    public Skill getRequiredSkill() {
        return requiredSkill;
    }

    public void setRequiredSkill(Skill requiredSkill) {
        this.requiredSkill = requiredSkill;
    }
}
