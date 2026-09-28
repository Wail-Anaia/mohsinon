package com.mohsinon.modules.donations.service;

import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.dto.CreateDonationRequest;
import com.mohsinon.modules.donations.dto.DonationResponse;
import com.mohsinon.modules.donations.dto.PublicDonationResponse;
import com.mohsinon.modules.donations.dto.ReserveDonationRequest;
import com.mohsinon.modules.donations.dto.UpdateDonationRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface DonationService {

    /**
     * Creates a new donation listing for the authenticated user.
     * Starts in DRAFT status.
     *
     * @param request Details of the donation to create
     * @return Created Donation response
     */
    DonationResponse createDonation(CreateDonationRequest request);

    /**
     * Updates an existing donation. Restricted to the donation owner.
     *
     * @param donationId Unique ID of the donation
     * @param request    Fields to update
     * @return Updated Donation response
     */
    DonationResponse updateDonation(UUID donationId, UpdateDonationRequest request);

    /**
     * Publishes a draft donation, transitioning it to AVAILABLE status.
     * Restricted to the donation owner.
     *
     * @param donationId Unique ID of the donation
     * @return Updated Donation response
     */
    DonationResponse publishDonation(UUID donationId);

    /**
     * Reserves an available donation for the authenticated beneficiary.
     *
     * @param donationId Unique ID of the donation
     * @param request    Optional reservation details (note)
     * @return Updated Donation response
     */
    DonationResponse reserveDonation(UUID donationId, ReserveDonationRequest request);

    /**
     * Cancels an active reservation, returning the donation to AVAILABLE status.
     * Restricted to the assigned beneficiary, donor, associated mosque manager, or admin.
     *
     * @param donationId Unique ID of the donation
     * @return Updated Donation response
     */
    DonationResponse cancelReservation(UUID donationId);

    /**
     * Marks a reserved donation as completed.
     * Restricted to donor, assigned beneficiary, associated mosque manager, or admin.
     *
     * @param donationId Unique ID of the donation
     * @return Updated Donation response
     */
    DonationResponse completeDonation(UUID donationId);

    /**
     * Cancels an existing donation. Restricted to donor, associated mosque manager, or admin.
     *
     * @param donationId Unique ID of the donation
     * @param reason     Reason for cancellation
     * @return Updated Donation response
     */
    DonationResponse cancelDonation(UUID donationId, String reason);

    /**
     * Retrieves full donation details by ID (authenticated view).
     *
     * @param donationId Unique ID of the donation
     * @return Donation response
     */
    DonationResponse getDonationById(UUID donationId);

    /**
     * Retrieves public donation details by ID. Strictly returns only AVAILABLE donations.
     *
     * @param donationId Unique ID of the donation
     * @return Public Donation response
     */
    PublicDonationResponse getPublicDonationById(UUID donationId);

    /**
     * Paginated listing of public AVAILABLE donations.
     *
     * @param pageable Pagination parameters
     * @return PageResponse of PublicDonationResponse
     */
    PageResponse<PublicDonationResponse> getPublicDonations(Pageable pageable);

    /**
     * Searches public AVAILABLE donations filtered by category.
     *
     * @param category Donation category filter
     * @param pageable Pagination parameters
     * @return PageResponse of PublicDonationResponse
     */
    PageResponse<PublicDonationResponse> searchPublicDonationsByCategory(DonationCategory category, Pageable pageable);

    /**
     * Searches public AVAILABLE donations by city (case-insensitive).
     *
     * @param city     City name
     * @param pageable Pagination parameters
     * @return PageResponse of PublicDonationResponse
     */
    PageResponse<PublicDonationResponse> searchPublicDonationsByCity(String city, Pageable pageable);

    /**
     * Discovers public AVAILABLE donations within a geographic radius (in km).
     *
     * @param latitude  Center latitude
     * @param longitude Center longitude
     * @param radiusKm  Search radius in kilometers
     * @param pageable  Pagination parameters
     * @return PageResponse of PublicDonationResponse
     */
    PageResponse<PublicDonationResponse> searchPublicDonationsInRadius(double latitude, double longitude, double radiusKm, Pageable pageable);

    /**
     * Retrieves donations owned by the authenticated user.
     *
     * @param pageable Pagination parameters
     * @return PageResponse of DonationResponse
     */
    PageResponse<DonationResponse> getMyDonations(Pageable pageable);

    /**
     * Retrieves all donations registered by a specific donor.
     *
     * @param donorId Unique ID of the donor
     * @return List of Donation responses
     */
    List<DonationResponse> getDonationsByDonor(UUID donorId);
}
