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
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;
import com.mohsinon.modules.donations.dto.CancelDonationRequest;
import com.mohsinon.modules.donations.dto.CreateDonationRequest;
import com.mohsinon.modules.donations.dto.DonationResponse;
import com.mohsinon.modules.donations.dto.ReserveDonationRequest;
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
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DonationLifecycleIntegrationTest {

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
    private User superAdmin;

    private String tokenDonor;
    private String tokenBeneficiary;
    private String tokenUnrelated;
    private String tokenImamA;
    private String tokenImamB;
    private String tokenSuperAdmin;

    private Mosque mosqueParis;
    private Mosque mosqueLyon;
    private Mosque pendingMosque;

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

        // Global roles
        GlobalRole roleUser = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_USER, "Standard user"));
        GlobalRole roleAdmin = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_ADMIN, "Super admin"));

        // Users
        donorUser = userRepository.save(new User("donor_alice", "donor@example.com", "$2a$12$fakeHash", "Alice", "Donor", null));
        userGlobalRoleRepository.save(new UserGlobalRole(donorUser.getId(), roleUser.getId(), null));
        tokenDonor = tokenProvider.generateAccessToken(donorUser);

        beneficiaryUser = userRepository.save(new User("beneficiary_bob", "bob@example.com", "$2a$12$fakeHash", "Bob", "Beneficiary", null));
        userGlobalRoleRepository.save(new UserGlobalRole(beneficiaryUser.getId(), roleUser.getId(), null));
        tokenBeneficiary = tokenProvider.generateAccessToken(beneficiaryUser);

        unrelatedUser = userRepository.save(new User("charlie_unrelated", "charlie@example.com", "$2a$12$fakeHash", "Charlie", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(unrelatedUser.getId(), roleUser.getId(), null));
        tokenUnrelated = tokenProvider.generateAccessToken(unrelatedUser);

        imamA = userRepository.save(new User("imam_paris", "imam.paris@example.com", "$2a$12$fakeHash", "Imam", "Paris", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamA.getId(), roleUser.getId(), null));
        tokenImamA = tokenProvider.generateAccessToken(imamA);

        imamB = userRepository.save(new User("imam_lyon", "imam.lyon@example.com", "$2a$12$fakeHash", "Imam", "Lyon", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamB.getId(), roleUser.getId(), null));
        tokenImamB = tokenProvider.generateAccessToken(imamB);

        superAdmin = userRepository.save(new User("super_admin", "admin@example.com", "$2a$12$fakeHash", "Admin", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(superAdmin.getId(), roleAdmin.getId(), null));
        tokenSuperAdmin = tokenProvider.generateAccessToken(superAdmin);

        // Mosques
        mosqueParis = new Mosque("Grande Mosquée de Paris", "2bis Place du Puits de l'Ermite", GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId());
        mosqueParis.verify(superAdmin.getId());
        mosqueParis = mosqueRepository.save(mosqueParis);
        membershipRepository.save(new Membership(imamA.getId(), "MOSQUE", mosqueParis.getId(), MembershipRole.IMAM, superAdmin.getId()));

        mosqueLyon = new Mosque("Grande Mosquée de Lyon", "146 Boulevard Pinel", GeoLocation.of(45.7410, 4.8850, "Lyon", "FR"), donorUser.getId());
        mosqueLyon.verify(superAdmin.getId());
        mosqueLyon = mosqueRepository.save(mosqueLyon);
        membershipRepository.save(new Membership(imamB.getId(), "MOSQUE", mosqueLyon.getId(), MembershipRole.IMAM, superAdmin.getId()));

        pendingMosque = new Mosque("Mosquée Non Validée", "10 Rue En Attente", GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorUser.getId());
        pendingMosque = mosqueRepository.save(pendingMosque);
    }

    @Test
    @DisplayName("Comprehensive End-to-End Donation Lifecycle Validation (Draft -> Publish -> Public Discovery -> Reserve -> Cancel Reservation -> Complete -> Privacy & Isolation)")
    void fullDonationLifecycleE2E() throws Exception {

        // =====================================================================
        // Step 1: CREATION IN DRAFT & MOSQUE_RELAY VALIDATION
        // =====================================================================
        // 1.1 Creating with unverified mosque should succeed in DRAFT
        CreateDonationRequest createReq = new CreateDonationRequest(
                "Winter Blankets & Coats",
                "Warm blankets and winter coats for families in need",
                DonationCategory.CLOTHES,
                ItemCondition.GOOD,
                PickupMode.MOSQUE_RELAY,
                5,
                "pieces",
                48.8566,
                2.3522,
                "Paris",
                "FR",
                pendingMosque.getId()
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/donations")
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.status", is("DRAFT")))
                .andExpect(jsonPath("$.donorId", is(donorUser.getId().toString())))
                .andExpect(jsonPath("$.mosqueId", is(pendingMosque.getId().toString())))
                .andReturn();

        UUID donationId = objectMapper.readValue(createResult.getResponse().getContentAsString(), DonationResponse.class).getId();
        assertThat(donationId).isNotNull();

        // 1.2 Attempting to PUBLISH with unverified mosque relay must fail (400 Bad Request)
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/publish")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_FAILED")));

        // =====================================================================
        // Step 2: DRAFT IS COMPLETELY INVISIBLE IN PUBLIC DISCOVERY
        // =====================================================================
        mockMvc.perform(get("/api/v1/public/donations/" + donationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));

        mockMvc.perform(get("/api/v1/public/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // =====================================================================
        // Step 3: DONOR RE-ASSOCIATES TO VERIFIED MOSQUE & PUBLISHES
        // =====================================================================
        // Update mosque to verified Paris Mosque
        com.mohsinon.modules.donations.domain.Donation donationEntity = donationRepository.findById(donationId).orElseThrow();
        donationEntity.setMosqueId(mosqueParis.getId());
        donationRepository.save(donationEntity);

        // 3.1 Non-owner attempting to publish -> 403 Forbidden
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/publish")
                        .header("Authorization", "Bearer " + tokenUnrelated))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));

        // 3.2 Donor owner publishes -> 200 OK (AVAILABLE)
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/publish")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                .andExpect(jsonPath("$.publishedAt", notNullValue()));

        // =====================================================================
        // Step 4: PUBLIC DISCOVERY & PRIVACY-BY-DESIGN VERIFICATION
        // =====================================================================
        // 4.1 Public detail lookup returns 200 OK without any private PII
        mockMvc.perform(get("/api/v1/public/donations/" + donationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(donationId.toString())))
                .andExpect(jsonPath("$.title", is("Winter Blankets & Coats")))
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                .andExpect(jsonPath("$.city", is("Paris")))
                .andExpect(jsonPath("$.pickupMode", is("MOSQUE_RELAY")))
                // Privacy checks: no donorId, beneficiaryId, cancellationReason, or exact audit fields
                .andExpect(jsonPath("$.donorId").doesNotExist())
                .andExpect(jsonPath("$.beneficiaryId").doesNotExist())
                .andExpect(jsonPath("$.cancellationReason").doesNotExist())
                .andExpect(jsonPath("$.updatedAt").doesNotExist());

        // 4.2 Public listing returns 1 item
        mockMvc.perform(get("/api/v1/public/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is(donationId.toString())));

        // 4.3 Search by category CLOTHES -> 1 item
        mockMvc.perform(get("/api/v1/public/donations").param("category", "CLOTHES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        // 4.4 Search by category FOOD -> 0 items
        mockMvc.perform(get("/api/v1/public/donations").param("category", "FOOD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // =====================================================================
        // Step 5: RESERVATION WORKFLOW
        // =====================================================================
        // 5.1 Unauthenticated reservation attempt -> 401 Unauthorized
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/reserve"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));

        // 5.2 Eligible beneficiary reserves donation -> 200 OK (RESERVED)
        ReserveDonationRequest reserveReq = new ReserveDonationRequest("Picking up after Maghrib prayer");
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/reserve")
                        .header("Authorization", "Bearer " + tokenBeneficiary)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reserveReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RESERVED")))
                .andExpect(jsonPath("$.beneficiaryId", is(beneficiaryUser.getId().toString())))
                .andExpect(jsonPath("$.reservedAt", notNullValue()));

        // 5.3 Reserved donation disappears from public discovery
        mockMvc.perform(get("/api/v1/public/donations/" + donationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));

        mockMvc.perform(get("/api/v1/public/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // =====================================================================
        // Step 6: CANCEL RESERVATION & CROSS-MOSQUE ISOLATION
        // =====================================================================
        // 6.1 Foreign Imam (Lyon) attempts to cancel reservation on Paris Mosque's donation -> 403 Forbidden
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));

        // 6.2 Associated Mosque Imam (Paris) cancels reservation -> 200 OK (returns to AVAILABLE)
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/cancel-reservation")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                .andExpect(jsonPath("$.beneficiaryId").doesNotExist());

        // 6.3 Public discovery immediately reflects AVAILABLE again
        mockMvc.perform(get("/api/v1/public/donations/" + donationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")));

        // =====================================================================
        // Step 7: RE-RESERVATION & COMPLETION HANDOFF
        // =====================================================================
        // 7.1 Beneficiary reserves again
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/reserve")
                        .header("Authorization", "Bearer " + tokenBeneficiary))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RESERVED")));

        // 7.2 Foreign Imam (Lyon) attempts to complete Paris donation -> 403 Forbidden
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/complete")
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));

        // 7.3 Donor completes donation -> 200 OK (COMPLETED)
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/complete")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.completedAt", notNullValue()));

        // 7.4 Completed donation is permanently absent from public discovery
        mockMvc.perform(get("/api/v1/public/donations/" + donationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));

        // 7.5 Cannot cancel a completed donation -> 500 / IllegalStateException
        mockMvc.perform(post("/api/v1/donations/" + donationId + "/cancel")
                        .header("Authorization", "Bearer " + tokenDonor))
                .andExpect(status().is5xxServerError());

        // =====================================================================
        // Step 8: DIRECT DONATION & MOSQUE ACCESS ISOLATION
        // =====================================================================
        // A direct peer-to-peer donation cannot be managed by any mosque manager
        CreateDonationRequest directReq = new CreateDonationRequest(
                "Direct Study Desk",
                "Peer to peer handoff at donor residence",
                DonationCategory.FURNITURE,
                ItemCondition.LIKE_NEW,
                PickupMode.DIRECT,
                1,
                "piece",
                48.8566,
                2.3522,
                "Paris",
                "FR",
                null
        );

        MvcResult directResult = mockMvc.perform(post("/api/v1/donations")
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(directReq)))
                .andExpect(status().isCreated())
                .andReturn();

        UUID directDonationId = objectMapper.readValue(directResult.getResponse().getContentAsString(), DonationResponse.class).getId();

        // 8.1 Imam A attempts to view private details of DIRECT donation -> 403 Forbidden
        mockMvc.perform(get("/api/v1/donations/" + directDonationId)
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));

        // 8.2 Imam A attempts to cancel DIRECT donation -> 403 Forbidden
        mockMvc.perform(post("/api/v1/donations/" + directDonationId + "/cancel")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode", is("FORBIDDEN_OPERATION")));

        // 8.3 Donor cancels direct donation with reason -> 200 OK (CANCELLED)
        CancelDonationRequest cancelReq = new CancelDonationRequest("Decided to keep it");
        mockMvc.perform(post("/api/v1/donations/" + directDonationId + "/cancel")
                        .header("Authorization", "Bearer " + tokenDonor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cancelReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")))
                .andExpect(jsonPath("$.cancellationReason", is("Decided to keep it")))
                .andExpect(jsonPath("$.cancelledAt", notNullValue()));
    }
}
