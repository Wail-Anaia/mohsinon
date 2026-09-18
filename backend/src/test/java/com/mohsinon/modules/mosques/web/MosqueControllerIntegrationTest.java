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
import com.mohsinon.modules.mosques.dto.CreateMosqueRequest;
import com.mohsinon.modules.mosques.dto.UpdateMosqueRequest;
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
class MosqueControllerIntegrationTest {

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
    private User imamA;
    private User imamB;
    private User adminUser;

    private String tokenStandardUser;
    private String tokenImamA;
    private String tokenImamB;
    private String tokenAdmin;

    private Mosque mosqueA;
    private Mosque mosqueB;
    private Mosque pendingMosque;
    private Mosque rejectedMosque;
    private Mosque inactiveMosque;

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

        // 1. Create standard user
        standardUser = userRepository.save(new User("std_user", "stduser@example.com", "$2a$12$fakeHash", "Standard", "User", null));
        userGlobalRoleRepository.save(new UserGlobalRole(standardUser.getId(), roleUser.getId(), null));
        tokenStandardUser = tokenProvider.generateAccessToken(standardUser);

        // 2. Create Imam A
        imamA = userRepository.save(new User("imam_a", "imamA@example.com", "$2a$12$fakeHash", "Imam", "A", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamA.getId(), roleUser.getId(), null));
        tokenImamA = tokenProvider.generateAccessToken(imamA);

        // 3. Create Imam B
        imamB = userRepository.save(new User("imam_b", "imamB@example.com", "$2a$12$fakeHash", "Imam", "B", null));
        userGlobalRoleRepository.save(new UserGlobalRole(imamB.getId(), roleUser.getId(), null));
        tokenImamB = tokenProvider.generateAccessToken(imamB);

        // 4. Create Admin User
        adminUser = userRepository.save(new User("admin_user", "admin@example.com", "$2a$12$fakeHash", "Super", "Admin", null));
        userGlobalRoleRepository.save(new UserGlobalRole(adminUser.getId(), roleAdmin.getId(), null));
        tokenAdmin = tokenProvider.generateAccessToken(adminUser);

        // Seed Mosques
        // Mosque A: Verified in Paris
        mosqueA = new Mosque(
                "Grande Mosquée de Paris",
                "Mosquée historique",
                "2bis Place du Puits de l'Ermite",
                "5ème",
                "75005",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"),
                1000,
                "+33145359733",
                "contact@grandemosqueedeparis.fr",
                "https://www.grandemosqueedeparis.fr",
                standardUser.getId()
        );
        mosqueA.verify(adminUser.getId());
        mosqueA = mosqueRepository.save(mosqueA);

        // Membership for Imam A on Mosque A
        membershipRepository.save(new Membership(imamA.getId(), "MOSQUE", mosqueA.getId(), MembershipRole.IMAM, null));

        // Mosque B: Verified in Lyon
        mosqueB = new Mosque(
                "Grande Mosquée de Lyon",
                "Mosquée régionale",
                "146 Boulevard Pinel",
                "8ème",
                "69008",
                GeoLocation.of(45.7410, 4.8850, "Lyon", "FR"),
                2000,
                "+33478760023",
                "contact@mosquee-lyon.org",
                "https://mosquee-lyon.org",
                standardUser.getId()
        );
        mosqueB.verify(adminUser.getId());
        mosqueB = mosqueRepository.save(mosqueB);

        // Membership for Imam B on Mosque B
        membershipRepository.save(new Membership(imamB.getId(), "MOSQUE", mosqueB.getId(), MembershipRole.IMAM, null));

        // Pending Mosque
        pendingMosque = new Mosque(
                "Mosquée En Attente",
                "Nouvelle mosquée",
                "1 Rue Nouvelle",
                "Centre",
                "75001",
                GeoLocation.of(48.8600, 2.3400, "Paris", "FR"),
                200,
                "+33100000001",
                "contact@pending.fr",
                "https://pending.fr",
                standardUser.getId()
        );
        pendingMosque = mosqueRepository.save(pendingMosque);

        // Rejected Mosque
        rejectedMosque = new Mosque(
                "Mosquée Rejetée",
                "Dossier incomplet",
                "2 Rue Rejet",
                "Nord",
                "75018",
                GeoLocation.of(48.8900, 2.3500, "Paris", "FR"),
                100,
                null,
                null,
                null,
                standardUser.getId()
        );
        rejectedMosque.reject(adminUser.getId());
        rejectedMosque = mosqueRepository.save(rejectedMosque);

