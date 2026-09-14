package com.mohsinon.modules.mosques.dto;

import com.mohsinon.modules.mosques.domain.Mosque;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateMosqueRequest {

    @NotBlank(message = "Mosque name is required")
    @Size(max = Mosque.MAX_NAME_LENGTH, message = "Mosque name must not exceed 150 characters")
    private String name;

    @Size(max = Mosque.MAX_DESCRIPTION_LENGTH, message = "Description must not exceed 1000 characters")
    private String description;

    @NotBlank(message = "Address is required")
    @Size(max = Mosque.MAX_ADDRESS_LENGTH, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = Mosque.MAX_NEIGHBORHOOD_LENGTH, message = "Neighborhood must not exceed 100 characters")
    private String neighborhood;

    @Size(max = Mosque.MAX_POSTAL_CODE_LENGTH, message = "Postal code must not exceed 20 characters")
    private String postalCode;

    private Double latitude;
    private Double longitude;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 3, message = "Country code must not exceed 3 characters")
    private String countryCode;

    @Positive(message = "Capacity must be greater than zero")
    private Integer capacity;

    @Size(max = Mosque.MAX_PHONE_LENGTH, message = "Contact phone must not exceed 30 characters")
    private String contactPhone;

    @Email(message = "Contact email must be a valid email address")
    @Size(max = Mosque.MAX_EMAIL_LENGTH, message = "Contact email must not exceed 255 characters")
    private String contactEmail;

    @Size(max = Mosque.MAX_WEBSITE_LENGTH, message = "Website URL must not exceed 255 characters")
    private String website;

    public CreateMosqueRequest() {
    }

    public CreateMosqueRequest(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public CreateMosqueRequest(String name, String description, String address, String neighborhood,
                               String postalCode, Double latitude, Double longitude, String city,
                               String countryCode, Integer capacity, String contactPhone,
                               String contactEmail, String website) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.neighborhood = neighborhood;
        this.postalCode = postalCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.city = city;
        this.countryCode = countryCode;
        this.capacity = capacity;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.website = website;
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
}
