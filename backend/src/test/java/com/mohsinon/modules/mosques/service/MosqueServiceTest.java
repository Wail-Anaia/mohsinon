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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MosqueServiceTest {

    @Mock
    private MosqueRepository mosqueRepository;

    @InjectMocks
    private DefaultMosqueService mosqueService;

    private UUID registeringUserId;
    private UUID adminUserId;
    private UUID mosqueId;
    private Mosque pendingMosque;
    private Mosque verifiedMosque;
    private GeoLocation location;

    @BeforeEach
    void setUp() {
        registeringUserId = UUID.randomUUID();
        adminUserId = UUID.randomUUID();
        mosqueId = UUID.randomUUID();
        location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        pendingMosque = new Mosque(
                "Grande Mosquée de Paris",
                "Mosquée historique et centre culturel",
                "2bis Place du Puits de l'Ermite",
                "5ème Arrondissement",
                "75005",
                location,
                1000,
                "+33145359733",
                "contact@grandemosqueedeparis.fr",
                "https://www.grandemosqueedeparis.fr",
                registeringUserId
        );
        pendingMosque.setId(mosqueId);

        verifiedMosque = new Mosque(
                "Mosquée Al-Fath",
                "Mosquée communautaire",
                "10 Rue de la Paix",
                "Centre",
                "75001",
                location,
                500,
                "+33100000000",
                "contact@alfath.fr",
                "https://alfath.fr",
                registeringUserId
        );
        verifiedMosque.setId(UUID.randomUUID());
        verifiedMosque.verify(adminUserId);
    }

    @Test
    @DisplayName("1. Should create mosque in PENDING_VERIFICATION status")
    void shouldCreateMosqueInPendingStatus() {
        CreateMosqueRequest request = new CreateMosqueRequest(
                "Grande Mosquée de Paris",
                "Mosquée historique et centre culturel",
                "2bis Place du Puits de l'Ermite",
                "5ème Arrondissement",
                "75005",
                48.8566,
                2.3522,
                "Paris",
                "FR",
                1000,
                "+33145359733",
                "contact@grandemosqueedeparis.fr",
                "https://www.grandemosqueedeparis.fr"
        );

        when(mosqueRepository.existsByNameIgnoreCaseAndLocationCityIgnoreCase("Grande Mosquée de Paris", "Paris"))
                .thenReturn(false);
        when(mosqueRepository.save(any(Mosque.class))).thenAnswer(inv -> {
            Mosque m = inv.getArgument(0);
            m.setId(mosqueId);
            return m;
        });

        MosqueResponse response = mosqueService.createMosque(request, registeringUserId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(mosqueId);
        assertThat(response.getName()).isEqualTo("Grande Mosquée de Paris");
        assertThat(response.getStatus()).isEqualTo(MosqueStatus.PENDING_VERIFICATION);
        assertThat(response.getRegisteredBy()).isEqualTo(registeringUserId);
        assertThat(response.getVerifiedBy()).isNull();
        assertThat(response.getVerifiedAt()).isNull();
        assertThat(response.getLocation().getCity()).isEqualTo("Paris");
        assertThat(response.getCapacity()).isEqualTo(1000);

        verify(mosqueRepository).save(any(Mosque.class));
    }

    @Test
    @DisplayName("2. Should reject mosque creation when duplicate name and city exists")
    void shouldRejectDuplicateMosqueCreation() {
        CreateMosqueRequest request = new CreateMosqueRequest(
                "Grande Mosquée de Paris", "2bis Place du Puits de l'Ermite"
        );
        request.setCity("Paris");

        when(mosqueRepository.existsByNameIgnoreCaseAndLocationCityIgnoreCase("Grande Mosquée de Paris", "Paris"))
                .thenReturn(true);

        assertThatThrownBy(() -> mosqueService.createMosque(request, registeringUserId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists in city 'Paris'");
    }

    @Test
    @DisplayName("3. Should reject creation with invalid / null parameters")
    void shouldRejectInvalidCreationParameters() {
        CreateMosqueRequest request = new CreateMosqueRequest("Mosque", "Address");

        assertThatThrownBy(() -> mosqueService.createMosque(null, registeringUserId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("request must not be null");

        assertThatThrownBy(() -> mosqueService.createMosque(request, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("user ID must not be null");
    }

    @Test
    @DisplayName("4. Should update mosque information successfully")
    void shouldUpdateMosque() {
        when(mosqueRepository.findById(mosqueId)).thenReturn(Optional.of(pendingMosque));
        when(mosqueRepository.save(any(Mosque.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateMosqueRequest updateRequest = new UpdateMosqueRequest();
        updateRequest.setName("Grande Mosquée de Paris (Rénovée)");
        updateRequest.setCapacity(1200);
        updateRequest.setCity("Paris");

        MosqueResponse response = mosqueService.updateMosque(mosqueId, updateRequest);

        assertThat(response.getName()).isEqualTo("Grande Mosquée de Paris (Rénovée)");
        assertThat(response.getCapacity()).isEqualTo(1200);
        assertThat(response.getAddress()).isEqualTo("2bis Place du Puits de l'Ermite"); // unchanged
        assertThat(response.getStatus()).isEqualTo(MosqueStatus.PENDING_VERIFICATION);

        verify(mosqueRepository).save(pendingMosque);
    }

    @Test
    @DisplayName("5. Should throw ResourceNotFoundException when updating non-existent mosque")
    void shouldThrowWhenUpdatingNonExistentMosque() {
        when(mosqueRepository.findById(mosqueId)).thenReturn(Optional.empty());

        UpdateMosqueRequest updateRequest = new UpdateMosqueRequest();
        updateRequest.setName("New Name");

        assertThatThrownBy(() -> mosqueService.updateMosque(mosqueId, updateRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Mosque");
    }

    @Test
    @DisplayName("6. Should verify mosque and record verification metadata")
    void shouldVerifyMosque() {
        when(mosqueRepository.findById(mosqueId)).thenReturn(Optional.of(pendingMosque));
        when(mosqueRepository.save(any(Mosque.class))).thenAnswer(inv -> inv.getArgument(0));

        MosqueResponse response = mosqueService.verifyMosque(mosqueId, adminUserId);

        assertThat(response.getStatus()).isEqualTo(MosqueStatus.VERIFIED);
        assertThat(response.getVerifiedBy()).isEqualTo(adminUserId);
        assertThat(response.getVerifiedAt()).isNotNull();

        verify(mosqueRepository).save(pendingMosque);
    }

    @Test
    @DisplayName("7. Should reject mosque with admin ID")
    void shouldRejectMosque() {
        when(mosqueRepository.findById(mosqueId)).thenReturn(Optional.of(pendingMosque));
        when(mosqueRepository.save(any(Mosque.class))).thenAnswer(inv -> inv.getArgument(0));

        MosqueResponse response = mosqueService.rejectMosque(mosqueId, adminUserId);

        assertThat(response.getStatus()).isEqualTo(MosqueStatus.REJECTED);
        assertThat(response.getVerifiedBy()).isEqualTo(adminUserId);
        assertThat(response.getVerifiedAt()).isNotNull();

        verify(mosqueRepository).save(pendingMosque);
    }

    @Test
    @DisplayName("8. Should deactivate mosque")
    void shouldDeactivateMosque() {
        when(mosqueRepository.findById(mosqueId)).thenReturn(Optional.of(verifiedMosque));
        when(mosqueRepository.save(any(Mosque.class))).thenAnswer(inv -> inv.getArgument(0));

        MosqueResponse response = mosqueService.deactivateMosque(mosqueId);

        assertThat(response.getStatus()).isEqualTo(MosqueStatus.INACTIVE);
        verify(mosqueRepository).save(verifiedMosque);
    }

    @Test
    @DisplayName("9. Should retrieve public mosque by ID only when VERIFIED")
    void shouldRetrievePublicMosqueWhenVerified() {
        UUID verifiedId = verifiedMosque.getId();
        when(mosqueRepository.findByIdAndStatus(verifiedId, MosqueStatus.VERIFIED))
                .thenReturn(Optional.of(verifiedMosque));

        PublicMosqueResponse response = mosqueService.getPublicMosqueById(verifiedId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(verifiedId);
        assertThat(response.getName()).isEqualTo("Mosquée Al-Fath");
        assertThat(response.getCity()).isEqualTo("Paris");
    }

    @Test
    @DisplayName("10. PUBLIC VISIBILITY: Pending, Rejected, and Inactive mosques must NOT be returned publicly")
    void nonVerifiedMosquesNotReturnedPublicly() {
        when(mosqueRepository.findByIdAndStatus(mosqueId, MosqueStatus.VERIFIED))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> mosqueService.getPublicMosqueById(mosqueId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Mosque");
    }

    @Test
    @DisplayName("11. PRIVACY GUARANTEE: PublicMosqueResponse must never expose registeredBy or verifiedBy")
    void publicResponseConcealsInternalGovernance() {
        PublicMosqueResponse response = PublicMosqueResponse.from(verifiedMosque);

        assertThat(response.getClass().getDeclaredMethods())
                .noneMatch(m -> m.getName().equalsIgnoreCase("getRegisteredBy")
                        || m.getName().equalsIgnoreCase("getVerifiedBy")
                        || m.getName().equalsIgnoreCase("getVerifiedAt"));
    }

    @Test
    @DisplayName("12. Should list public VERIFIED mosques with pagination")
    void shouldListPublicVerifiedMosques() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Mosque> page = new PageImpl<>(List.of(verifiedMosque), pageable, 1);

        when(mosqueRepository.findByStatus(MosqueStatus.VERIFIED, pageable)).thenReturn(page);

        PageResponse<PublicMosqueResponse> response = mosqueService.getPublicMosques(pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getName()).isEqualTo("Mosquée Al-Fath");
    }

    @Test
    @DisplayName("13. Should search public VERIFIED mosques by city case-insensitively")
    void shouldSearchPublicMosquesByCity() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Mosque> page = new PageImpl<>(List.of(verifiedMosque), pageable, 1);

        when(mosqueRepository.findByStatusAndLocationCityIgnoreCase(MosqueStatus.VERIFIED, "Paris", pageable))
                .thenReturn(page);

        PageResponse<PublicMosqueResponse> response = mosqueService.searchPublicMosquesByCity("Paris", pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).getCity()).isEqualTo("Paris");
    }

    @Test
    @DisplayName("14. Should discover public VERIFIED mosques within radius using bounding box")
    void shouldDiscoverMosquesInRadius() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Mosque> page = new PageImpl<>(List.of(verifiedMosque), pageable, 1);

        when(mosqueRepository.findByStatusAndBoundingBox(
                eq(MosqueStatus.VERIFIED), any(Double.class), any(Double.class), any(Double.class), any(Double.class), eq(pageable)))
                .thenReturn(page);

        PageResponse<PublicMosqueResponse> response = mosqueService.searchPublicMosquesInRadius(
                48.8566, 2.3522, 10.0, pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).getName()).isEqualTo("Mosquée Al-Fath");
    }

    @Test
    @DisplayName("15. Should reject geographic discovery with invalid coordinates or radius")
    void shouldRejectInvalidGeographicParameters() {
        Pageable pageable = PageRequest.of(0, 10);

        assertThatThrownBy(() -> mosqueService.searchPublicMosquesInRadius(95.0, 2.0, 10.0, pageable))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Latitude must be between -90 and 90");

        assertThatThrownBy(() -> mosqueService.searchPublicMosquesInRadius(48.0, 190.0, 10.0, pageable))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Longitude must be between -180 and 180");

        assertThatThrownBy(() -> mosqueService.searchPublicMosquesInRadius(48.0, 2.0, -5.0, pageable))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Radius must be greater than zero");
    }

    @Test
    @DisplayName("16. Should retrieve mosques registered by a specific user")
    void shouldGetMosquesRegisteredByUser() {
        when(mosqueRepository.findByRegisteredBy(registeringUserId)).thenReturn(List.of(pendingMosque, verifiedMosque));

        List<MosqueResponse> responses = mosqueService.getMosquesRegisteredBy(registeringUserId);

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(MosqueResponse::getRegisteredBy)
                .containsOnly(registeringUserId);
    }
}
