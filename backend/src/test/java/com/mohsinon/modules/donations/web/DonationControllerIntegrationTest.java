package com.mohsinon.modules.donations.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.security.TokenProvider;
import com.mohsinon.core.security.authorization.entity.GlobalRole;
import com.mohsinon.core.security.authorization.entity.Membership;
import com.mohsinon.core.security.authorization.entity.UserGlobalRole;
import com.mohsinon.core.security.authorization.model.GlobalRoleType;
import com.mohsinon.core.security.authorization.model.MembershipRole;
import com.mohsinon.core.security.authorization.repository.GlobalRoleRepository;
import com.mohsinon.core.security.authorization.repository.MembershipRepository;
import com.mohsinon.core.security.authorization.repository.UserGlobalRoleRepository;
import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;
import com.mohsinon.modules.donations.dto.CancelDonationRequest;
import com.mohsinon.modules.donations.dto.CreateDonationRequest;
import com.mohsinon.modules.donations.dto.ReserveDonationRequest;
import com.mohsinon.modules.donations.dto.UpdateDonationRequest;
import com.mohsinon.modules.donations.repository.DonationRepository;
import com.mohsinon.modules.identity.domain.User;
import com.mohsinon.modules.identity.repository.RefreshTokenRepository;
import com.mohsinon.modules.identity.repository.UserProfileRepository;
import com.mohsinon.modules.identity.repository.UserRepository;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.repository.MosqueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DonationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private MosqueRepository mosqueRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private GlobalRoleRepository globalRoleRepository;

    @Autowired
    private UserGlobalRoleRepository userGlobalRoleRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private TokenProvider tokenProvider;

    private User donorUser;
    private User beneficiaryUser;
    private User unrelatedUser;
    private User imamA;
    private User imamB;
    private User adminUser;

    private String tokenDonor;
    private String tokenBeneficiary;
    private String tokenUnrelated;
    private String tokenImamA;
    private String tokenImamB;
    private String tokenAdmin;

    private Mosque mosqueA;
    private Mosque mosqueB;
    private Mosque unverifiedMosque;

    private Donation draftDonation;
    private Donation availableDonationParis;
    private Donation availableDonationLyon;
    private Donation reservedDonation;
    private Donation completedDonation;
    private Donation cancelledDonation;
    private Donation mosqueADonation;

    @BeforeEach
    void setUp() {
        donationRepository.deleteAll();
        mosqueRepository.deleteAll();
        membershipRepository.deleteAll();
        userGlobalRoleRepository.deleteAll();
        userProfileRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        globalRoleRepository.deleteAll();

        // Seed global roles
        GlobalRole roleUser = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_USER, "Standard user"));
        GlobalRole roleAdmin = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_ADMIN, "Admin"));

        // 1. Create Donor User
        donorUser = userRepository.save(new User("donor_usr", "donor@example.com", "$2a$12$fakeHash", "Donor", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(donorUser.getId(), roleUser.getId(), null));
        tokenDonor = tokenProvider.generateAccessToken(donorUser);

        // 2. Create Beneficiary User
        beneficiaryUser = userRepository.save(new User("beneficiary_usr", "beneficiary@example.com", "$2a$12$fakeHash", "Beneficiary", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(beneficiaryUser.getId(), roleUser.getId(), null));
        tokenBeneficiary = tokenProvider.generateAccessToken(beneficiaryUser);

        // 3. Create Unrelated User
        unrelatedUser = userRepository.save(new User("unrelated_usr", "unrelated@example.com", "$2a$12$fakeHash", "Unrelated", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(unrelatedUser.getId(), roleUser.getId(), null));
        tokenUnrelated = tokenProvider.generateAccessToken(unrelatedUser);

        // 4. Create Imam A (Mosque A manager)
        imamA = userRepository.save(new User("imam_a", "imama@example.com", "$2a$12$fakeHash", "Imam", "A", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamA.getId(), roleUser.getId(), null));
        tokenImamA = tokenProvider.generateAccessToken(imamA);

        // 5. Create Imam B (Mosque B manager)
        imamB = userRepository.save(new User("imam_b", "imamb@example.com", "$2a$12$fakeHash", "Imam", "B", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamB.getId(), roleUser.getId(), null));
        tokenImamB = tokenProvider.generateAccessToken(imamB);

        // 6. Create Admin User
        adminUser = userRepository.save(new User("admin_usr", "admin@example.com", "$2a$12$fakeHash", "Super", "Admin", null));
        userGlobalRoleRepository.save(new UserGlobalRole(adminUser.getId(), roleAdmin.getId(), null));
        tokenAdmin = tokenProvider.generateAccessToken(adminUser);

        // Seed Mosques
        mosqueA = new Mosque("Grande Mosquée de Paris", "2bis Place du Puits de l'Ermite", GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), adminUser.getId());
        mosqueA.verify(adminUser.getId());
        mosqueA = mosqueRepository.save(mosqueA);

        membershipRepository.save(new Membership(imamA.getId(), "MOSQUE", mosqueA.getId(), MembershipRole.IMAM, null));

        mosqueB = new Mosque("Grande Mosquée de Lyon", "146 Boulevard Pinel", GeoLocation.of(45.7410, 4.8850, "Lyon", "FR"), adminUser.getId());
        mosqueB.verify(adminUser.getId());
        mosqueB = mosqueRepository.save(mosqueB);

        membershipRepository.save(new Membership(imamB.getId(), "MOSQUE", mosqueB.getId(), MembershipRole.IMAM, null));

        unverifiedMosque = new Mosque("Mosquée Non Validée", "5 Rue Test", GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId());
        unverifiedMosque = mosqueRepository.save(unverifiedMosque);

        // Seed Donations
        // 1. Draft donation
        draftDonation = new Donation("Draft Winter Coat", "Warm coat", DonationCategory.CLOTHES,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), null);
        draftDonation = donationRepository.save(draftDonation);

        // 2. Available donation in Paris
        availableDonationParis = new Donation("Paris Bookshelf", "Wooden bookshelf in Paris", DonationCategory.FURNITURE,
                ItemCondition.LIKE_NEW, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), null);
        availableDonationParis.publish();
        availableDonationParis = donationRepository.save(availableDonationParis);

        // 3. Available donation in Lyon
        availableDonationLyon = new Donation("Lyon Food Box", "Non-perishable canned food", DonationCategory.FOOD,
                ItemCondition.NEW, PickupMode.DIRECT, 5, "boxes",
                GeoLocation.of(45.7410, 4.8850, "Lyon", "FR"), donorUser.getId(), null);
        availableDonationLyon.publish();
        availableDonationLyon = donationRepository.save(availableDonationLyon);

        // 4. Reserved donation (reserved for beneficiaryUser)
        reservedDonation = new Donation("Reserved Desk", "Study desk", DonationCategory.FURNITURE,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), null);
        reservedDonation.publish();
        reservedDonation.reserve(beneficiaryUser.getId());
        reservedDonation = donationRepository.save(reservedDonation);

        // 5. Completed donation
        completedDonation = new Donation("Completed Microwave", "Kitchen appliance", DonationCategory.EQUIPMENT,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), null);
        completedDonation.publish();
        completedDonation.reserve(beneficiaryUser.getId());
        completedDonation.complete();
        completedDonation = donationRepository.save(completedDonation);

        // 6. Cancelled donation
        cancelledDonation = new Donation("Cancelled Laptop", "Older laptop", DonationCategory.EQUIPMENT,
                ItemCondition.FAIR, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), null);
        cancelledDonation.cancel("Broken screen");
        cancelledDonation = donationRepository.save(cancelledDonation);

        // 7. Mosque-relayed donation associated with Mosque A
        mosqueADonation = new Donation("Mosque A Warm Blankets", "Relayed at Mosque A", DonationCategory.CLOTHES,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 10, "pieces",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), mosqueA.getId());
        mosqueADonation = donationRepository.save(mosqueADonation);
    }

    // --- 1. POST /api/v1/donations (Creation) ---

    @Test
    @DisplayName("1. POST /api/v1/donations (authenticated, valid) should return 201 Created and DRAFT status")
    void createDonationAuthenticatedValid() throws Exception {
        CreateDonationRequest request = new CreateDonationRequest(
                "Winter Sleeping Bags",
                "Thermal sleeping bags for emergency relief",
                DonationCategory.EQUIPMENT,
                ItemCondition.NEW,
                PickupMode.MOSQUE_RELAY,
                4,
                "bags",
                48.8566,
                2.3522,
                "Paris",
                "FR",
                mosqueA.getId()
        );

        mockMvc.perform(post("/api/v1/donations")
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Winter Sleeping Bags")))
                .andExpect(jsonPath("$.category", is("EQUIPMENT")))
                .andExpect(jsonPath("$.status", is("DRAFT")))
                .andExpect(jsonPath("$.donorId", is(donorUser.getId().toString())))
                .andExpect(jsonPath("$.mosqueId", is(mosqueA.getId().toString())))
                .andExpect(jsonPath("$.quantity", is(4)))
                .andExpect(jsonPath("$.location.city", is("Paris")));
    }

    @Test
    @DisplayName("2. POST /api/v1/donations (unauthenticated) should return 401 Unauthorized")
    void createDonationUnauthenticatedReturns401() throws Exception {
        CreateDonationRequest request = new CreateDonationRequest("Test Item", DonationCategory.BOOKS);

        mockMvc.perform(post("/api/v1/donations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("3. POST /api/v1/donations (invalid payload: blank title) should return 400 Bad Request")
    void createDonationValidationFailure() throws Exception {
        CreateDonationRequest request = new CreateDonationRequest("", DonationCategory.FOOD);

        mockMvc.perform(post("/api/v1/donations")
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_FAILED")));
    }

    // --- 2. GET /api/v1/donations/{id} (Private Detail & Authorization) ---

    @Test
    @DisplayName("4. GET /api/v1/donations/{id} by donor owner should return 200 OK with full DonationResponse")
    void getDonationByIdByOwner() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + draftDonation.getId())
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(draftDonation.getId().toString())))
                .andExpect(jsonPath("$.title", is("Draft Winter Coat")))
                .andExpect(jsonPath("$.donorId", is(donorUser.getId().toString())))
                .andExpect(jsonPath("$.status", is("DRAFT")));
    }

    @Test
    @DisplayName("5. GET /api/v1/donations/{id} by assigned beneficiary should return 200 OK")
    void getDonationByIdByBeneficiary() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + reservedDonation.getId())
                        .header("Authorization", "Bearer " + tokenBeneficiary))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(reservedDonation.getId().toString())))
                .andExpect(jsonPath("$.beneficiaryId", is(beneficiaryUser.getId().toString())))
                .andExpect(jsonPath("$.status", is("RESERVED")));
    }

    @Test
    @DisplayName("6. GET /api/v1/donations/{id} by Imam of the associated Mosque A should return 200 OK")
    void getDonationByIdByAssociatedMosqueManager() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + mosqueADonation.getId())
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(mosqueADonation.getId().toString())))
                .andExpect(jsonPath("$.mosqueId", is(mosqueA.getId().toString())));
    }

    @Test
    @DisplayName("7. CROSS-MOSQUE ISOLATION: Imam of Mosque B cannot access donation of Mosque A (returns 403 Forbidden)")
    void getDonationByIdCrossMosqueForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + mosqueADonation.getId())
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("8. GET /api/v1/donations/{id} by unrelated authenticated user should return 403 Forbidden")
    void getDonationByIdUnrelatedUserForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + draftDonation.getId())
                        .header("Authorization", "Bearer " + tokenUnrelated))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("9. GET /api/v1/donations/{id} by platform administrator should return 200 OK")
    void getDonationByIdByAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + draftDonation.getId())
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(draftDonation.getId().toString())));
    }

    @Test
    @DisplayName("10. GET /api/v1/donations/{id} (unauthenticated) should return 401 Unauthorized")
    void getDonationByIdUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + draftDonation.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("11. GET /api/v1/donations/{id} for non-existent donation should return 404 Not Found")
    void getDonationByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/donations/" + UUID.randomUUID())
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    // --- 3. PUT /api/v1/donations/{id} (Update) ---

    @Test
    @DisplayName("12. PUT /api/v1/donations/{id} by donor owner should return 200 OK with updated fields")
    void updateDonationByOwner() throws Exception {
        UpdateDonationRequest request = new UpdateDonationRequest();
        request.setTitle("Draft Winter Coat (Size L)");
        request.setQuantity(2);

        mockMvc.perform(put("/api/v1/donations/" + draftDonation.getId())
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Draft Winter Coat (Size L)")))
                .andExpect(jsonPath("$.quantity", is(2)));
    }

    @Test
    @DisplayName("13. PUT /api/v1/donations/{id} by unrelated user should return 403 Forbidden")
    void updateDonationByNonOwnerForbidden() throws Exception {
        UpdateDonationRequest request = new UpdateDonationRequest();
        request.setTitle("Unauthorized Title");

        mockMvc.perform(put("/api/v1/donations/" + draftDonation.getId())
                        .header("Authorization", "Bearer " + tokenUnrelated)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    // --- 4. Lifecycle: Publish, Reserve, Cancel Reservation, Complete, Cancel ---

    @Test
    @DisplayName("14. POST /api/v1/donations/{id}/publish by donor owner transitions DRAFT to AVAILABLE")
    void publishDonationByOwner() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + draftDonation.getId() + "/publish")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                .andExpect(jsonPath("$.publishedAt", notNullValue()));
    }

    @Test
    @DisplayName("15. POST /api/v1/donations/{id}/publish by non-owner returns 403 Forbidden")
    void publishDonationByNonOwnerForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + draftDonation.getId() + "/publish")
                        .header("Authorization", "Bearer " + tokenUnrelated))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("16. POST /api/v1/donations/{id}/publish for MOSQUE_RELAY on unverified mosque returns 400 Bad Request")
    void publishDonationUnverifiedMosqueFails() throws Exception {
        Donation unverifiedRelayDonation = new Donation("Unverified Relay Item", "Desc", DonationCategory.CLOTHES,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), unverifiedMosque.getId());
        unverifiedRelayDonation = donationRepository.save(unverifiedRelayDonation);

        mockMvc.perform(post("/api/v1/donations/" + unverifiedRelayDonation.getId() + "/publish")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_FAILED")));
    }

    @Test
    @DisplayName("17. POST /api/v1/donations/{id}/reserve by beneficiary user transitions AVAILABLE to RESERVED")
    void reserveDonationByBeneficiary() throws Exception {
        ReserveDonationRequest req = new ReserveDonationRequest("I will pick up this afternoon");

        mockMvc.perform(post("/api/v1/donations/" + availableDonationParis.getId() + "/reserve")
                        .header("Authorization", "Bearer " + tokenBeneficiary)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RESERVED")))
                .andExpect(jsonPath("$.beneficiaryId", is(beneficiaryUser.getId().toString())))
                .andExpect(jsonPath("$.reservedAt", notNullValue()));
    }

    @Test
    @DisplayName("18. POST /api/v1/donations/{id}/reserve by donor owner returns 500/400 (donor cannot reserve own donation)")
    void reserveDonationByDonorOwnerFails() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + availableDonationParis.getId() + "/reserve")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().is5xxServerError()); // Throws IllegalArgumentException handled as internal/error
    }

    @Test
    @DisplayName("19. POST /api/v1/donations/{id}/reserve (unauthenticated) returns 401 Unauthorized")
    void reserveDonationUnauthenticated() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + availableDonationParis.getId() + "/reserve"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("20. POST /api/v1/donations/{id}/cancel-reservation by assigned beneficiary returns to AVAILABLE")
    void cancelReservationByBeneficiary() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + reservedDonation.getId() + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenBeneficiary))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                .andExpect(jsonPath("$.beneficiaryId").doesNotExist());
    }

    @Test
    @DisplayName("21. POST /api/v1/donations/{id}/cancel-reservation by donor owner returns to AVAILABLE")
    void cancelReservationByDonor() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + reservedDonation.getId() + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")));
    }

    @Test
    @DisplayName("22. POST /api/v1/donations/{id}/cancel-reservation by Imam A on Mosque A's donation returns 200 OK")
    void cancelReservationByMosqueManager() throws Exception {
        // Create a reserved donation on Mosque A
        Donation mosqueAReserved = new Donation("Mosque A Rugs", "Rugs", DonationCategory.MATERIAL,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 2, "pieces",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), mosqueA.getId());
        mosqueAReserved.publish();
        mosqueAReserved.reserve(beneficiaryUser.getId());
        mosqueAReserved = donationRepository.save(mosqueAReserved);

        mockMvc.perform(post("/api/v1/donations/" + mosqueAReserved.getId() + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")));
    }

    @Test
    @DisplayName("23. CROSS-MOSQUE ISOLATION: Imam B cannot cancel reservation on Mosque A's donation (returns 403 Forbidden)")
    void cancelReservationCrossMosqueForbidden() throws Exception {
        Donation mosqueAReserved = new Donation("Mosque A Rugs", "Rugs", DonationCategory.MATERIAL,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 2, "pieces",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), mosqueA.getId());
        mosqueAReserved.publish();
        mosqueAReserved.reserve(beneficiaryUser.getId());
        mosqueAReserved = donationRepository.save(mosqueAReserved);

        mockMvc.perform(post("/api/v1/donations/" + mosqueAReserved.getId() + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("24. POST /api/v1/donations/{id}/cancel-reservation by unrelated user returns 403 Forbidden")
    void cancelReservationByUnrelatedUserForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + reservedDonation.getId() + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenUnrelated))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("25. POST /api/v1/donations/{id}/complete by donor transitions RESERVED to COMPLETED")
    void completeDonationByDonor() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + reservedDonation.getId() + "/complete")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.completedAt", notNullValue()));
    }

    @Test
    @DisplayName("26. POST /api/v1/donations/{id}/complete by assigned beneficiary transitions RESERVED to COMPLETED")
    void completeDonationByBeneficiary() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + reservedDonation.getId() + "/complete")
                        .header("Authorization", "Bearer " + tokenBeneficiary))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.completedAt", notNullValue()));
    }

    @Test
    @DisplayName("27. POST /api/v1/donations/{id}/complete by Imam A on Mosque A's relay donation returns 200 OK")
    void completeDonationByMosqueManager() throws Exception {
        Donation mosqueAReserved = new Donation("Mosque A Rugs", "Rugs", DonationCategory.MATERIAL,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 2, "pieces",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), mosqueA.getId());
        mosqueAReserved.publish();
        mosqueAReserved.reserve(beneficiaryUser.getId());
        mosqueAReserved = donationRepository.save(mosqueAReserved);

        mockMvc.perform(post("/api/v1/donations/" + mosqueAReserved.getId() + "/complete")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")));
    }

    @Test
    @DisplayName("28. CROSS-MOSQUE ISOLATION: Imam B cannot complete Mosque A's donation (returns 403 Forbidden)")
    void completeDonationCrossMosqueForbidden() throws Exception {
        Donation mosqueAReserved = new Donation("Mosque A Rugs", "Rugs", DonationCategory.MATERIAL,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 2, "pieces",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId(), mosqueA.getId());
        mosqueAReserved.publish();
        mosqueAReserved.reserve(beneficiaryUser.getId());
        mosqueAReserved = donationRepository.save(mosqueAReserved);

        mockMvc.perform(post("/api/v1/donations/" + mosqueAReserved.getId() + "/complete")
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("29. POST /api/v1/donations/{id}/complete by unrelated user returns 403 Forbidden")
    void completeDonationByUnrelatedUserForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + reservedDonation.getId() + "/complete")
                        .header("Authorization", "Bearer " + tokenUnrelated))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("30. POST /api/v1/donations/{id}/cancel by donor transitions to CANCELLED with reason")
    void cancelDonationByDonor() throws Exception {
        CancelDonationRequest req = new CancelDonationRequest("Item given away locally");

        mockMvc.perform(post("/api/v1/donations/" + draftDonation.getId() + "/cancel")
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")))
                .andExpect(jsonPath("$.cancellationReason", is("Item given away locally")))
                .andExpect(jsonPath("$.cancelledAt", notNullValue()));
    }

    @Test
    @DisplayName("31. POST /api/v1/donations/{id}/cancel by Imam A on Mosque A's relay donation returns 200 OK")
    void cancelDonationByMosqueManager() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + mosqueADonation.getId() + "/cancel")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));
    }

    @Test
    @DisplayName("32. CROSS-MOSQUE ISOLATION: Imam B cannot cancel Mosque A's donation (returns 403 Forbidden)")
    void cancelDonationCrossMosqueForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + mosqueADonation.getId() + "/cancel")
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    @Test
    @DisplayName("33. POST /api/v1/donations/{id}/cancel by unrelated user returns 403 Forbidden")
    void cancelDonationByUnrelatedUserForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/donations/" + draftDonation.getId() + "/cancel")
                        .header("Authorization", "Bearer " + tokenUnrelated))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));
    }

    // --- 5. Public Endpoints & Privacy-by-Design ---

    @Test
    @DisplayName("34. GET /api/v1/public/donations/{id} for AVAILABLE donation returns 200 OK without private identity fields")
    void getPublicDonationAvailableSucceeds() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations/" + availableDonationParis.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(availableDonationParis.getId().toString())))
                .andExpect(jsonPath("$.title", is("Paris Bookshelf")))
                .andExpect(jsonPath("$.city", is("Paris")))
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                // Privacy guarantees: donor ID, beneficiary ID, exact coordinates, private contact MUST NOT leak
                .andExpect(jsonPath("$.donorId").doesNotExist())
                .andExpect(jsonPath("$.beneficiaryId").doesNotExist())
                .andExpect(jsonPath("$.cancellationReason").doesNotExist())
                .andExpect(jsonPath("$.updatedAt").doesNotExist());
    }

    @Test
    @DisplayName("35. GET /api/v1/public/donations/{id} for DRAFT donation returns 404 Not Found")
    void getPublicDonationDraftReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations/" + draftDonation.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("36. GET /api/v1/public/donations/{id} for RESERVED donation returns 404 Not Found")
    void getPublicDonationReservedReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations/" + reservedDonation.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("37. GET /api/v1/public/donations/{id} for COMPLETED donation returns 404 Not Found")
    void getPublicDonationCompletedReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations/" + completedDonation.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("38. GET /api/v1/public/donations/{id} for CANCELLED donation returns 404 Not Found")
    void getPublicDonationCancelledReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations/" + cancelledDonation.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("39. GET /api/v1/public/donations should return only AVAILABLE donations")
    void listPublicDonationsReturnsOnlyAvailable() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[?(@.title == 'Paris Bookshelf')]").exists())
                .andExpect(jsonPath("$.content[?(@.title == 'Lyon Food Box')]").exists())
                .andExpect(jsonPath("$.content[?(@.title == 'Draft Winter Coat')]").doesNotExist())
                .andExpect(jsonPath("$.content[?(@.title == 'Reserved Desk')]").doesNotExist())
                .andExpect(jsonPath("$.content[?(@.title == 'Completed Microwave')]").doesNotExist())
                .andExpect(jsonPath("$.content[?(@.title == 'Cancelled Laptop')]").doesNotExist());
    }

    @Test
    @DisplayName("40. GET /api/v1/public/donations?category=FOOD should return only food donations")
    void searchPublicDonationsByCategory() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations")
                        .param("category", "FOOD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Lyon Food Box")))
                .andExpect(jsonPath("$.content[0].category", is("FOOD")));
    }

    @Test
    @DisplayName("41. GET /api/v1/public/donations?city=Paris should return only Paris donations")
    void searchPublicDonationsByCity() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations")
                        .param("city", "Paris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Paris Bookshelf")))
                .andExpect(jsonPath("$.content[0].city", is("Paris")));
    }

    @Test
    @DisplayName("42. GET /api/v1/public/donations with radius parameters should return donations within radius")
    void searchPublicDonationsInRadius() throws Exception {
        // Paris coordinates ~ Lat 48.8566, Lon 2.3522
        mockMvc.perform(get("/api/v1/public/donations")
                        .param("lat", "48.8566")
                        .param("lon", "2.3522")
                        .param("radius", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Paris Bookshelf")));
    }

    @Test
    @DisplayName("43. GET /api/v1/public/donations with partial geo parameters (e.g. only lat) returns 400 Bad Request")
    void searchPublicDonationsPartialGeoParametersReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/public/donations")
                        .param("lat", "48.8566"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_FAILED")));
    }
}
