package com.mohsinon.modules.volunteers.domain;

import com.mohsinon.core.domain.BaseEntity;
import com.mohsinon.core.domain.GeoLocation;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing a user's volunteer profile in Mohsinon.
 * Anchored to the user identity with unique constraint per user.
 */
@Entity
@Table(
        name = "volunteer_profiles",
        indexes = {
                @Index(name = "idx_volunteer_profiles_user_id", columnList = "user_id"),
                @Index(name = "idx_volunteer_profiles_availability", columnList = "availability"),
                @Index(name = "idx_volunteer_profiles_city", columnList = "city"),
                @Index(name = "idx_volunteer_profiles_location", columnList = "latitude, longitude")
        }
)
public class VolunteerProfile extends BaseEntity {

    public static final int MAX_BIO_LENGTH = 1000;
    public static final int DEFAULT_TRAVEL_RADIUS_KM = 10;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "bio", length = MAX_BIO_LENGTH)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability", nullable = false, length = 30)
    private AvailabilityType availability = AvailabilityType.FLEXIBLE;

    @Column(name = "travel_radius_km", nullable = false)
    private Integer travelRadiusKm = DEFAULT_TRAVEL_RADIUS_KM;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "longitude")),
            @AttributeOverride(name = "city", column = @Column(name = "city", length = 100)),
            @AttributeOverride(name = "countryCode", column = @Column(name = "country_code", length = 3))
    })
    private GeoLocation location;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VolunteerSkill> skills = new ArrayList<>();

    protected VolunteerProfile() {
    }

    public VolunteerProfile(UUID userId, AvailabilityType availability) {
        setUserId(userId);
        setAvailability(availability);
        this.active = true;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null");
        }
        this.userId = userId;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        if (bio != null && bio.length() > MAX_BIO_LENGTH) {
            throw new IllegalArgumentException("Bio exceeds maximum length of " + MAX_BIO_LENGTH);
        }
        this.bio = bio;
    }

    public AvailabilityType getAvailability() {
        return availability;
    }

    public void setAvailability(AvailabilityType availability) {
        if (availability == null) {
            throw new IllegalArgumentException("Availability type must not be null");
        }
        this.availability = availability;
    }

    public Integer getTravelRadiusKm() {
        return travelRadiusKm;
    }

    public void setTravelRadiusKm(Integer travelRadiusKm) {
        if (travelRadiusKm == null) {
            this.travelRadiusKm = DEFAULT_TRAVEL_RADIUS_KM;
            return;
        }
        if (travelRadiusKm <= 0) {
            throw new IllegalArgumentException("Travel radius must be a positive integer");
        }
        this.travelRadiusKm = travelRadiusKm;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public void setLocation(GeoLocation location) {
        this.location = location;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<VolunteerSkill> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public VolunteerSkill addSkill(Skill skill, SkillProficiency proficiency, boolean canMentor) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill must not be null");
        }
        boolean exists = skills.stream()
                .anyMatch(vs -> matchesSkill(vs, skill));
        if (exists) {
            throw new IllegalStateException("Skill " + skill.getName() + " is already associated with this profile");
        }
        VolunteerSkill volunteerSkill = new VolunteerSkill(this, skill, proficiency, canMentor);
        skills.add(volunteerSkill);
        return volunteerSkill;
    }

    public void removeSkill(Skill skill) {
        if (skill == null) return;
        skills.removeIf(vs -> matchesSkill(vs, skill));
    }

    public void removeSkill(UUID skillId) {
        if (skillId == null) return;
        skills.removeIf(vs -> vs.getSkill() != null && Objects.equals(vs.getSkill().getId(), skillId));
    }

    private boolean matchesSkill(VolunteerSkill vs, Skill skill) {
        Skill candidate = vs.getSkill();
        if (candidate == null) {
            return false;
        }
        if (skill.getId() != null && candidate.getId() != null) {
            return Objects.equals(candidate.getId(), skill.getId());
        }
        return Objects.equals(candidate.getName(), skill.getName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VolunteerProfile that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