        // Inactive Mosque
        inactiveMosque = new Mosque(
                "Mosquée Fermée",
                "Mosquée inactive",
                "3 Rue Fermée",
                "Sud",
                "75014",
                GeoLocation.of(48.8300, 2.3200, "Paris", "FR"),
                150,
                null,
                null,
                null,
                standardUser.getId()
        );
        inactiveMosque.verify(adminUser.getId());
        inactiveMosque.deactivate();
        inactiveMosque = mosqueRepository.save(inactiveMosque);
    }

    // --- 1. Creation Endpoints ---

    @Test
    @DisplayName("1. POST /api/v1/mosques (authenticated, valid) should return 201 Created and status PENDING_VERIFICATION")
    void createMosqueAuthenticatedValid() throws Exception {
        CreateMosqueRequest request = new CreateMosqueRequest(
                "Mosquée Al-Ihssan",
                "Mosquée de quartier",
                "15 Avenue de la République",
                "Belleville",
                "75011",
                48.8650,
                2.3780,
                "Paris",
                "FR",
                300,
                "+33140000000",
                "contact@alihssan.fr",
                "https://alihssan.fr"
        );

        mockMvc.perform(post("/api/v1/mosques")
                        .header("Authorization", "Bearer " + tokenStandardUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Mosquée Al-Ihssan")))
                .andExpect(jsonPath("$.status", is("PENDING_VERIFICATION")))
                .andExpect(jsonPath("$.registeredBy", is(standardUser.getId().toString())))
                .andExpect(jsonPath("$.verifiedBy").doesNotExist())
                .andExpect(jsonPath("$.capacity", is(300)))
                .andExpect(jsonPath("$.location.city", is("Paris")));
    }

    @Test
    @DisplayName("2. POST /api/v1/mosques (unauthenticated) should return 401 Unauthorized")
    void createMosqueUnauthenticatedReturns401() throws Exception {
        CreateMosqueRequest request = new CreateMosqueRequest("Mosquée Test", "1 Rue Test");

        mockMvc.perform(post("/api/v1/mosques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("3. POST /api/v1/mosques (invalid request: missing name & address) should return 400 Bad Request")
    void createMosqueValidationFailure() throws Exception {
        CreateMosqueRequest invalidRequest = new CreateMosqueRequest();

        mockMvc.perform(post("/api/v1/mosques")
                        .header("Authorization", "Bearer " + tokenStandardUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_FAILED")));
    }

    // --- 2. Authenticated Mosque Retrieval ---

    @Test
    @DisplayName("4. GET /api/v1/mosques/{id} (authenticated, authorized user) should return 200 OK with MosqueResponse")
    void getMosqueByIdAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId())
                        .header("Authorization", "Bearer " + tokenStandardUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(mosqueA.getId().toString())))
                .andExpect(jsonPath("$.name", is("Grande Mosquée de Paris")))
                .andExpect(jsonPath("$.status", is("VERIFIED")))
                .andExpect(jsonPath("$.registeredBy", is(standardUser.getId().toString())))
                .andExpect(jsonPath("$.verifiedBy", is(adminUser.getId().toString())));
    }

    @Test
    @DisplayName("5. GET /api/v1/mosques/{id} (unauthenticated) should return 401 Unauthorized")
    void getMosqueByIdUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/mosques/" + mosqueA.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("UNAUTHORIZED")));
    }

    // --- 3. Mosque Update & Cross-Mosque Authorization ---

    @Test
    @DisplayName("6. PUT /api/v1/mosques/{id} by authorized Imam of Mosque A should return 200 OK")
    void updateMosqueByAuthorizedImam() throws Exception {
        UpdateMosqueRequest request = new UpdateMosqueRequest();
        request.setName("Grande Mosquée de Paris (Rénovée)");
        request.setCapacity(1500);

        mockMvc.perform(put("/api/v1/mosques/" + mosqueA.getId())
                        .header("Authorization", "Bearer " + tokenImamA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Grande Mosquée de Paris (Rénovée)")))
                .andExpect(jsonPath("$.capacity", is(1500)));
    }

    @Test
    @DisplayName("7. PUT /api/v1/mosques/{id} by platform super admin should return 200 OK")
    void updateMosqueByAdmin() throws Exception {
        UpdateMosqueRequest request = new UpdateMosqueRequest();
        request.setDescription("Description mise à jour par l'administrateur");

        mockMvc.perform(put("/api/v1/mosques/" + mosqueA.getId())
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Description mise à jour par l'administrateur")));
    }

    @Test
    @DisplayName("8. PUT /api/v1/mosques/{id} by standard user without membership should return 403 Forbidden")
    void updateMosqueByStandardUserReturns403() throws Exception {
        UpdateMosqueRequest request = new UpdateMosqueRequest();
        request.setName("Nom Modifié");

        mockMvc.perform(put("/api/v1/mosques/" + mosqueA.getId())
                        .header("Authorization", "Bearer " + tokenStandardUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("9. CROSS-MOSQUE ISOLATION: Imam B cannot update Mosque A (returns 403 Forbidden)")
    void crossMosqueUpdateForbidden() throws Exception {
        UpdateMosqueRequest request = new UpdateMosqueRequest();
        request.setName("Piratage de nom");

        mockMvc.perform(put("/api/v1/mosques/" + mosqueA.getId())
                        .header("Authorization", "Bearer " + tokenImamB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // --- 4. Public Endpoints & Privacy-by-Design ---

    @Test
    @DisplayName("10. GET /api/v1/public/mosques/{id} for VERIFIED mosque should return 200 OK without governance fields")
    void getPublicMosqueVerifiedSucceeds() throws Exception {
        mockMvc.perform(get("/api/v1/public/mosques/" + mosqueA.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(mosqueA.getId().toString())))
                .andExpect(jsonPath("$.name", is("Grande Mosquée de Paris")))
                .andExpect(jsonPath("$.city", is("Paris")))
                .andExpect(jsonPath("$.countryCode", is("FR")))
                // Privacy guarantees: administrative and internal metadata MUST NOT leak
                .andExpect(jsonPath("$.registeredBy").doesNotExist())
                .andExpect(jsonPath("$.verifiedBy").doesNotExist())
                .andExpect(jsonPath("$.verifiedAt").doesNotExist())
                .andExpect(jsonPath("$.version").doesNotExist());
    }

    @Test
    @DisplayName("11. GET /api/v1/public/mosques/{id} for PENDING mosque should return 404 Not Found")
    void getPublicMosquePendingReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/mosques/" + pendingMosque.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("12. GET /api/v1/public/mosques/{id} for REJECTED mosque should return 404 Not Found")
    void getPublicMosqueRejectedReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/mosques/" + rejectedMosque.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("13. GET /api/v1/public/mosques/{id} for INACTIVE mosque should return 404 Not Found")
    void getPublicMosqueInactiveReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/mosques/" + inactiveMosque.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("14. GET /api/v1/public/mosques should return only VERIFIED mosques")
    void listPublicMosquesReturnsOnlyVerified() throws Exception {
        mockMvc.perform(get("/api/v1/public/mosques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[?(@.name == 'Grande Mosquée de Paris')]").exists())
                .andExpect(jsonPath("$.content[?(@.name == 'Grande Mosquée de Lyon')]").exists())
                .andExpect(jsonPath("$.content[?(@.name == 'Mosquée En Attente')]").doesNotExist())
                .andExpect(jsonPath("$.content[?(@.name == 'Mosquée Rejetée')]").doesNotExist())
                .andExpect(jsonPath("$.content[?(@.name == 'Mosquée Fermée')]").doesNotExist());
    }

    @Test
    @DisplayName("15. GET /api/v1/public/mosques?city=Paris should return only VERIFIED mosques in Paris")
    void searchPublicMosquesByCity() throws Exception {
        mockMvc.perform(get("/api/v1/public/mosques")
                        .param("city", "Paris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Grande Mosquée de Paris")))
                .andExpect(jsonPath("$.content[0].city", is("Paris")));
    }

    @Test
    @DisplayName("16. GET /api/v1/public/mosques with radius parameters should return verified mosques within radius")
    void searchPublicMosquesInRadius() throws Exception {
        // Search around Paris coordinates with 15km radius
        mockMvc.perform(get("/api/v1/public/mosques")
                        .param("lat", "48.8566")
                        .param("lon", "2.3522")
                        .param("radius", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Grande Mosquée de Paris")));
    }
}
