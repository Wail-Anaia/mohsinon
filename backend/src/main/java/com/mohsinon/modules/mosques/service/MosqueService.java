package com.mohsinon.modules.mosques.service;

import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.modules.mosques.dto.CreateMosqueRequest;
import com.mohsinon.modules.mosques.dto.MosqueResponse;
import com.mohsinon.modules.mosques.dto.PublicMosqueResponse;
import com.mohsinon.modules.mosques.dto.UpdateMosqueRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface MosqueService {

    /**
     * Registers a new Mosque. Always starts in PENDING_VERIFICATION status.
     *
     * @param request           Details of the mosque to register
     * @param registeringUserId Unique ID of the registering user
     * @return Created Mosque response
     */
    MosqueResponse createMosque(CreateMosqueRequest request, UUID registeringUserId);

    /**
     * Updates an existing Mosque's information.
     *
     * @param mosqueId Unique ID of the mosque
     * @param request  Updated fields
     * @return Updated Mosque response
     */
    MosqueResponse updateMosque(UUID mosqueId, UpdateMosqueRequest request);

    /**
     * Verifies a pending mosque. Restricted to global platform administrators.
     *
     * @param mosqueId    Unique ID of the mosque
     * @param adminUserId ID of the verifying administrator
     * @return Updated Mosque response
     */
    MosqueResponse verifyMosque(UUID mosqueId, UUID adminUserId);

    /**
     * Rejects a pending mosque. Restricted to global platform administrators.
     *
     * @param mosqueId    Unique ID of the mosque
     * @param adminUserId ID of the rejecting administrator
     * @return Updated Mosque response
     */
    MosqueResponse rejectMosque(UUID mosqueId, UUID adminUserId);

    /**
     * Deactivates an active mosque.
     *
     * @param mosqueId Unique ID of the mosque
     * @return Updated Mosque response
     */
    MosqueResponse deactivateMosque(UUID mosqueId);

    /**
     * Retrieves full mosque details by ID (authenticated / internal use).
     *
     * @param mosqueId Unique ID of the mosque
     * @return Mosque response
     */
    MosqueResponse getMosqueById(UUID mosqueId);

    /**
     * Retrieves public mosque details by ID. Strictly returns only VERIFIED mosques.
     * Throws ResourceNotFoundException if mosque does not exist or is not VERIFIED.
     *
     * @param mosqueId Unique ID of the mosque
     * @return Public Mosque response
     */
    PublicMosqueResponse getPublicMosqueById(UUID mosqueId);

    /**
     * Paginated listing of public VERIFIED mosques.
     *
     * @param pageable Pagination parameters
     * @return PageResponse of PublicMosqueResponse
     */
    PageResponse<PublicMosqueResponse> getPublicMosques(Pageable pageable);

    /**
     * Searches public VERIFIED mosques by city (case-insensitive).
     *
     * @param city     City name to search
     * @param pageable Pagination parameters
     * @return PageResponse of PublicMosqueResponse
     */
    PageResponse<PublicMosqueResponse> searchPublicMosquesByCity(String city, Pageable pageable);

    /**
     * Discovers public VERIFIED mosques within a geographic radius (in km).
     *
     * @param latitude  Center latitude
     * @param longitude Center longitude
     * @param radiusKm  Search radius in kilometers
     * @param pageable  Pagination parameters
     * @return PageResponse of PublicMosqueResponse
     */
    PageResponse<PublicMosqueResponse> searchPublicMosquesInRadius(double latitude, double longitude, double radiusKm, Pageable pageable);

    /**
     * Retrieves all mosques registered by a specific user.
     *
     * @param userId Registering user ID
     * @return List of Mosque responses
     */
    List<MosqueResponse> getMosquesRegisteredBy(UUID userId);
}
