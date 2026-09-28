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
 * Public Donation response for open community discovery and browsing.
 * Strictly privacy-safe: conceals donor identity, beneficiary identity, exact location coordinates,
 * contact details, and internal audit/governance records.
 */
public class PublicDonationResponse {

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
    private String city;
    private String countryCode;
    private UUID mosqueId;
    private Instant publishedAt;
    private Instant createdAt;

    public PublicDonationResponse() {
    }

    public PublicDonationResponse(UUID id, String title, String description, DonationCategory category,
                                  DonationStatus status, ItemCondition itemCondition, PickupMode pickupMode,
                                  Integer quantity, String unit, GeoLocation location, String city,
                                  String countryCode, UUID mosqueId, Instant publishedAt, Instant createdAt) {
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
        this.city = city;
        this.countryCode = countryCode;
        this.mosqueId = mosqueId;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
    }

    public static PublicDonationResponse from(Donation donation) {
        if (donation == null) {
            return null;
        }

        GeoLocation approxLocation = donation.getLocation() != null ? donation.getLocation().toApproximate() : null;
        String city = donation.getLocation() != null ? donation.getLocation().getCity() : null;
        String countryCode = donation.getLocation() != null ? donation.getLocation().getCountryCode() : null;

        return new PublicDonationResponse(
                donation.getId(),
                donation.getTitle(),
                donation.getDescription(),
                donation.getCategory(),
                donation.getStatus(),
                donation.getItemCondition(),
                donation.getPickupMode(),
                donation.getQuantity(),
                donation.getUnit(),
                approxLocation,
                city,
                countryCode,
                donation.getMosqueId(),
                donation.getPublishedAt(),
                donation.getCreatedAt()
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
