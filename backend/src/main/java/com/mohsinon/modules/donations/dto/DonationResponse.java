package com.mohsinon.modules.donations.dto;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;

import java.time.Instant;
import java.util.UUID;

/**
 * Complete Donation response for authenticated users, donation owners, beneficiaries, and administrators.
 * Includes lifecycle timestamps, internal audit identifiers, and reservation/completion records.
 */
public class DonationResponse {

    private UUID id;
    private String title;
    private String description;
    private DonationCategory category;
    private DonationStatus status;
    private ItemCondition itemCondition;
    private PickupMode pickupMode;
    private Integer quantity;
    private String unit;
    private GeoLocation location;
    private UUID donorId;
    private UUID beneficiaryId;
    private UUID mosqueId;
    private Instant publishedAt;
    private Instant reservedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private String cancellationReason;
    private Instant createdAt;
    private Instant updatedAt;

    public DonationResponse() {
    }

    public DonationResponse(UUID id, String title, String description, DonationCategory category,
                            DonationStatus status, ItemCondition itemCondition, PickupMode pickupMode,
                            Integer quantity, String unit, GeoLocation location, UUID donorId,
                            UUID beneficiaryId, UUID mosqueId, Instant publishedAt, Instant reservedAt,
                            Instant completedAt, Instant cancelledAt, String cancellationReason,
                            Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.itemCondition = itemCondition;
        this.pickupMode = pickupMode;
        this.quantity = quantity;
        this.unit = unit;
        this.location = location;
        this.donorId = donorId;
        this.beneficiaryId = beneficiaryId;
        this.mosqueId = mosqueId;
        this.publishedAt = publishedAt;
        this.reservedAt = reservedAt;
        this.completedAt = completedAt;
        this.cancelledAt = cancelledAt;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static DonationResponse from(Donation donation) {
        if (donation == null) {
            return null;
        }
        return new DonationResponse(
                donation.getId(),
                donation.getTitle(),
                donation.getDescription(),
                donation.getCategory(),
                donation.getStatus(),
                donation.getItemCondition(),
                donation.getPickupMode(),
                donation.getQuantity(),
                donation.getUnit(),
                donation.getLocation(),
                donation.getDonorId(),
                donation.getBeneficiaryId(),
                donation.getMosqueId(),
                donation.getPublishedAt(),
                donation.getReservedAt(),
                donation.getCompletedAt(),
                donation.getCancelledAt(),
                donation.getCancellationReason(),
                donation.getCreatedAt(),
                donation.getUpdatedAt()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DonationCategory getCategory() {
        return category;
    }

    public void setCategory(DonationCategory category) {
        this.category = category;
    }

    public DonationStatus getStatus() {
        return status;
    }

    public void setStatus(DonationStatus status) {
        this.status = status;
    }

    public ItemCondition getItemCondition() {
        return itemCondition;
    }

    public void setItemCondition(ItemCondition itemCondition) {
        this.itemCondition = itemCondition;
    }

    public PickupMode getPickupMode() {
        return pickupMode;
    }

    public void setPickupMode(PickupMode pickupMode) {
        this.pickupMode = pickupMode;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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
        this.cancellationReason = cancellationReason;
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
