package com.mohsinon.modules.mosques.service;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.exception.ConflictException;
import com.mohsinon.core.exception.ResourceNotFoundException;
import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.domain.MosqueStatus;
import com.mohsinon.modules.mosques.dto.CreateMosqueRequest;
import com.mohsinon.modules.mosques.dto.MosqueResponse;
import com.mohsinon.modules.mosques.dto.PublicMosqueResponse;
import com.mohsinon.modules.mosques.dto.UpdateMosqueRequest;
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
public class DefaultMosqueService implements MosqueService {

    private static final Logger log = LoggerFactory.getLogger(DefaultMosqueService.class);
    private static final double KM_PER_DEGREE_LAT = 111.0;

    private final MosqueRepository mosqueRepository;

    public DefaultMosqueService(MosqueRepository mosqueRepository) {
        this.mosqueRepository = mosqueRepository;
    }

    @Override
    public MosqueResponse createMosque(CreateMosqueRequest request, UUID registeringUserId) {
        if (registeringUserId == null) {
            throw new IllegalArgumentException("Registering user ID must not be null.");
        }
        if (request == null) {
            throw new IllegalArgumentException("Create mosque request must not be null.");
        }

        String trimmedName = request.getName() != null ? request.getName().trim() : null;
        String trimmedCity = request.getCity() != null ? request.getCity().trim() : null;

        if (trimmedName != null && trimmedCity != null) {
            if (mosqueRepository.existsByNameIgnoreCaseAndLocationCityIgnoreCase(trimmedName, trimmedCity)) {
                throw new ConflictException(
                        "MOSQUE_ALREADY_EXISTS",
                        String.format("A mosque named '%s' already exists in city '%s'.", trimmedName, trimmedCity)
                );
            }
        }

        GeoLocation location = null;
        if (request.getLatitude() != null || request.getLongitude() != null || trimmedCity != null || request.getCountryCode() != null) {
            location = new GeoLocation(
                    request.getLatitude(),
                    request.getLongitude(),
                    trimmedCity,
                    request.getCountryCode()
            );
        }

        Mosque mosque = new Mosque(
                trimmedName,
                request.getDescription(),
                request.getAddress(),
                request.getNeighborhood(),
                request.getPostalCode(),
                location,
                request.getCapacity(),
                request.getContactPhone(),
                request.getContactEmail(),
                request.getWebsite(),
                registeringUserId
        );

        Mosque saved = mosqueRepository.save(mosque);
        log.info("Registered new mosque '{}' (ID: {}) in PENDING_VERIFICATION status by user {}",
                saved.getName(), saved.getId(), registeringUserId);

        return MosqueResponse.from(saved);
    }

    @Override
    public MosqueResponse updateMosque(UUID mosqueId, UpdateMosqueRequest request) {
        if (mosqueId == null) {
            throw new IllegalArgumentException("Mosque ID must not be null.");
        }
        if (request == null) {
            throw new IllegalArgumentException("Update mosque request must not be null.");
        }

        Mosque mosque = mosqueRepository.findById(mosqueId)
                .orElseThrow(() -> new ResourceNotFoundException("Mosque", mosqueId));

        if (request.getName() != null) {
            mosque.setName(request.getName());
        }
        if (request.getDescription() != null) {
            mosque.setDescription(request.getDescription());
        }
        if (request.getAddress() != null) {
            mosque.setAddress(request.getAddress());
        }
        if (request.getNeighborhood() != null) {
            mosque.setNeighborhood(request.getNeighborhood());
        }
        if (request.getPostalCode() != null) {
            mosque.setPostalCode(request.getPostalCode());
        }
        if (request.getCapacity() != null) {
            mosque.setCapacity(request.getCapacity());
        }
        if (request.getContactPhone() != null) {
            mosque.setContactPhone(request.getContactPhone());
        }
        if (request.getContactEmail() != null) {
            mosque.setContactEmail(request.getContactEmail());
        }
        if (request.getWebsite() != null) {
            mosque.setWebsite(request.getWebsite());
        }

        GeoLocation currentLoc = mosque.getLocation();
        Double lat = request.getLatitude() != null ? request.getLatitude() : (currentLoc != null ? currentLoc.getLatitude() : null);
        Double lon = request.getLongitude() != null ? request.getLongitude() : (currentLoc != null ? currentLoc.getLongitude() : null);
        String city = request.getCity() != null ? request.getCity().trim() : (currentLoc != null ? currentLoc.getCity() : null);
        String countryCode = request.getCountryCode() != null ? request.getCountryCode().trim() : (currentLoc != null ? currentLoc.getCountryCode() : null);

        if (lat != null || lon != null || city != null || countryCode != null) {
            mosque.setLocation(new GeoLocation(lat, lon, city, countryCode));
        }

        Mosque updated = mosqueRepository.save(mosque);
        log.info("Updated mosque '{}' (ID: {})", updated.getName(), updated.getId());

        return MosqueResponse.from(updated);
    }

