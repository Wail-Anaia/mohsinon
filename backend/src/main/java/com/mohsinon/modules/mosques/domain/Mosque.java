package com.mohsinon.modules.mosques.domain;

import com.mohsinon.core.domain.BaseEntity;
import com.mohsinon.core.domain.GeoLocation;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing a Mosque / Islamic Community Center as a local hub.
 * Serves as the primary anchor for local initiatives, announcements, and prayer-based community action.
 */
@Entity
@Table(
        name = "mosques",
        indexes = {
                @Index(name = "idx_mosques_status", columnList = "status"),
                @Index(name = "idx_mosques_city", columnList = "city"),
                @Index(name = "idx_mosques_status_city", columnList = "status, city"),
                @Index(name = "idx_mosques_registered_by", columnList = "registered_by"),
                @Index(name = "idx_mosques_location", columnList = "latitude, longitude")
        }
)
public class Mosque extends BaseEntity {

    public static final int MAX_NAME_LENGTH = 150;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final int MAX_ADDRESS_LENGTH = 255;
    public static final int MAX_NEIGHBORHOOD_LENGTH = 100;
    public static final int MAX_POSTAL_CODE_LENGTH = 20;
    public static final int MAX_PHONE_LENGTH = 30;
    public static final int MAX_EMAIL_LENGTH = 255;
    public static final int MAX_WEBSITE_LENGTH = 255;

    @Column(name = "name", nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    @Column(name = "description", length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(name = "address", nullable = false, length = MAX_ADDRESS_LENGTH)
    private String address;

    @Column(name = "neighborhood", length = MAX_NEIGHBORHOOD_LENGTH)
    private String neighborhood;

    @Column(name = "postal_code", length = MAX_POSTAL_CODE_LENGTH)
    private String postalCode;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "longitude")),
            @AttributeOverride(name = "city", column = @Column(name = "city", length = 100)),
            @AttributeOverride(name = "countryCode", column = @Column(name = "country_code", length = 3))
    })
    private GeoLocation location;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "contact_phone", length = MAX_PHONE_LENGTH)
    private String contactPhone;

    @Column(name = "contact_email", length = MAX_EMAIL_LENGTH)
    private String contactEmail;

    @Column(name = "website", length = MAX_WEBSITE_LENGTH)
    private String website;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private MosqueStatus status = MosqueStatus.PENDING_VERIFICATION;

    @Column(name = "registered_by", nullable = false)
    private UUID registeredBy;

    @Column(name = "verified_by")
    private UUID verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    public Mosque() {
    }

    public Mosque(String name, String address, GeoLocation location, UUID registeredBy) {
        setName(name);
        setAddress(address);
        this.location = location;
        setRegisteredBy(registeredBy);
        this.status = MosqueStatus.PENDING_VERIFICATION;
    }

    public Mosque(String name, String description, String address, String neighborhood,
                  String postalCode, GeoLocation location, Integer capacity,
                  String contactPhone, String contactEmail, String website, UUID registeredBy) {
        setName(name);
        setDescription(description);
        setAddress(address);
        setNeighborhood(neighborhood);
        setPostalCode(postalCode);
        this.location = location;
        setCapacity(capacity);
        setContactPhone(contactPhone);
        setContactEmail(contactEmail);
        setWebsite(website);
        setRegisteredBy(registeredBy);
        this.status = MosqueStatus.PENDING_VERIFICATION;
    }

    // Lifecycle / Domain Operations

    public void verify(UUID adminUserId) {
        if (adminUserId == null) {
            throw new IllegalArgumentException("Admin user ID must not be null for mosque verification.");
        }
        this.status = MosqueStatus.VERIFIED;
        this.verifiedBy = adminUserId;
        this.verifiedAt = Instant.now();
    }

    public void reject(UUID adminUserId) {
        if (adminUserId == null) {
            throw new IllegalArgumentException("Admin user ID must not be null for mosque rejection.");
        }
        this.status = MosqueStatus.REJECTED;
        this.verifiedBy = adminUserId;
        this.verifiedAt = Instant.now();
    }

    public void deactivate() {
        this.status = MosqueStatus.INACTIVE;
    }

    public boolean isVerified() {
        return this.status == MosqueStatus.VERIFIED;
    }

    // Getters & Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Mosque name must not be blank.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Mosque name must not exceed " + MAX_NAME_LENGTH + " characters.");
        }
        this.name = trimmed;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description != null && description.trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        this.description = description != null ? description.trim() : null;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address must not be blank.");
        }
        String trimmed = address.trim();
        if (trimmed.length() > MAX_ADDRESS_LENGTH) {
            throw new IllegalArgumentException("Address must not exceed " + MAX_ADDRESS_LENGTH + " characters.");
        }
        this.address = trimmed;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public void setNeighborhood(String neighborhood) {
        if (neighborhood != null && neighborhood.trim().length() > MAX_NEIGHBORHOOD_LENGTH) {
            throw new IllegalArgumentException("Neighborhood must not exceed " + MAX_NEIGHBORHOOD_LENGTH + " characters.");
        }
        this.neighborhood = neighborhood != null ? neighborhood.trim() : null;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        if (postalCode != null && postalCode.trim().length() > MAX_POSTAL_CODE_LENGTH) {
            throw new IllegalArgumentException("Postal code must not exceed " + MAX_POSTAL_CODE_LENGTH + " characters.");
        }
        this.postalCode = postalCode != null ? postalCode.trim() : null;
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
        if (capacity != null && capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.capacity = capacity;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        if (contactPhone != null && contactPhone.trim().length() > MAX_PHONE_LENGTH) {
            throw new IllegalArgumentException("Contact phone must not exceed " + MAX_PHONE_LENGTH + " characters.");
        }
        this.contactPhone = contactPhone != null ? contactPhone.trim() : null;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        if (contactEmail != null && contactEmail.trim().length() > MAX_EMAIL_LENGTH) {
            throw new IllegalArgumentException("Contact email must not exceed " + MAX_EMAIL_LENGTH + " characters.");
        }
        this.contactEmail = contactEmail != null ? contactEmail.trim() : null;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        if (website != null && website.trim().length() > MAX_WEBSITE_LENGTH) {
            throw new IllegalArgumentException("Website URL must not exceed " + MAX_WEBSITE_LENGTH + " characters.");
        }
        this.website = website != null ? website.trim() : null;
    }

    public MosqueStatus getStatus() {
        return status;
    }

    public void setStatus(MosqueStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Mosque status must not be null.");
        }
        this.status = status;
    }

    public UUID getRegisteredBy() {
        return registeredBy;
    }

    public void setRegisteredBy(UUID registeredBy) {
        if (registeredBy == null) {
            throw new IllegalArgumentException("RegisteredBy user ID must not be null.");
        }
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Mosque mosque = (Mosque) o;
        return getId() != null && Objects.equals(getId(), mosque.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
