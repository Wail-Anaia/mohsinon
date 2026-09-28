package com.mohsinon.modules.donations.service;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.exception.ForbiddenException;
import com.mohsinon.core.exception.ResourceNotFoundException;
import com.mohsinon.core.exception.ValidationException;
import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.core.security.CurrentUserProvider;
import com.mohsinon.core.security.authorization.model.PermissionType;
import com.mohsinon.core.security.authorization.model.ResourceContext;
import com.mohsinon.core.security.authorization.service.AuthorizationService;
import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;
import com.mohsinon.modules.donations.dto.CreateDonationRequest;
import com.mohsinon.modules.donations.dto.DonationResponse;
import com.mohsinon.modules.donations.dto.PublicDonationResponse;
import com.mohsinon.modules.donations.dto.ReserveDonationRequest;
import com.mohsinon.modules.donations.dto.UpdateDonationRequest;
import com.mohsinon.modules.donations.repository.DonationRepository;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.repository.MosqueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DefaultDonationService implements DonationService {

    private static final Logger log = LoggerFactory.getLogger(DefaultDonationService.class);
    private static final double KM_PER_DEGREE_LAT = 111.0;

    private final DonationRepository donationRepository;
    private final MosqueRepository mosqueRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AuthorizationService authorizationService;

    public DefaultDonationService(DonationRepository donationRepository,
                                  MosqueRepository mosqueRepository,
                                  CurrentUserProvider currentUserProvider,
                                  AuthorizationService authorizationService) {
        this.donationRepository = donationRepository;
        this.mosqueRepository = mosqueRepository;
        this.currentUserProvider = currentUserProvider;
        this.authorizationService = authorizationService;
    }

    @Override
    public DonationResponse createDonation(CreateDonationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Create donation request must not be null.");
        }

        UUID currentUserId = currentUserProvider.requireCurrentUserId();

        if (request.getMosqueId() != null) {
            if (!mosqueRepository.existsById(request.getMosqueId())) {
                throw new ResourceNotFoundException("Mosque", request.getMosqueId());
            }
        }

        GeoLocation location = null;
        String trimmedCity = request.getCity() != null ? request.getCity().trim() : null;
        String trimmedCountry = request.getCountryCode() != null ? request.getCountryCode().trim() : null;

        if (request.getLatitude() != null || request.getLongitude() != null || trimmedCity != null || trimmedCountry != null) {
            location = new GeoLocation(
                    request.getLatitude(),
                    request.getLongitude(),
                    trimmedCity,
                    trimmedCountry
            );
        }

        Donation donation = new Donation(
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getItemCondition() != null ? request.getItemCondition() : ItemCondition.GOOD,
                request.getPickupMode() != null ? request.getPickupMode() : PickupMode.DIRECT,
                request.getQuantity() != null ? request.getQuantity() : 1,
                request.getUnit(),
                location,
                currentUserId,
                request.getMosqueId()
        );

        Donation saved = donationRepository.save(donation);
        log.info("Created donation '{}' (ID: {}) in DRAFT status by user {}", saved.getTitle(), saved.getId(), currentUserId);

        return DonationResponse.from(saved);
    }

    @Override
    public DonationResponse updateDonation(UUID donationId, UpdateDonationRequest request) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }
        if (request == null) {
            throw new IllegalArgumentException("Update donation request must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (!donation.getDonorId().equals(currentUserId)) {
            log.warn("User {} attempted to update donation {} owned by {}", currentUserId, donationId, donation.getDonorId());
            throw new ForbiddenException("You do not have permission to update this donation.");
        }

        if (request.getMosqueId() != null && !request.getMosqueId().equals(donation.getMosqueId())) {
            if (!mosqueRepository.existsById(request.getMosqueId())) {
                throw new ResourceNotFoundException("Mosque", request.getMosqueId());
            }
            donation.setMosqueId(request.getMosqueId());
        }

        if (request.getTitle() != null) {
            donation.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            donation.setDescription(request.getDescription());
        }
        if (request.getCategory() != null) {
            donation.setCategory(request.getCategory());
        }
        if (request.getItemCondition() != null) {
            donation.setItemCondition(request.getItemCondition());
        }
        if (request.getPickupMode() != null) {
            donation.setPickupMode(request.getPickupMode());
        }
        if (request.getQuantity() != null) {
            donation.setQuantity(request.getQuantity());
        }
        if (request.getUnit() != null) {
            donation.setUnit(request.getUnit());
        }

        GeoLocation currentLoc = donation.getLocation();
        Double lat = request.getLatitude() != null ? request.getLatitude() : (currentLoc != null ? currentLoc.getLatitude() : null);
        Double lon = request.getLongitude() != null ? request.getLongitude() : (currentLoc != null ? currentLoc.getLongitude() : null);
        String city = request.getCity() != null ? request.getCity().trim() : (currentLoc != null ? currentLoc.getCity() : null);
        String countryCode = request.getCountryCode() != null ? request.getCountryCode().trim() : (currentLoc != null ? currentLoc.getCountryCode() : null);

        if (lat != null || lon != null || city != null || countryCode != null) {
            donation.setLocation(new GeoLocation(lat, lon, city, countryCode));
        }

        Donation updated = donationRepository.save(donation);
        log.info("Updated donation '{}' (ID: {}) by owner {}", updated.getTitle(), updated.getId(), currentUserId);

        return DonationResponse.from(updated);
    }

    @Override
    public DonationResponse publishDonation(UUID donationId) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (!donation.getDonorId().equals(currentUserId)) {
            log.warn("User {} attempted to publish donation {} owned by {}", currentUserId, donationId, donation.getDonorId());
            throw new ForbiddenException("You do not have permission to publish this donation.");
        }

        validateMosqueRelayVerification(donation);

        donation.publish();
        Donation saved = donationRepository.save(donation);
        log.info("Donation '{}' (ID: {}) published to AVAILABLE status by owner {}", saved.getTitle(), saved.getId(), currentUserId);

        return DonationResponse.from(saved);
    }

    @Override
    public DonationResponse reserveDonation(UUID donationId, ReserveDonationRequest request) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (donation.getDonorId().equals(currentUserId)) {
            throw new IllegalArgumentException("Donor cannot reserve their own donation.");
        }

        validateMosqueRelayVerification(donation);

        donation.reserve(currentUserId);
        Donation saved = donationRepository.save(donation);
        log.info("Donation '{}' (ID: {}) reserved by beneficiary {}", saved.getTitle(), saved.getId(), currentUserId);

        return DonationResponse.from(saved);
    }

    @Override
    public DonationResponse cancelReservation(UUID donationId) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (!canCancelReservation(donation, currentUserId)) {
            log.warn("User {} denied permission to cancel reservation for donation {}", currentUserId, donationId);
            throw new ForbiddenException("You do not have permission to cancel this reservation.");
        }

        donation.cancelReservation();
        Donation saved = donationRepository.save(donation);
        log.info("Reservation on donation '{}' (ID: {}) cancelled by user {}", saved.getTitle(), saved.getId(), currentUserId);

        return DonationResponse.from(saved);
    }

    @Override
    public DonationResponse completeDonation(UUID donationId) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (!canCompleteDonation(donation, currentUserId)) {
            log.warn("User {} denied permission to complete donation {}", currentUserId, donationId);
            throw new ForbiddenException("You do not have permission to complete this donation.");
        }

        donation.complete();
        Donation saved = donationRepository.save(donation);
        log.info("Donation '{}' (ID: {}) marked as COMPLETED by user {}", saved.getTitle(), saved.getId(), currentUserId);

        return DonationResponse.from(saved);
    }

    @Override
    public DonationResponse cancelDonation(UUID donationId, String reason) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (!canCancelDonation(donation, currentUserId)) {
            log.warn("User {} denied permission to cancel donation {}", currentUserId, donationId);
            throw new ForbiddenException("You do not have permission to cancel this donation.");
        }

        donation.cancel(reason);
        Donation saved = donationRepository.save(donation);
        log.info("Donation '{}' (ID: {}) CANCELLED by user {}", saved.getTitle(), saved.getId(), currentUserId);

        return DonationResponse.from(saved);
    }

    private void validateMosqueRelayVerification(Donation donation) {
        if (donation.getPickupMode() == PickupMode.MOSQUE_RELAY && donation.getMosqueId() != null) {
            Mosque mosque = mosqueRepository.findById(donation.getMosqueId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mosque", donation.getMosqueId()));
            if (!mosque.isVerified()) {
                throw new ValidationException("Associated mosque must be verified for MOSQUE_RELAY donations.");
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DonationResponse getDonationById(UUID donationId) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        if (!canAccessPrivateDonation(donation, currentUserId)) {
            log.warn("User {} denied access to private details of donation {}", currentUserId, donationId);
            throw new ForbiddenException("You do not have permission to view private details of this donation.");
        }

        return DonationResponse.from(donation);
    }

    private boolean canAccessPrivateDonation(Donation donation, UUID userId) {
        if (authorizationService.isAdmin(userId)) {
            return true;
        }
        if (donation.getDonorId().equals(userId)) {
            return true;
        }
        if (donation.getBeneficiaryId() != null && donation.getBeneficiaryId().equals(userId)) {
            return true;
        }
        if (donation.getMosqueId() != null) {
            return authorizationService.hasPermission(userId, PermissionType.DONATION_MANAGE, ResourceContext.mosque(donation.getMosqueId()));
        }
        return false;
    }

    private boolean canCancelReservation(Donation donation, UUID userId) {
        if (authorizationService.isAdmin(userId)) {
            return true;
        }
        if (donation.getDonorId().equals(userId)) {
            return true;
        }
        if (donation.getBeneficiaryId() != null && donation.getBeneficiaryId().equals(userId)) {
            return true;
        }
        if (donation.getMosqueId() != null) {
            return authorizationService.hasPermission(userId, PermissionType.DONATION_MANAGE, ResourceContext.mosque(donation.getMosqueId()));
        }
        return false;
    }

    private boolean canCompleteDonation(Donation donation, UUID userId) {
        if (authorizationService.isAdmin(userId)) {
            return true;
        }
        if (donation.getDonorId().equals(userId)) {
            return true;
        }
        if (donation.getBeneficiaryId() != null && donation.getBeneficiaryId().equals(userId)) {
            return true;
        }
        if (donation.getMosqueId() != null) {
            return authorizationService.hasPermission(userId, PermissionType.DONATION_MANAGE, ResourceContext.mosque(donation.getMosqueId()));
        }
        return false;
    }

    private boolean canCancelDonation(Donation donation, UUID userId) {
        if (authorizationService.isAdmin(userId)) {
            return true;
        }
        if (donation.getDonorId().equals(userId)) {
            return true;
        }
        if (donation.getMosqueId() != null) {
            return authorizationService.hasPermission(userId, PermissionType.DONATION_MANAGE, ResourceContext.mosque(donation.getMosqueId()));
        }
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public PublicDonationResponse getPublicDonationById(UUID donationId) {
        if (donationId == null) {
            throw new IllegalArgumentException("Donation ID must not be null.");
        }

        Donation donation = donationRepository.findByIdAndStatus(donationId, DonationStatus.AVAILABLE)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", donationId));

        return PublicDonationResponse.from(donation);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicDonationResponse> getPublicDonations(Pageable pageable) {
        Page<Donation> page = donationRepository.findByStatus(DonationStatus.AVAILABLE, pageable);
        return PageResponse.from(page, PublicDonationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicDonationResponse> searchPublicDonationsByCategory(DonationCategory category, Pageable pageable) {
        if (category == null) {
            throw new IllegalArgumentException("Donation category must not be null.");
        }

        Page<Donation> page = donationRepository.findByStatusAndCategory(DonationStatus.AVAILABLE, category, pageable);
        return PageResponse.from(page, PublicDonationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicDonationResponse> searchPublicDonationsByCity(String city, Pageable pageable) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City name must not be blank.");
        }

        Page<Donation> page = donationRepository.findByStatusAndLocationCityIgnoreCase(
                DonationStatus.AVAILABLE, city.trim(), pageable);
        return PageResponse.from(page, PublicDonationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicDonationResponse> searchPublicDonationsInRadius(double latitude, double longitude,
                                                                             double radiusKm, Pageable pageable) {
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees.");
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees.");
        }
        if (radiusKm <= 0) {
            throw new IllegalArgumentException("Radius must be greater than zero.");
        }

        double deltaLat = radiusKm / KM_PER_DEGREE_LAT;
        double cosLat = Math.cos(Math.toRadians(latitude));
        double deltaLon = radiusKm / (KM_PER_DEGREE_LAT * (cosLat != 0 ? Math.abs(cosLat) : 1.0));

        double minLat = Math.max(-90.0, latitude - deltaLat);
        double maxLat = Math.min(90.0, latitude + deltaLat);
        double minLon = Math.max(-180.0, longitude - deltaLon);
        double maxLon = Math.min(180.0, longitude + deltaLon);

        Page<Donation> page = donationRepository.findByStatusAndBoundingBox(
                DonationStatus.AVAILABLE, minLat, maxLat, minLon, maxLon, pageable);

        return PageResponse.from(page, PublicDonationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationResponse> getMyDonations(Pageable pageable) {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        Page<Donation> page = donationRepository.findByDonorId(currentUserId, pageable);
        return PageResponse.from(page, DonationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationResponse> getDonationsByDonor(UUID donorId) {
        if (donorId == null) {
            throw new IllegalArgumentException("Donor ID must not be null.");
        }

        List<Donation> donations = donationRepository.findByDonorId(donorId);
        return donations.stream().map(DonationResponse::from).toList();
    }
}
