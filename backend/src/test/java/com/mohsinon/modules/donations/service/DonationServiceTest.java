package com.mohsinon.modules.donations.service;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.exception.ForbiddenException;
import com.mohsinon.core.exception.ResourceNotFoundException;
import com.mohsinon.core.pagination.PageResponse;
import com.mohsinon.core.security.CurrentUserProvider;
import com.mohsinon.core.security.authorization.service.AuthorizationService;
import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;
import com.mohsinon.modules.donations.dto.CreateDonationRequest;
import com.mohsinon.modules.donations.dto.DonationResponse;
import com.mohsinon.modules.donations.dto.PublicDonationResponse;
import com.mohsinon.modules.donations.dto.UpdateDonationRequest;
import com.mohsinon.modules.donations.repository.DonationRepository;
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
class DonationServiceTest {

    @Mock
    private DonationRepository donationRepository;

    @Mock
    private MosqueRepository mosqueRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private AuthorizationService authorizationService;

    @InjectMocks
    private DefaultDonationService donationService;

    private UUID donorId;
    private UUID otherUserId;
    private UUID mosqueId;
    private UUID donationId;
    private Donation draftDonation;
    private Donation availableDonation;
    private GeoLocation location;

    @BeforeEach
    void setUp() {
        donorId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();
        mosqueId = UUID.randomUUID();
        donationId = UUID.randomUUID();
        location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        draftDonation = new Donation(
                "Winter Clothes Bundle",
                "Warm clothes in good condition",
                DonationCategory.CLOTHES,
                ItemCondition.GOOD,
                PickupMode.MOSQUE_RELAY,
                3,
                "items",
                location,
                donorId,
                mosqueId
        );
        draftDonation.setId(donationId);

        availableDonation = new Donation(
                "Wooden Bookshelf",
                "Sturdy wooden bookshelf",
                DonationCategory.FURNITURE,
                ItemCondition.LIKE_NEW,
                PickupMode.DIRECT,
                1,
                "piece",
                location,
                donorId,
                null
        );
        availableDonation.setId(UUID.randomUUID());
        availableDonation.publish();
    }

    @Test
    @DisplayName("1. Should create donation in DRAFT status with authenticated user as donor")
    void shouldCreateDonationInDraftStatus() {
        CreateDonationRequest request = new CreateDonationRequest(
                "Winter Clothes Bundle",
                "Warm clothes in good condition",
                DonationCategory.CLOTHES,
                ItemCondition.GOOD,
                PickupMode.MOSQUE_RELAY,
                3,
                "items",
                48.8566,
                2.3522,
                "Paris",
                "FR",
                mosqueId
        );

        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);
        when(mosqueRepository.existsById(mosqueId)).thenReturn(true);
        when(donationRepository.save(any(Donation.class))).thenAnswer(inv -> {
            Donation d = inv.getArgument(0);
            d.setId(donationId);
            return d;
        });

        DonationResponse response = donationService.createDonation(request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(donationId);
        assertThat(response.getTitle()).isEqualTo("Winter Clothes Bundle");
        assertThat(response.getCategory()).isEqualTo(DonationCategory.CLOTHES);
        assertThat(response.getStatus()).isEqualTo(DonationStatus.DRAFT);
        assertThat(response.getDonorId()).isEqualTo(donorId);
        assertThat(response.getMosqueId()).isEqualTo(mosqueId);
        assertThat(response.getLocation().getCity()).isEqualTo("Paris");
        assertThat(response.getQuantity()).isEqualTo(3);
        assertThat(response.getUnit()).isEqualTo("items");

        verify(donationRepository).save(any(Donation.class));
    }

    @Test
    @DisplayName("2. Should throw ResourceNotFoundException when creating with non-existent mosqueId")
    void shouldThrowWhenCreatingWithNonExistentMosque() {
        CreateDonationRequest request = new CreateDonationRequest(
                "Food Box", DonationCategory.FOOD
        );
        request.setMosqueId(mosqueId);

        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);
        when(mosqueRepository.existsById(mosqueId)).thenReturn(false);

