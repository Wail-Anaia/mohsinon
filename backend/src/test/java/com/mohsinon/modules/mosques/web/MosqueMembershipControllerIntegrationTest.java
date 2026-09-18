package com.mohsinon.modules.mosques.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.security.TokenProvider;
import com.mohsinon.core.security.authorization.entity.GlobalRole;
import com.mohsinon.core.security.authorization.entity.Membership;
import com.mohsinon.core.security.authorization.entity.UserGlobalRole;
import com.mohsinon.core.security.authorization.model.GlobalRoleType;
import com.mohsinon.core.security.authorization.model.MembershipRole;
import com.mohsinon.core.security.authorization.model.MembershipStatus;
import com.mohsinon.core.security.authorization.repository.GlobalRoleRepository;
import com.mohsinon.core.security.authorization.repository.MembershipRepository;
import com.mohsinon.core.security.authorization.repository.UserGlobalRoleRepository;
import com.mohsinon.modules.identity.domain.User;
import com.mohsinon.modules.identity.domain.UserStatus;
import com.mohsinon.modules.identity.repository.RefreshTokenRepository;
import com.mohsinon.modules.identity.repository.UserProfileRepository;
import com.mohsinon.modules.identity.repository.UserRepository;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.dto.AssignMosqueMemberRequest;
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

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MosqueMembershipControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    private User standardUser;
    private User candidateUser;
    private User imamA;
    private User treasurerA;
    private User imamB;
    private User adminUser;

    private String tokenStandardUser;
    private String tokenImamA;
    private String tokenTreasurerA;
    private String tokenImamB;
    private String tokenAdmin;

    private Mosque mosqueA;
    private Mosque mosqueB;

    private Membership imamAMembership;
    private Membership treasurerAMembership;
    private Membership imamBMembership;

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
        GlobalRole roleAdmin = globalRoleRepository.save(new GlobalRole(GlobalRoleType.ROLE_ADMIN, "Admin"));

        // Users
        standardUser = userRepository.save(new User("std_user", "stduser@example.com", "$2a$12$fakeHash", "Standard", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(standardUser.getId(), roleUser.getId(), null));
        tokenStandardUser = tokenProvider.generateAccessToken(standardUser);

        candidateUser = userRepository.save(new User("candidate_u", "candidate@example.com", "$2a$12$fakeHash", "Candidate", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(candidateUser.getId(), roleUser.getId(), null));

        imamA = userRepository.save(new User("imam_a", "imamA@example.com", "$2a$12$fakeHash", "Imam", "A", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamA.getId(), roleUser.getId(), null));
        tokenImamA = tokenProvider.generateAccessToken(imamA);

        treasurerA = userRepository.save(new User("treasurer_a", "treasurerA@example.com", "$2a$12$fakeHash", "Treasurer", "A", null));
        userGlobalRoleRepository.save(new UserGlobalRole(treasurerA.getId(), roleUser.getId(), null));
        tokenTreasurerA = tokenProvider.generateAccessToken(treasurerA);

        imamB = userRepository.save(new User("imam_b", "imamB@example.com", "$2a$12$fakeHash", "Imam", "B", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamB.getId(), roleUser.getId(), null));
        tokenImamB = tokenProvider.generateAccessToken(imamB);

        adminUser = userRepository.save(new User("admin_user", "admin@example.com", "$2a$12$fakeHash", "Super", "Admin", null));
        userGlobalRoleRepository.save(new UserGlobalRole(adminUser.getId(), roleAdmin.getId(), null));
        tokenAdmin = tokenProvider.generateAccessToken(adminUser);

        // Mosques
        mosqueA = new Mosque("Mosquée Paris", "Rue 1", GeoLocation.of(48.85, 2.35, "Paris", "FR"), standardUser.getId());
        mosqueA.verify(adminUser.getId());
        mosqueA = mosqueRepository.save(mosqueA);

        mosqueB = new Mosque("Mosquée Lyon", "Rue 2", GeoLocation.of(45.75, 4.85, "Lyon", "FR"), standardUser.getId());
        mosqueB.verify(adminUser.getId());
        mosqueB = mosqueRepository.save(mosqueB);

        // Memberships
        imamAMembership = membershipRepository.save(new Membership(imamA.getId(), "MOSQUE", mosqueA.getId(), MembershipRole.IMAM, adminUser.getId()));
        treasurerAMembership = membershipRepository.save(new Membership(treasurerA.getId(), "MOSQUE", mosqueA.getId(), MembershipRole.TREASURER, imamA.getId()));
        imamBMembership = membershipRepository.save(new Membership(imamB.getId(), "MOSQUE", mosqueB.getId(), MembershipRole.IMAM, adminUser.getId()));
    }

    // --- 1. Authentication Tests ---

    @Test
    @DisplayName("1. Unauthenticated GET /api/v1/mosques/{mosqueId}/members should return 401 Unauthorized")
    void listMembersUnauthenticatedReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("2. Unauthenticated POST /api/v1/mosques/{mosqueId}/members should return 401 Unauthorized")
    void assignMemberUnauthenticatedReturns401() throws Exception {
        AssignMosqueMemberRequest request = new AssignMosqueMemberRequest(candidateUser.getId(), MembershipRole.LOCAL_MODERATOR);

        mockMvc.perform(post("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("3. Unauthenticated DELETE /api/v1/mosques/{mosqueId}/members/{id} should return 401 Unauthorized")
    void revokeMemberUnauthenticatedReturns401() throws Exception {
        mockMvc.perform(delete("/api/v1/mosques/" + mosqueA.getId() + "/members/" + treasurerAMembership.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    // --- 2. Authorization & Governance Tests ---

    @Test
    @DisplayName("4. Authorized Imam of Mosque A can list members of Mosque A")
    void imamCanListMembers() throws Exception {
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.username == 'imam_a')].role", is(java.util.List.of("IMAM"))))
                .andExpect(jsonPath("$[?(@.username == 'treasurer_a')].role", is(java.util.List.of("TREASURER"))))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("5. Authorized Imam of Mosque A can assign candidate user as Volunteer Coordinator on Mosque A")
    void imamCanAssignMember() throws Exception {
        AssignMosqueMemberRequest request = new AssignMosqueMemberRequest(
                candidateUser.getId(),
                MembershipRole.VOLUNTEER_COORDINATOR
        );

        mockMvc.perform(post("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.userId", is(candidateUser.getId().toString())))
                .andExpect(jsonPath("$.username", is("candidate_u")))
                .andExpect(jsonPath("$.role", is("VOLUNTEER_COORDINATOR")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.assignedBy", is(imamA.getId().toString())));
    }

    @Test
    @DisplayName("6. Authorized Imam of Mosque A can revoke Treasurer A membership on Mosque A")
    void imamCanRevokeMember() throws Exception {
        mockMvc.perform(delete("/api/v1/mosques/" + mosqueA.getId() + "/members/" + treasurerAMembership.getId())
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Membership revoked successfully.")));

        // Verify that revoked membership is no longer active in list
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username", is("imam_a")));
    }

    @Test
    @DisplayName("7. Platform Super Admin can manage members on any mosque")
    void adminCanManageMembersOnAnyMosque() throws Exception {
        AssignMosqueMemberRequest request = new AssignMosqueMemberRequest(
                candidateUser.getId(),
                MembershipRole.DONATION_MANAGER
        );

        mockMvc.perform(post("/api/v1/mosques/" + mosqueB.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role", is("DONATION_MANAGER")));
    }

    @Test
    @DisplayName("8. Standard user without membership cannot list members (403 Forbidden)")
    void standardUserCannotListMembers() throws Exception {
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenStandardUser))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("9. Treasurer of Mosque A lacks MOSQUE_MANAGE_MEMBERS permission (403 Forbidden)")
    void treasurerCannotManageMembers() throws Exception {
        AssignMosqueMemberRequest request = new AssignMosqueMemberRequest(
                candidateUser.getId(),
                MembershipRole.LOCAL_MODERATOR
        );

        mockMvc.perform(post("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenTreasurerA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("10. CROSS-MOSQUE ISOLATION: Imam of Mosque B CANNOT list members of Mosque A (403 Forbidden)")
    void imamBCannotListMembersOfMosqueA() throws Exception {
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamB))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("11. CROSS-MOSQUE ISOLATION: Imam of Mosque B CANNOT assign member on Mosque A (403 Forbidden)")
    void imamBCannotAssignMemberOnMosqueA() throws Exception {
        AssignMosqueMemberRequest request = new AssignMosqueMemberRequest(
                candidateUser.getId(),
                MembershipRole.MOSQUE_COMMITTEE_MEMBER
        );

        mockMvc.perform(post("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("12. Revoked membership cannot authorize management operations (403 Forbidden)")
    void revokedMembershipCannotAuthorize() throws Exception {
        imamAMembership.revoke();
        membershipRepository.save(imamAMembership);

        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("13. Expired membership cannot authorize management operations (403 Forbidden)")
    void expiredMembershipCannotAuthorize() throws Exception {
        imamAMembership.setExpiresAt(Instant.now().minusSeconds(300));
        membershipRepository.save(imamAMembership);

        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("14. Suspended user cannot gain access through stale membership (401/403)")
    void suspendedUserDenied() throws Exception {
        imamA.setStatus(UserStatus.SUSPENDED);
        userRepository.save(imamA);

        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isUnauthorized());
    }

    // --- 3. Data Integrity & Boundary Validation ---

    @Test
    @DisplayName("15. Member assignment with non-existent User ID should return 404 Not Found")
    void assignNonExistentUserReturns404() throws Exception {
        UUID unknownUserId = UUID.randomUUID();
        AssignMosqueMemberRequest request = new AssignMosqueMemberRequest(
                unknownUserId,
                MembershipRole.MOSQUE_COMMITTEE_MEMBER
        );

        mockMvc.perform(post("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("16. Member operation on non-existent Mosque ID should return 404 Not Found")
    void operationOnNonExistentMosqueReturns404() throws Exception {
        UUID unknownMosqueId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/mosques/" + unknownMosqueId + "/members")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("17. CROSS-MOSQUE SAFETY: Cannot revoke Membership B through Mosque A path (404 Not Found)")
    void cannotRevokeForeignMembershipViaMosquePath() throws Exception {
        // Attempt to revoke Imam B's membership (on Mosque B) via Mosque A endpoint
        mockMvc.perform(delete("/api/v1/mosques/" + mosqueA.getId() + "/members/" + imamBMembership.getId())
                        .header("Authorization", "Bearer " + tokenImamA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("18. Assign member with null userId or role should return 400 Bad Request (VALIDATION_FAILED)")
    void assignMemberValidationFailure() throws Exception {
        AssignMosqueMemberRequest invalidRequest = new AssignMosqueMemberRequest();

        mockMvc.perform(post("/api/v1/mosques/" + mosqueA.getId() + "/members")
                        .header("Authorization", "Bearer " + tokenImamA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_FAILED")));
    }
}
