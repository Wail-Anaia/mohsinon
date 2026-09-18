package com.mohsinon.modules.mosques.web;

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
import com.mohsinon.modules.identity.domain.User;
import com.mohsinon.modules.identity.repository.RefreshTokenRepository;
import com.mohsinon.modules.identity.repository.UserProfileRepository;
import com.mohsinon.modules.identity.repository.UserRepository;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.domain.MosqueStatus;
import com.mohsinon.modules.mosques.dto.AssignMosqueMemberRequest;
import com.mohsinon.modules.mosques.dto.CreateMosqueRequest;
import com.mohsinon.modules.mosques.dto.MosqueResponse;
import com.mohsinon.modules.mosques.dto.UpdateMosqueRequest;
import com.mohsinon.modules.mosques.repository.MosqueRepository;
import com.mohsinon.modules.mosques.service.MosqueService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MosqueLifecycleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MosqueRepository mosqueRepository;

    @Autowired
    private MosqueService mosqueService;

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

    private User communityUser;
    private User appointedImam;
    private User committeeCandidate;
    private User foreignImam;
    private User superAdmin;

    private String tokenCommunityUser;
    private String tokenAppointedImam;
    private String tokenForeignImam;
    private String tokenSuperAdmin;

    private Mosque foreignMosque;

    @BeforeEach
    void setUp() {
        mosqueRepository.deleteAll();
        membershipRepository.deleteAll();
        userGlobalRoleRepository.deleteAll();
        userProfileRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        globalRoleRepository.deleteAll();

        // Seed global roles
        GlobalRole roleUser = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_USER, "Standard user"));
        GlobalRole roleAdmin = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_ADMIN, "Super admin"));

        // Users
        communityUser = userRepository.save(new User("founder_user", "founder@example.com", "$2a$12$fakeHash", "Founder", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(communityUser.getId(), roleUser.getId(), null));
        tokenCommunityUser = tokenProvider.generateAccessToken(communityUser);

        appointedImam = userRepository.save(new User("appointed_imam", "imam@example.com", "$2a$12$fakeHash", "Appointed", "Imam", null));
        userGlobalRoleRepository.save(new UserGlobalRole(appointedImam.getId(), roleUser.getId(), null));
        tokenAppointedImam = tokenProvider.generateAccessToken(appointedImam);

        committeeCandidate = userRepository.save(new User("candidate_member", "cand@example.com", "$2a$12$fakeHash", "Candidate", "Member", null));
        userGlobalRoleRepository.save(new UserGlobalRole(committeeCandidate.getId(), roleUser.getId(), null));

        foreignImam = userRepository.save(new User("foreign_imam", "foreign@example.com", "$2a$12$fakeHash", "Foreign", "Imam", null));
        userGlobalRoleRepository.save(new UserGlobalRole(foreignImam.getId(), roleUser.getId(), null));
        tokenForeignImam = tokenProvider.generateAccessToken(foreignImam);

        superAdmin = userRepository.save(new User("super_admin", "admin@example.com", "$2a$12$fakeHash", "Super", "Admin", null));
        userGlobalRoleRepository.save(new UserGlobalRole(superAdmin.getId(), roleAdmin.getId(), null));
        tokenSuperAdmin = tokenProvider.generateAccessToken(superAdmin);

        // Pre-create Foreign Mosque in Lyon
        foreignMosque = new Mosque("Grande Mosquée de Lyon", "146 Boulevard Pinel", GeoLocation.of(45.7410, 4.8850, "Lyon", "FR"), communityUser.getId());
        foreignMosque.verify(superAdmin.getId());
        foreignMosque = mosqueRepository.save(foreignMosque);

        // Foreign Imam has membership on foreign mosque
        membershipRepository.save(new Membership(foreignImam.getId(), "MOSQUE", foreignMosque.getId(), MembershipRole.IMAM, superAdmin.getId()));
    }

    @Test
    @DisplayName("Comprehensive End-to-End Mosque Lifecycle Validation (Registration -> Privacy -> Verification -> Governance -> Cross-Mosque -> Deactivation)")
    void fullMosqueLifecycleE2E() throws Exception {

        // =====================================================================
        // Step 1: REGISTRATION & IMMUTABILITY OF REGISTERING USER
        // =====================================================================
        CreateMosqueRequest createRequest = new CreateMosqueRequest(
                "Centre Islamique de Paris",
                "Centre communautaire et cultuel",
                "25 Rue de Tanger",
                "19ème Arrondissement",
                "75019",
                48.8875,
                2.3712,
                "Paris",
                "FR",
                800,
                "+33140350000",
                "contact@centre-islamique-paris.fr",
                "https://centre-islamique-paris.fr"
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/mosques")
                        .header("Authorization", "Bearer " + tokenCommunityUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Centre Islamique de Paris")))
                .andExpect(jsonPath("$.status", is("PENDING_VERIFICATION")))
                .andExpect(jsonPath("$.registeredBy", is(communityUser.getId().toString())))
                .andExpect(jsonPath("$.verifiedBy").doesNotExist())
                .andReturn();

        MosqueResponse createdMosque = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                MosqueResponse.class
        );
        UUID mosqueId = createdMosque.getId();
        assertThat(mosqueId).isNotNull();

        // =====================================================================
        // Step 2: PUBLIC VISIBILITY BEFORE VERIFICATION (ZERO LEAKAGE)
        // =====================================================================
        // 2.1 Single public lookup -> 404
        mockMvc.perform(get("/api/v1/public/mosques/" + mosqueId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));

        // 2.2 Public listing -> only foreign mosque is visible
        mockMvc.perform(get("/api/v1/public/mosques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Grande Mosquée de Lyon")));

        // 2.3 City search for "Paris" -> 0 results
        mockMvc.perform(get("/api/v1/public/mosques")
                        .param("city", "Paris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // 2.4 Radius search around Paris -> 0 results
        mockMvc.perform(get("/api/v1/public/mosques")
                        .param("lat", "48.8875")
                        .param("lon", "2.3712")
                        .param("radius", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // =====================================================================
        // Step 3: PLATFORM VERIFICATION (SERVICE LEVEL BY SUPER ADMIN)
        // =====================================================================
        MosqueResponse verifiedResponse = mosqueService.verifyMosque(mosqueId, superAdmin.getId());
        assertThat(verifiedResponse.getStatus()).isEqualTo(MosqueStatus.VERIFIED);
        assertThat(verifiedResponse.getVerifiedBy()).isEqualTo(superAdmin.getId());
        assertThat(verifiedResponse.getVerifiedAt()).isNotNull();

        // Appoint Imam on this verified mosque
        membershipRepository.save(new Membership(appointedImam.getId(), "MOSQUE", mosqueId, MembershipRole.IMAM, superAdmin.getId()));

        // =====================================================================
        // Step 4: PUBLIC DISCOVERY AFTER VERIFICATION (VERIFIED-ONLY + PRIVACY)
        // =====================================================================
        // 4.1 Single public lookup -> 200 OK with PublicMosqueResponse
        mockMvc.perform(get("/api/v1/public/mosques/" + mosqueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(mosqueId.toString())))
                .andExpect(jsonPath("$.name", is("Centre Islamique de Paris")))
                .andExpect(jsonPath("$.city", is("Paris")))
                .andExpect(jsonPath("$.countryCode", is("FR")))
                // Privacy guarantees
                .andExpect(jsonPath("$.registeredBy").doesNotExist())
                .andExpect(jsonPath("$.verifiedBy").doesNotExist())
                .andExpect(jsonPath("$.verifiedAt").doesNotExist())
                .andExpect(jsonPath("$.version").doesNotExist());

        // 4.2 Public listing -> now contains 2 verified mosques
        mockMvc.perform(get("/api/v1/public/mosques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));

        // 4.3 City search -> returns Paris mosque
        mockMvc.perform(get("/api/v1/public/mosques")
                        .param("city", "Paris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Centre Islamique de Paris")));

        // 4.4 Radius search -> returns Paris mosque
        mockMvc.perform(get("/api/v1/public/mosques")
                        .param("lat", "48.8875")
                        .param("lon", "2.3712")
                        .param("radius", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Centre Islamique de Paris")));

        // =====================================================================
        // Step 5: LOCAL GOVERNANCE & MEMBERSHIP MANAGEMENT
        // =====================================================================
        // 5.1 Appointed Imam lists members (currently just the Imam)
        mockMvc.perform(get("/api/v1/mosques/" + mosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenAppointedImam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username", is("appointed_imam")));

        // 5.2 Appointed Imam assigns Committee Candidate as Treasurer
        AssignMosqueMemberRequest assignRequest = new AssignMosqueMemberRequest(
                committeeCandidate.getId(),
                MembershipRole.TREASURER
        );

        MvcResult assignResult = mockMvc.perform(post("/api/v1/mosques/" + mosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenAppointedImam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assignRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId", is(committeeCandidate.getId().toString())))
                .andExpect(jsonPath("$.role", is("TREASURER")))
                .andExpect(jsonPath("$.assignedBy", is(appointedImam.getId().toString())))
                .andReturn();

        UUID treasurerMembershipId = objectMapper.readTree(assignResult.getResponse().getContentAsString())
                .get("id").textValue().transform(UUID::fromString);

        // 5.3 Verify membership list now has 2 members
        mockMvc.perform(get("/api/v1/mosques/" + mosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenAppointedImam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // 5.4 Appointed Imam revokes Treasurer membership
        mockMvc.perform(delete("/api/v1/mosques/" + mosqueId + "/members/" + treasurerMembershipId)
                        .header("Authorization", "Bearer " + tokenAppointedImam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Membership revoked successfully.")));

        // 5.5 Member list reflects active memberships only (back to 1)
        mockMvc.perform(get("/api/v1/mosques/" + mosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenAppointedImam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // =====================================================================
        // Step 6: STRICT CROSS-MOSQUE ISOLATION
        // =====================================================================
        // Foreign Imam (Lyon) attempts to manage Paris Mosque -> 403 Forbidden
        UpdateMosqueRequest unauthorizedUpdate = new UpdateMosqueRequest();
        unauthorizedUpdate.setName("Tentative Piratage");

        mockMvc.perform(put("/api/v1/mosques/" + mosqueId)
                        .header("Authorization", "Bearer " + tokenForeignImam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(unauthorizedUpdate)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/mosques/" + mosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenForeignImam))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/mosques/" + mosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenForeignImam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assignRequest)))
                .andExpect(status().isForbidden());

        // =====================================================================
        // Step 7: DEACTIVATION & INACTIVE VISIBILITY
        // =====================================================================
        mosqueService.deactivateMosque(mosqueId);

        // Public single lookup immediately returns 404
        mockMvc.perform(get("/api/v1/public/mosques/" + mosqueId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));

        // Public list no longer includes deactivated Paris mosque
        mockMvc.perform(get("/api/v1/public/mosques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Grande Mosquée de Lyon")));
    }
}
