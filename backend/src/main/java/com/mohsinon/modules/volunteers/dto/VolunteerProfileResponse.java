package com.mohsinon.modules.volunteers.dto;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.VolunteerProfile;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class VolunteerProfileResponse {

    private UUID id;
    private UUID userId;
    private String bio;
    private AvailabilityType availability;
    private Integer travelRadiusKm;
    private String city;
    private String countryCode;
    private Double latitude;
    private Double longitude;
    private boolean active;
    private List<VolunteerSkillResponse> skills;
    private Instant createdAt;
    private Instant updatedAt;

    public VolunteerProfileResponse() {
    }

    public VolunteerProfileResponse(UUID id, UUID userId, String bio, AvailabilityType availability,
                                    Integer travelRadiusKm, String city, String countryCode,
                                    Double latitude, Double longitude, boolean active,
                                    List<VolunteerSkillResponse> skills, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.bio = bio;
        this.availability = availability;
        this.travelRadiusKm = travelRadiusKm;
        this.city = city;
        this.countryCode = countryCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.active = active;
        this.skills = skills != null ? skills : Collections.emptyList();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static VolunteerProfileResponse from(VolunteerProfile profile) {
        if (profile == null) {
            return null;
        }
        GeoLocation location = profile.getLocation();
        List<VolunteerSkillResponse> skillResponses = profile.getSkills() != null
                ? profile.getSkills().stream().map(VolunteerSkillResponse::from).collect(Collectors.toList())
                : Collections.emptyList();

        return new VolunteerProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getBio(),
                profile.getAvailability(),
                profile.getTravelRadiusKm(),
                location != null ? location.getCity() : null,
                location != null ? location.getCountryCode() : null,
                location != null ? location.getLatitude() : null,
                location != null ? location.getLongitude() : null,
                profile.isActive(),
                skillResponses,
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public AvailabilityType getAvailability() {
        return availability;
    }

    public void setAvailability(AvailabilityType availability) {
        this.availability = availability;
    }

    public Integer getTravelRadiusKm() {
        return travelRadiusKm;
    }

    public void setTravelRadiusKm(Integer travelRadiusKm) {
        this.travelRadiusKm = travelRadiusKm;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<VolunteerSkillResponse> getSkills() {
        return skills;
    }

    public void setSkills(List<VolunteerSkillResponse> skills) {
        this.skills = skills;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
