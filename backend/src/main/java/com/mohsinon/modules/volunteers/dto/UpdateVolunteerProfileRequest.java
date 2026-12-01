package com.mohsinon.modules.volunteers.dto;

import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.VolunteerProfile;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class UpdateVolunteerProfileRequest {

    @Size(max = VolunteerProfile.MAX_BIO_LENGTH, message = "Bio must not exceed 1000 characters")
    private String bio;

    private AvailabilityType availability = AvailabilityType.FLEXIBLE;

    @Positive(message = "Travel radius must be a positive integer")
    private Integer travelRadiusKm;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 3, message = "Country code must not exceed 3 characters")
    private String countryCode;

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double longitude;

    public UpdateVolunteerProfileRequest() {
    }

    public UpdateVolunteerProfileRequest(String bio, AvailabilityType availability, Integer travelRadiusKm,
                                         String city, String countryCode, Double latitude, Double longitude) {
        this.bio = bio;
        this.availability = availability != null ? availability : AvailabilityType.FLEXIBLE;
        this.travelRadiusKm = travelRadiusKm;
        this.city = city;
        this.countryCode = countryCode;
        this.latitude = latitude;
        this.longitude = longitude;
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
}
