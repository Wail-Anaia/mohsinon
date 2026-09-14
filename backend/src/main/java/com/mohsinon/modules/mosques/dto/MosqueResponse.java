package com.mohsinon.modules.mosques.dto;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.domain.MosqueStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Complete Mosque response for authenticated users, mosque managers, and platform administrators.
 * Includes lifecycle status, internal audit identifiers, and verification details.
 */
public class MosqueResponse {

    private UUID id;
    private String name;
    private String description;
    private String address;
    private String neighborhood;
    private String postalCode;
    private GeoLocation location;
    private Integer capacity;
    private String contactPhone;
    private String contactEmail;
    private String website;
    private MosqueStatus status;
    private UUID registeredBy;
    private UUID verifiedBy;
    private Instant verifiedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public MosqueResponse() {
    }

    public MosqueResponse(UUID id, String name, String description, String address,
                          String neighborhood, String postalCode, GeoLocation location,
                          Integer capacity, String contactPhone, String contactEmail,
                          String website, MosqueStatus status, UUID registeredBy,
                          UUID verifiedBy, Instant verifiedAt, Instant createdAt,
                          Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.neighborhood = neighborhood;
        this.postalCode = postalCode;
        this.location = location;
        this.capacity = capacity;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.website = website;
        this.status = status;
        this.registeredBy = registeredBy;
        this.verifiedBy = verifiedBy;
        this.verifiedAt = verifiedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MosqueResponse from(Mosque mosque) {
        if (mosque == null) {
            return null;
        }
        return new MosqueResponse(
                mosque.getId(),
                mosque.getName(),
                mosque.getDescription(),
                mosque.getAddress(),
                mosque.getNeighborhood(),
                mosque.getPostalCode(),
                mosque.getLocation(),
                mosque.getCapacity(),
                mosque.getContactPhone(),
                mosque.getContactEmail(),
                mosque.getWebsite(),
                mosque.getStatus(),
                mosque.getRegisteredBy(),
                mosque.getVerifiedBy(),
                mosque.getVerifiedAt(),
                mosque.getCreatedAt(),
                mosque.getUpdatedAt()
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

    public MosqueStatus getStatus() {
        return status;
    }

    public void setStatus(MosqueStatus status) {
        this.status = status;
    }

    public UUID getRegisteredBy() {
        return registeredBy;
    }

    public void setRegisteredBy(UUID registeredBy) {
        this.registeredBy = registeredBy;
    }

    public UUID getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(UUID verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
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