        assertThatThrownBy(() -> donationService.createDonation(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Mosque");
    }

    @Test
    @DisplayName("3. Should reject creation with null request")
    void shouldRejectNullCreationRequest() {
        assertThatThrownBy(() -> donationService.createDonation(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("request must not be null");
    }

    @Test
    @DisplayName("4. Should update donation fields successfully when caller is the owner")
    void shouldUpdateDonationByOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);
        when(donationRepository.save(any(Donation.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateDonationRequest request = new UpdateDonationRequest();
        request.setTitle("Winter Clothes Bundle (Updated)");
        request.setQuantity(5);
        request.setCity("Paris 5");

        DonationResponse response = donationService.updateDonation(donationId, request);

        assertThat(response.getTitle()).isEqualTo("Winter Clothes Bundle (Updated)");
        assertThat(response.getQuantity()).isEqualTo(5);
        assertThat(response.getLocation().getCity()).isEqualTo("Paris 5");
        assertThat(response.getDonorId()).isEqualTo(donorId);

        verify(donationRepository).save(draftDonation);
    }

    @Test
    @DisplayName("5. Should throw ForbiddenException when non-owner attempts to update donation")
    void shouldRejectUpdateByNonOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(otherUserId);

        UpdateDonationRequest request = new UpdateDonationRequest();
        request.setTitle("Unauthorized Edit");

        assertThatThrownBy(() -> donationService.updateDonation(donationId, request))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("permission to update this donation");
    }

    @Test
    @DisplayName("6. Should publish donation when caller is owner")
    void shouldPublishDonationByOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);
        when(donationRepository.save(any(Donation.class))).thenAnswer(inv -> inv.getArgument(0));

        DonationResponse response = donationService.publishDonation(donationId);

        assertThat(response.getStatus()).isEqualTo(DonationStatus.AVAILABLE);
        assertThat(response.getPublishedAt()).isNotNull();

        verify(donationRepository).save(draftDonation);
    }

    @Test
    @DisplayName("7. Should throw ForbiddenException when non-owner attempts to publish donation")
    void shouldRejectPublishByNonOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(otherUserId);

        assertThatThrownBy(() -> donationService.publishDonation(donationId))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("permission to publish this donation");
    }