    @Override
    public MosqueResponse verifyMosque(UUID mosqueId, UUID adminUserId) {
        if (mosqueId == null) {
            throw new IllegalArgumentException("Mosque ID must not be null.");
        }
        if (adminUserId == null) {
            throw new IllegalArgumentException("Admin user ID must not be null.");
        }

        Mosque mosque = mosqueRepository.findById(mosqueId)
                .orElseThrow(() -> new ResourceNotFoundException("Mosque", mosqueId));

        mosque.verify(adminUserId);
        Mosque saved = mosqueRepository.save(mosque);
        log.info("Mosque '{}' (ID: {}) VERIFIED by admin {}", saved.getName(), saved.getId(), adminUserId);

        return MosqueResponse.from(saved);
    }

    @Override
    public MosqueResponse rejectMosque(UUID mosqueId, UUID adminUserId) {
        if (mosqueId == null) {
            throw new IllegalArgumentException("Mosque ID must not be null.");
        }
        if (adminUserId == null) {
            throw new IllegalArgumentException("Admin user ID must not be null.");
        }

        Mosque mosque = mosqueRepository.findById(mosqueId)
                .orElseThrow(() -> new ResourceNotFoundException("Mosque", mosqueId));

        mosque.reject(adminUserId);
        Mosque saved = mosqueRepository.save(mosque);
        log.info("Mosque '{}' (ID: {}) REJECTED by admin {}", saved.getName(), saved.getId(), adminUserId);

        return MosqueResponse.from(saved);
    }

    @Override
    public MosqueResponse deactivateMosque(UUID mosqueId) {
        if (mosqueId == null) {
            throw new IllegalArgumentException("Mosque ID must not be null.");
        }

        Mosque mosque = mosqueRepository.findById(mosqueId)
                .orElseThrow(() -> new ResourceNotFoundException("Mosque", mosqueId));

        mosque.deactivate();
        Mosque saved = mosqueRepository.save(mosque);
        log.info("Mosque '{}' (ID: {}) DEACTIVATED", saved.getName(), saved.getId());

        return MosqueResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MosqueResponse getMosqueById(UUID mosqueId) {
        if (mosqueId == null) {
            throw new IllegalArgumentException("Mosque ID must not be null.");
        }

        Mosque mosque = mosqueRepository.findById(mosqueId)
                .orElseThrow(() -> new ResourceNotFoundException("Mosque", mosqueId));

        return MosqueResponse.from(mosque);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicMosqueResponse getPublicMosqueById(UUID mosqueId) {
        if (mosqueId == null) {
            throw new IllegalArgumentException("Mosque ID must not be null.");
        }

        Mosque mosque = mosqueRepository.findByIdAndStatus(mosqueId, MosqueStatus.VERIFIED)
                .orElseThrow(() -> new ResourceNotFoundException("Mosque", mosqueId));

        return PublicMosqueResponse.from(mosque);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicMosqueResponse> getPublicMosques(Pageable pageable) {
        Page<Mosque> page = mosqueRepository.findByStatus(MosqueStatus.VERIFIED, pageable);
        return PageResponse.from(page, PublicMosqueResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicMosqueResponse> searchPublicMosquesByCity(String city, Pageable pageable) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City name must not be blank.");
        }

        Page<Mosque> page = mosqueRepository.findByStatusAndLocationCityIgnoreCase(
                MosqueStatus.VERIFIED, city.trim(), pageable);
        return PageResponse.from(page, PublicMosqueResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PublicMosqueResponse> searchPublicMosquesInRadius(double latitude, double longitude,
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

        Page<Mosque> page = mosqueRepository.findByStatusAndBoundingBox(
                MosqueStatus.VERIFIED, minLat, maxLat, minLon, maxLon, pageable);

        return PageResponse.from(page, PublicMosqueResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MosqueResponse> getMosquesRegisteredBy(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }

        List<Mosque> mosques = mosqueRepository.findByRegisteredBy(userId);
        return mosques.stream().map(MosqueResponse::from).toList();
    }
}
