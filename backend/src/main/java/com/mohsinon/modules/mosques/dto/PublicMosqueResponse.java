package com.mohsinon.modules.mosques.dto;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.mosques.domain.Mosque;

import java.time.Instant;
import java.util.UUID;

/**
 * Public Mosque response for open community discovery.
 * Strictly exposes only verified mosque information while concealing internal
 * administrative metadata, registration ownership, and verification governance records.
 */
public class PublicMosqueResponse {

    private UUID id;
    private String name;
    private String description;
    private String address;
    private String neighborhood;
    private String postalCode;
    private GeoLocation location;
    private String city;
    private String countryCode;
    private Integer capacity;
    private String contactPhone;
    private String contactEmail;
    private String website;
    private Instant createdAt;

    public PublicMosqueResponse() {
    }

    public PublicMosqueResponse(UUID id, String name, String description, String address,
                                String neighborhood, String postalCode, GeoLocation location,
                                String city, String countryCode, Integer capacity,
                                String contactPhone, String contactEmail, String website,
                                Instant createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.neighborhood = neighborhood;
        this.postalCode = postalCode;
        this.location = location;
        this.city = city;
        this.countryCode = countryCode;
        this.capacity = capacity;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.website = website;
        this.createdAt = createdAt;
    }

    public static PublicMosqueResponse from(Mosque mosque) {
        if (mosque == null) {
            return null;
        }

        GeoLocation loc = mosque.getLocation();
        String city = loc != null ? loc.getCity() : null;
        String countryCode = loc != null ? loc.getCountryCode() : null;

        return new PublicMosqueResponse(
                mosque.getId(),
                mosque.getName(),
                mosque.getDescription(),
                mosque.getAddress(),
                mosque.getNeighborhood(),
                mosque.getPostalCode(),
                loc,
                city,
                countryCode,
                mosque.getCapacity(),
                mosque.getContactPhone(),
                mosque.getContactEmail(),
                mosque.getWebsite(),
                mosque.getCreatedAt()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public void setNeighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public void setLocation(GeoLocation location) {
        this.location = location;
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

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
