package com.mohsinon.modules.donations.dto;

import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class UpdateDonationRequest {

    @Size(max = Donation.MAX_TITLE_LENGTH, message = "Title must not exceed 150 characters")
    private String title;

    @Size(max = Donation.MAX_DESCRIPTION_LENGTH, message = "Description must not exceed 1500 characters")
    private String description;

    private DonationCategory category;

    private ItemCondition itemCondition;

    private PickupMode pickupMode;

    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @Size(max = Donation.MAX_UNIT_LENGTH, message = "Unit must not exceed 30 characters")
    private String unit;

    private Double latitude;
    private Double longitude;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 3, message = "Country code must not exceed 3 characters")
    private String countryCode;

    private UUID mosqueId;

    public UpdateDonationRequest() {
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
}
