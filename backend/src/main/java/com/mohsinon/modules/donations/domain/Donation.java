package com.mohsinon.modules.donations.domain;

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
 * Domain entity representing a donation within the Mohsinon platform.
 * Supports tangible goods (food, clothes, furniture, etc.) and non-physical contributions (services, time),
 * with pickup logistics either direct (peer-to-peer) or relayed via local mosques.
 */
@Entity
@Table(
        name = "donations",
        indexes = {
                @Index(name = "idx_donations_status", columnList = "status"),
                @Index(name = "idx_donations_category", columnList = "category"),
                @Index(name = "idx_donations_status_category", columnList = "status, category"),
                @Index(name = "idx_donations_donor_id", columnList = "donor_id"),
                @Index(name = "idx_donations_beneficiary_id", columnList = "beneficiary_id"),
                @Index(name = "idx_donations_mosque_id", columnList = "mosque_id"),
                @Index(name = "idx_donations_city", columnList = "city"),
                @Index(name = "idx_donations_location", columnList = "latitude, longitude")
        }
)
public class Donation extends BaseEntity {

    public static final int MAX_TITLE_LENGTH = 150;
    public static final int MAX_DESCRIPTION_LENGTH = 1500;
    public static final int MAX_UNIT_LENGTH = 30;
    public static final int MAX_CANCELLATION_REASON_LENGTH = 255;

    @Column(name = "title", nullable = false, length = MAX_TITLE_LENGTH)
    private String title;