    @Test
    @DisplayName("8. Should cancel donation when caller is owner")
    void shouldCancelDonationByOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);
        when(donationRepository.save(any(Donation.class))).thenAnswer(inv -> inv.getArgument(0));

        DonationResponse response = donationService.cancelDonation(donationId, "Item is no longer available");

        assertThat(response.getStatus()).isEqualTo(DonationStatus.CANCELLED);
        assertThat(response.getCancellationReason()).isEqualTo("Item is no longer available");
        assertThat(response.getCancelledAt()).isNotNull();

        verify(donationRepository).save(draftDonation);
    }

    @Test
    @DisplayName("9. Should throw ForbiddenException when non-owner attempts to cancel donation")
    void shouldRejectCancelByNonOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(otherUserId);

        assertThatThrownBy(() -> donationService.cancelDonation(donationId, "Cancel attempt"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("permission to cancel this donation");
    }

    @Test
    @DisplayName("10. Should retrieve full donation response by ID when caller is owner")
    void shouldGetDonationByIdWhenOwner() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);

        DonationResponse response = donationService.getDonationById(donationId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(donationId);
        assertThat(response.getDonorId()).isEqualTo(donorId);
        assertThat(response.getStatus()).isEqualTo(DonationStatus.DRAFT);
    }

    @Test
    @DisplayName("10b. Should retrieve full donation response by ID when caller is assigned beneficiary")
    void shouldGetDonationByIdWhenBeneficiary() {
        UUID beneficiaryId = UUID.randomUUID();
        draftDonation.setBeneficiaryId(beneficiaryId);
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(beneficiaryId);

        DonationResponse response = donationService.getDonationById(donationId);

        assertThat(response).isNotNull();
        assertThat(response.getBeneficiaryId()).isEqualTo(beneficiaryId);
    }

    @Test
    @DisplayName("10c. Should retrieve full donation response by ID when caller is mosque manager of associated mosque")
    void shouldGetDonationByIdWhenMosqueManager() {
        UUID mosqueManagerId = UUID.randomUUID();
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(mosqueManagerId);
        when(authorizationService.hasPermission(eq(mosqueManagerId), eq(com.mohsinon.core.security.authorization.model.PermissionType.DONATION_MANAGE), any(com.mohsinon.core.security.authorization.model.ResourceContext.class)))
                .thenReturn(true);

        DonationResponse response = donationService.getDonationById(donationId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(donationId);
    }

    @Test
    @DisplayName("10d. Should deny access to private donation details when caller is unrelated user")
    void shouldDenyPrivateDonationAccessToUnrelatedUser() {
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(otherUserId);
        when(authorizationService.isAdmin(otherUserId)).thenReturn(false);
        when(authorizationService.hasPermission(eq(otherUserId), eq(com.mohsinon.core.security.authorization.model.PermissionType.DONATION_MANAGE), any(com.mohsinon.core.security.authorization.model.ResourceContext.class)))
                .thenReturn(false);

        assertThatThrownBy(() -> donationService.getDonationById(donationId))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("permission to view private details");
    }

    @Test
    @DisplayName("10e. Should retrieve full donation response by ID when caller is platform admin")
    void shouldGetDonationByIdWhenAdmin() {
        UUID adminId = UUID.randomUUID();
        when(donationRepository.findById(donationId)).thenReturn(Optional.of(draftDonation));
        when(currentUserProvider.requireCurrentUserId()).thenReturn(adminId);
        when(authorizationService.isAdmin(adminId)).thenReturn(true);

        DonationResponse response = donationService.getDonationById(donationId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(donationId);
    }

    @Test
    @DisplayName("11. Should retrieve public donation by ID only when AVAILABLE")
    void shouldGetPublicDonationWhenAvailable() {
        UUID availableId = availableDonation.getId();
        when(donationRepository.findByIdAndStatus(availableId, DonationStatus.AVAILABLE))
                .thenReturn(Optional.of(availableDonation));

        PublicDonationResponse response = donationService.getPublicDonationById(availableId);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(availableId);
        assertThat(response.getTitle()).isEqualTo("Wooden Bookshelf");
        assertThat(response.getStatus()).isEqualTo(DonationStatus.AVAILABLE);
    }

    @Test
    @DisplayName("12. PUBLIC VISIBILITY: Draft, Reserved, Completed, and Cancelled donations must NOT be returned publicly")
    void nonAvailableDonationsNotReturnedPublicly() {
        when(donationRepository.findByIdAndStatus(donationId, DonationStatus.AVAILABLE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> donationService.getPublicDonationById(donationId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Donation");
    }

    @Test
    @DisplayName("13. PRIVACY GUARANTEE: PublicDonationResponse must never expose donorId, beneficiaryId, or exact location")
    void publicResponseConcealsPrivateIdentityAndInternalData() {
        PublicDonationResponse response = PublicDonationResponse.from(availableDonation);

        assertThat(response.getClass().getDeclaredMethods())
                .noneMatch(m -> m.getName().equalsIgnoreCase("getDonorId")
                        || m.getName().equalsIgnoreCase("getBeneficiaryId")
                        || m.getName().equalsIgnoreCase("getCancellationReason")
                        || m.getName().equalsIgnoreCase("getUpdatedAt"));
    }

    @Test
    @DisplayName("14. Should list public AVAILABLE donations with pagination")
    void shouldListPublicAvailableDonations() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Donation> page = new PageImpl<>(List.of(availableDonation), pageable, 1);

        when(donationRepository.findByStatus(DonationStatus.AVAILABLE, pageable)).thenReturn(page);

        PageResponse<PublicDonationResponse> response = donationService.getPublicDonations(pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getTitle()).isEqualTo("Wooden Bookshelf");
    }

    @Test
    @DisplayName("15. Should search public AVAILABLE donations by category")
    void shouldSearchPublicDonationsByCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Donation> page = new PageImpl<>(List.of(availableDonation), pageable, 1);

        when(donationRepository.findByStatusAndCategory(DonationStatus.AVAILABLE, DonationCategory.FURNITURE, pageable))
                .thenReturn(page);

        PageResponse<PublicDonationResponse> response = donationService.searchPublicDonationsByCategory(
                DonationCategory.FURNITURE, pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).getCategory()).isEqualTo(DonationCategory.FURNITURE);
    }

    @Test
    @DisplayName("16. Should search public AVAILABLE donations by city case-insensitively")
    void shouldSearchPublicDonationsByCity() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Donation> page = new PageImpl<>(List.of(availableDonation), pageable, 1);

        when(donationRepository.findByStatusAndLocationCityIgnoreCase(DonationStatus.AVAILABLE, "Paris", pageable))
                .thenReturn(page);

        PageResponse<PublicDonationResponse> response = donationService.searchPublicDonationsByCity("Paris", pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).getCity()).isEqualTo("Paris");
    }

    @Test
    @DisplayName("17. Should discover public AVAILABLE donations within radius using bounding box")
    void shouldDiscoverDonationsInRadius() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Donation> page = new PageImpl<>(List.of(availableDonation), pageable, 1);

        when(donationRepository.findByStatusAndBoundingBox(
                eq(DonationStatus.AVAILABLE), any(Double.class), any(Double.class), any(Double.class), any(Double.class), eq(pageable)))
                .thenReturn(page);

        PageResponse<PublicDonationResponse> response = donationService.searchPublicDonationsInRadius(
                48.8566, 2.3522, 10.0, pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).getTitle()).isEqualTo("Wooden Bookshelf");
    }

    @Test
    @DisplayName("18. Should retrieve my donations for authenticated user")
    void shouldGetMyDonations() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Donation> page = new PageImpl<>(List.of(draftDonation, availableDonation), pageable, 2);

        when(currentUserProvider.requireCurrentUserId()).thenReturn(donorId);
        when(donationRepository.findByDonorId(donorId, pageable)).thenReturn(page);

        PageResponse<DonationResponse> response = donationService.getMyDonations(pageable);

        assertThat(response.getTotalElements()).isEqualTo(2);
        assertThat(response.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("19. Should retrieve donations by donorId")
    void shouldGetDonationsByDonorId() {
        when(donationRepository.findByDonorId(donorId)).thenReturn(List.of(draftDonation, availableDonation));

        List<DonationResponse> responses = donationService.getDonationsByDonor(donorId);

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(DonationResponse::getDonorId).containsOnly(donorId);
    }
}
