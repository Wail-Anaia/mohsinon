package com.mohsinon.modules.mosques.web;

import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.core.security.CurrentUserProvider;
import com.mohsinon.modules.mosques.dto.CreateMosqueRequest;
import com.mohsinon.modules.mosques.dto.MosqueResponse;
import com.mohsinon.modules.mosques.dto.PublicMosqueResponse;
import com.mohsinon.modules.mosques.dto.UpdateMosqueRequest;
import com.mohsinon.modules.mosques.service.MosqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = "Mosques & Local Hubs", description = "Endpoints for registering, managing, and discovering mosques")
public class MosqueController {

    private final MosqueService mosqueService;
    private final CurrentUserProvider currentUserProvider;

    public MosqueController(MosqueService mosqueService, CurrentUserProvider currentUserProvider) {
        this.mosqueService = mosqueService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/api/v1/mosques")
    @Operation(
            summary = "Register a new mosque",
            description = "Creates a new mosque profile in PENDING_VERIFICATION status. The registering user ID is securely resolved from the authenticated JWT session.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<MosqueResponse> registerMosque(@Valid @RequestBody CreateMosqueRequest request) {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        MosqueResponse response = mosqueService.createMosque(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/v1/mosques/{id}")
    @PreAuthorize("@authz.hasPermission(principal, 'MOSQUE_VIEW', 'MOSQUE', #id)")
    @Operation(
            summary = "Get authenticated mosque details",
            description = "Retrieves full internal details for a mosque. Requires authentication and active user status.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<MosqueResponse> getMosqueById(@PathVariable("id") UUID id) {
        MosqueResponse response = mosqueService.getMosqueById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/v1/mosques/{id}")
    @PreAuthorize("@authz.canManageMosque(principal, #id)")
    @Operation(
            summary = "Update mosque details",
            description = "Updates editable details for a mosque. Restricted to mosque managers (Imam, President, Committee) and platform administrators.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<MosqueResponse> updateMosque(@PathVariable("id") UUID id,
                                                       @Valid @RequestBody UpdateMosqueRequest request) {
        MosqueResponse response = mosqueService.updateMosque(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/v1/public/mosques")
    @Operation(
            summary = "Discover verified mosques",
            description = "Publicly lists and searches verified mosques with support for pagination, city filtering, and radius/geographic discovery."
    )
    public ResponseEntity<PageResponse<PublicMosqueResponse>> getPublicMosques(
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "lat", required = false) Double latitude,
            @RequestParam(value = "lon", required = false) Double longitude,
            @RequestParam(value = "radius", required = false) Double radiusKm,
            @PageableDefault(size = 20) Pageable pageable) {

        if (latitude != null && longitude != null && radiusKm != null) {
            return ResponseEntity.ok(mosqueService.searchPublicMosquesInRadius(latitude, longitude, radiusKm, pageable));
        } else if (city != null && !city.trim().isEmpty()) {
            return ResponseEntity.ok(mosqueService.searchPublicMosquesByCity(city.trim(), pageable));
        } else {
            return ResponseEntity.ok(mosqueService.getPublicMosques(pageable));
        }
    }

    @GetMapping("/api/v1/public/mosques/{id}")
    @Operation(
            summary = "Get public verified mosque details",
            description = "Retrieves public details for a verified mosque. Returns 404 if the mosque does not exist or is not in VERIFIED status."
    )
    public ResponseEntity<PublicMosqueResponse> getPublicMosqueById(@PathVariable("id") UUID id) {
        PublicMosqueResponse response = mosqueService.getPublicMosqueById(id);
        return ResponseEntity.ok(response);
    }
}