    @Column(name = "description", length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private DonationCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private DonationStatus status = DonationStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_condition", nullable = false, length = 30)
    private ItemCondition itemCondition = ItemCondition.GOOD;

    @Enumerated(EnumType.STRING)
    @Column(name = "pickup_mode", nullable = false, length = 30)
    private PickupMode pickupMode = PickupMode.DIRECT;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @Column(name = "unit", length = MAX_UNIT_LENGTH)
    private String unit;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "latitude")),
            @AttributeOverride(name = "longitude", column = @Column(name = "longitude")),
            @AttributeOverride(name = "city", column = @Column(name = "city", length = 100)),
            @AttributeOverride(name = "countryCode", column = @Column(name = "country_code", length = 3))
    })
    private GeoLocation location;

    @Column(name = "donor_id", nullable = false)
    private UUID donorId;

    @Column(name = "beneficiary_id")
    private UUID beneficiaryId;

    @Column(name = "mosque_id")
    private UUID mosqueId;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "reserved_at")
    private Instant reservedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancellation_reason", length = MAX_CANCELLATION_REASON_LENGTH)
    private String cancellationReason;

    public Donation() {
    }

    public Donation(String title, DonationCategory category, UUID donorId) {
        setTitle(title);
        setCategory(category);
        setDonorId(donorId);
        this.status = DonationStatus.DRAFT;
        this.itemCondition = ItemCondition.GOOD;
        this.pickupMode = PickupMode.DIRECT;
        this.quantity = 1;
    }

    public Donation(String title, String description, DonationCategory category,
                    ItemCondition itemCondition, PickupMode pickupMode,
                    Integer quantity, String unit, GeoLocation location,
                    UUID donorId, UUID mosqueId) {
        setTitle(title);
        setDescription(description);
        setCategory(category);
        setItemCondition(itemCondition);
        setPickupMode(pickupMode);
        setQuantity(quantity);
        setUnit(unit);
        this.location = location;
        setDonorId(donorId);
        this.mosqueId = mosqueId;
        this.status = DonationStatus.DRAFT;
    }

    // Lifecycle Operations

    /**
     * Publishes a draft donation, making it visible and available to beneficiaries.
     */
    public void publish() {
        if (this.status != DonationStatus.DRAFT) {
            throw new IllegalStateException("Cannot publish a donation that is in " + this.status + " status. Only DRAFT donations can be published.");
        }
        this.status = DonationStatus.AVAILABLE;
        this.publishedAt = Instant.now();
    }

    /**
     * Reserves the donation for a specific beneficiary user.
     */
    public void reserve(UUID beneficiaryUserId) {
        if (beneficiaryUserId == null) {
            throw new IllegalArgumentException("Beneficiary user ID must not be null.");
        }
        if (beneficiaryUserId.equals(this.donorId)) {
            throw new IllegalArgumentException("Donor cannot reserve their own donation.");
        }
        if (this.status != DonationStatus.AVAILABLE) {
            throw new IllegalStateException("Cannot reserve a donation that is in " + this.status + " status. Only AVAILABLE donations can be reserved.");
        }
        this.status = DonationStatus.RESERVED;
        this.beneficiaryId = beneficiaryUserId;
        this.reservedAt = Instant.now();
    }

    /**
     * Cancels an active reservation, returning the donation to AVAILABLE status.
     */
    public void cancelReservation() {
        if (this.status != DonationStatus.RESERVED) {
            throw new IllegalStateException("Cannot cancel reservation for a donation that is in " + this.status + " status. Only RESERVED donations can have reservation cancelled.");
        }
        this.status = DonationStatus.AVAILABLE;
        this.beneficiaryId = null;
        this.reservedAt = null;
    }

    /**
     * Marks the donation handoff as completed.
     */
    public void complete() {
        if (this.status != DonationStatus.RESERVED) {
            throw new IllegalStateException("Cannot complete a donation that is in " + this.status + " status. Only RESERVED donations can be completed.");
        }
        this.status = DonationStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    /**
     * Cancels the donation.
     */
    public void cancel(String reason) {
        if (this.status == DonationStatus.COMPLETED || this.status == DonationStatus.CANCELLED) {
            throw new IllegalStateException("Cannot cancel a donation that is already " + this.status + ".");
        }
        this.status = DonationStatus.CANCELLED;
        this.cancellationReason = reason != null && !reason.trim().isEmpty() ? reason.trim() : null;
        if (this.cancellationReason != null && this.cancellationReason.length() > MAX_CANCELLATION_REASON_LENGTH) {
            throw new IllegalArgumentException("Cancellation reason must not exceed " + MAX_CANCELLATION_REASON_LENGTH + " characters.");
        }
        this.cancelledAt = Instant.now();
    }

    // Getters & Setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Donation title must not be blank.");
        }
        String trimmed = title.trim();
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Donation title must not exceed " + MAX_TITLE_LENGTH + " characters.");
        }
        this.title = trimmed;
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

    public DonationCategory getCategory() {
        return category;
    }

    public void setCategory(DonationCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Donation category must not be null.");
        }
        this.category = category;
    }

    public DonationStatus getStatus() {
        return status;
    }

    public void setStatus(DonationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Donation status must not be null.");
        }
        this.status = status;
    }

    public ItemCondition getItemCondition() {
        return itemCondition;
    }

    public void setItemCondition(ItemCondition itemCondition) {
        if (itemCondition == null) {
            throw new IllegalArgumentException("Item condition must not be null.");
        }
        this.itemCondition = itemCondition;
    }

    public PickupMode getPickupMode() {
        return pickupMode;
    }

    public void setPickupMode(PickupMode pickupMode) {
        if (pickupMode == null) {
            throw new IllegalArgumentException("Pickup mode must not be null.");
        }
        this.pickupMode = pickupMode;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive integer greater than zero.");
        }
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit != null && unit.trim().length() > MAX_UNIT_LENGTH) {
            throw new IllegalArgumentException("Unit must not exceed " + MAX_UNIT_LENGTH + " characters.");
        }
        this.unit = unit != null ? unit.trim() : null;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public void setLocation(GeoLocation location) {
        this.location = location;
    }

    public UUID getDonorId() {
        return donorId;
    }

    public void setDonorId(UUID donorId) {
        if (donorId == null) {
            throw new IllegalArgumentException("Donor ID must not be null.");
        }
        this.donorId = donorId;
    }

    public UUID getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(UUID beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public UUID getMosqueId() {
        return mosqueId;
    }

    public void setMosqueId(UUID mosqueId) {
        this.mosqueId = mosqueId;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Instant getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(Instant reservedAt) {
        this.reservedAt = reservedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        if (cancellationReason != null && cancellationReason.trim().length() > MAX_CANCELLATION_REASON_LENGTH) {
            throw new IllegalArgumentException("Cancellation reason must not exceed " + MAX_CANCELLATION_REASON_LENGTH + " characters.");
        }
        this.cancellationReason = cancellationReason != null ? cancellationReason.trim() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Donation donation = (Donation) o;
        return getId() != null && Objects.equals(getId(), donation.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
