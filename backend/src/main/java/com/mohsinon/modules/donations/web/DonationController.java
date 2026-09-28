package com.mohsinon.modules.donations.web;

import com.mohsinon.core.exception.ValidationException;
import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.dto.CancelDonationRequest;
import com.mohsinon.modules.donations.dto.CreateDonationRequest;
import com.mohsinon.modules.donations.dto.DonationResponse;
import com.mohsinon.modules.donations.dto.PublicDonationResponse;
import com.mohsinon.modules.donations.dto.ReserveDonationRequest;
import com.mohsinon.modules.donations.dto.UpdateDonationRequest;
import com.mohsinon.modules.donations.service.DonationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = "Donations & Resource Sharing", description = "Endpoints for creating, managing, and discovering community donations")
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping("/api/v1/donations")
    @Operation(
            summary = "Create a new donation",
            description = "Creates a new donation listing in DRAFT status. The donor ID is resolved securely from the authenticated JWT session.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> createDonation(@Valid @RequestBody CreateDonationRequest request) {
        DonationResponse response = donationService.createDonation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/v1/donations/{id}")
    @Operation(
            summary = "Get private donation details",
            description = "Retrieves full internal details for a donation. Restricted to the donation owner, assigned beneficiary, authorized mosque managers of the associated mosque, and platform administrators.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> getDonationById(@PathVariable("id") UUID id) {
        DonationResponse response = donationService.getDonationById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/v1/donations/{id}")
    @Operation(
            summary = "Update donation details",
            description = "Updates editable details for a donation. Restricted to the donation owner.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> updateDonation(@PathVariable("id") UUID id,
                                                           @Valid @RequestBody UpdateDonationRequest request) {
        DonationResponse response = donationService.updateDonation(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/donations/{id}/publish")
    @Operation(
            summary = "Publish a donation",
            description = "Publishes a draft donation, making it available to the public. Restricted to the donor.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> publishDonation(@PathVariable("id") UUID id) {
        DonationResponse response = donationService.publishDonation(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/donations/{id}/reserve")
    @Operation(
            summary = "Reserve a donation",
            description = "Reserves an available donation for the authenticated beneficiary.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> reserveDonation(
            @PathVariable("id") UUID id,
            @Valid @RequestBody(required = false) ReserveDonationRequest request) {
        DonationResponse response = donationService.reserveDonation(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/donations/{id}/cancel-reservation")
    @Operation(
            summary = "Cancel donation reservation",
            description = "Cancels an active reservation, returning the donation to available status. Restricted to the assigned beneficiary, donor, associated mosque manager, or admin.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> cancelReservation(@PathVariable("id") UUID id) {
        DonationResponse response = donationService.cancelReservation(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/donations/{id}/complete")
    @Operation(
            summary = "Complete donation handoff",
            description = "Marks a reserved donation as completed. Restricted to donor, assigned beneficiary, associated mosque manager, or admin.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> completeDonation(@PathVariable("id") UUID id) {
        DonationResponse response = donationService.completeDonation(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/donations/{id}/cancel")
    @Operation(
            summary = "Cancel a donation",
            description = "Cancels a donation. Restricted to donor, associated mosque manager, or admin.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<DonationResponse> cancelDonation(
            @PathVariable("id") UUID id,
            @Valid @RequestBody(required = false) CancelDonationRequest request) {
        String reason = request != null ? request.getReason() : null;
        DonationResponse response = donationService.cancelDonation(id, reason);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/v1/public/donations")
    @Operation(
            summary = "Discover available donations",
            description = "Publicly lists and searches available donations with support for pagination, category filtering, city filtering, and radius/geographic discovery."
    )
    public ResponseEntity<PageResponse<PublicDonationResponse>> getPublicDonations(
            @RequestParam(value = "category", required = false) DonationCategory category,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "lat", required = false) Double latitude,
            @RequestParam(value = "lon", required = false) Double longitude,
            @RequestParam(value = "radius", required = false) Double radiusKm,
            @PageableDefault(size = 20) Pageable pageable) {

        boolean hasAnyGeo = latitude != null || longitude != null || radiusKm != null;
        if (hasAnyGeo) {
            if (latitude == null || longitude == null || radiusKm == null) {
                throw new ValidationException("Geographic search requires latitude, longitude, and radius to be provided together.");
            }
            return ResponseEntity.ok(donationService.searchPublicDonationsInRadius(latitude, longitude, radiusKm, pageable));
        }

        if (category != null) {
            return ResponseEntity.ok(donationService.searchPublicDonationsByCategory(category, pageable));
        }

        if (city != null && !city.trim().isEmpty()) {
            return ResponseEntity.ok(donationService.searchPublicDonationsByCity(city.trim(), pageable));
        }

        return ResponseEntity.ok(donationService.getPublicDonations(pageable));
    }

    @GetMapping("/api/v1/public/donations/{id}")
    @Operation(
            summary = "Get public donation details",
            description = "Retrieves public details for an available donation. Returns 404 if the donation does not exist or is not in AVAILABLE status."
    )
    public ResponseEntity<PublicDonationResponse> getPublicDonationById(@PathVariable("id") UUID id) {
        PublicDonationResponse response = donationService.getPublicDonationById(id);
        return ResponseEntity.ok(response);
    }
}
