package com.mohsinon.modules.volunteers.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mohsinon.modules.identity.repository.RefreshTokenRepository;
import com.mohsinon.modules.identity.repository.UserRepository;
import com.mohsinon.modules.identity.web.dto.AuthResponse;
import com.mohsinon.modules.identity.web.dto.RegisterRequest;
import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.Skill;
import com.mohsinon.modules.volunteers.domain.SkillCategory;
import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import com.mohsinon.modules.volunteers.dto.AddVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerProfileRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.repository.SkillRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerApplicationRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerOpportunityRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerProfileRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerSkillRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VolunteerProfileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private VolunteerApplicationRepository volunteerApplicationRepository;

    @Autowired
    private VolunteerOpportunityRepository volunteerOpportunityRepository;

    @Autowired
    private VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    private VolunteerProfileRepository volunteerProfileRepository;

    @Autowired
    private SkillRepository skillRepository;

    private Skill activeSkill1;
    private Skill activeSkill2;
    private Skill inactiveSkill;

    @BeforeEach
    void setUp() {
        volunteerApplicationRepository.deleteAll();
        volunteerOpportunityRepository.deleteAll();
        volunteerSkillRepository.deleteAll();
        volunteerProfileRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        skillRepository.deleteAll();

        activeSkill1 = skillRepository.save(new Skill("Carpentry & Repairs", SkillCategory.DIY_CRAFTS, "Woodworking"));
        activeSkill2 = skillRepository.save(new Skill("Quran Recitation", SkillCategory.EDUCATION_TUTORING, "Tajweed"));
        inactiveSkill = new Skill("Deprecated Skill", SkillCategory.IT_DIGITAL, "Obsolete");
        inactiveSkill.setActive(false);
        inactiveSkill = skillRepository.save(inactiveSkill);
    }

    private String registerAndGetToken(String username, String email) throws Exception {
        RegisterRequest registerRequest = new RegisterRequest(
                username,
                email,
                "Password123!",
                "First",
                "Last"
        );

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AuthResponse.class
        );
        return authResponse.getAccessToken();
    }

    @Test
    @DisplayName("Should return 401 Unauthorized for unauthenticated requests")
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/volunteers/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/v1/volunteers/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/volunteers/me/skills"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/v1/volunteers/me should return 404 when profile does not exist and not create one")
    void shouldReturn404WhenNoProfile() throws Exception {
        String token = registerAndGetToken("user_one", "user1@example.com");

        mockMvc.perform(get("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        // Verify that GET did not create a profile
        assertThat(volunteerProfileRepository.count()).isEqualTo(0);
    }

    @Test
    @DisplayName("PUT /api/v1/volunteers/me should create profile with default travelRadiusKm 10")
    void shouldCreateProfileOnPut() throws Exception {
        String token = registerAndGetToken("volunteer_adam", "adam@example.com");

        UpdateVolunteerProfileRequest request = new UpdateVolunteerProfileRequest(
                "Passionate about community service and teaching",
                AvailabilityType.WEEKENDS,
                null, // travelRadiusKm not provided -> defaults to 10
                "Paris",
                "FR",
                48.8566,
                2.3522
        );

        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio", is("Passionate about community service and teaching")))
                .andExpect(jsonPath("$.availability", is("WEEKENDS")))
                .andExpect(jsonPath("$.travelRadiusKm", is(10)))
                .andExpect(jsonPath("$.city", is("Paris")))
                .andExpect(jsonPath("$.countryCode", is("FR")))
                .andExpect(jsonPath("$.latitude", is(48.8566)))
                .andExpect(jsonPath("$.longitude", is(2.3522)))
                .andExpect(jsonPath("$.active", is(true)))
                .andExpect(jsonPath("$.skills", hasSize(0)));

        assertThat(volunteerProfileRepository.count()).isEqualTo(1);

        // Subsequent GET should return 200 OK
        mockMvc.perform(get("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.travelRadiusKm", is(10)));
    }

    @Test
    @DisplayName("PUT /api/v1/volunteers/me should update existing profile with custom travel radius and optional location")
    void shouldUpdateExistingProfile() throws Exception {
        String token = registerAndGetToken("volunteer_bilal", "bilal@example.com");

        // Initial creation
        UpdateVolunteerProfileRequest req1 = new UpdateVolunteerProfileRequest(
                "Initial bio",
                AvailabilityType.FLEXIBLE,
                15,
                null, null, null, null
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.travelRadiusKm", is(15)));

        // Update
        UpdateVolunteerProfileRequest req2 = new UpdateVolunteerProfileRequest(
                "Updated bio",
                AvailabilityType.EVENINGS,
                30,
                "Lyon", "FR", 45.7640, 4.8357
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio", is("Updated bio")))
                .andExpect(jsonPath("$.availability", is("EVENINGS")))
                .andExpect(jsonPath("$.travelRadiusKm", is(30)))
                .andExpect(jsonPath("$.city", is("Lyon")));

        assertThat(volunteerProfileRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("PUT /api/v1/volunteers/me should reject invalid inputs")
    void shouldRejectInvalidProfileInputs() throws Exception {
        String token = registerAndGetToken("volunteer_invalid", "inv@example.com");

        // Invalid travel radius <= 0
        UpdateVolunteerProfileRequest invalidRadius = new UpdateVolunteerProfileRequest(
                "Bio", AvailabilityType.FLEXIBLE, -5, "Paris", "FR", 48.0, 2.0
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRadius)))
                .andExpect(status().isBadRequest());

        // Invalid latitude > 90
        UpdateVolunteerProfileRequest invalidLat = new UpdateVolunteerProfileRequest(
                "Bio", AvailabilityType.FLEXIBLE, 10, "Paris", "FR", 95.0, 2.0
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidLat)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Skill management lifecycle: add, duplicate check, update, and remove")
    void shouldManageSkillsLifecycle() throws Exception {
        String token = registerAndGetToken("volunteer_skills", "skills@example.com");

        // Create profile first
        UpdateVolunteerProfileRequest profileReq = new UpdateVolunteerProfileRequest(
                "Skill test profile", AvailabilityType.WEEKDAYS, 10, null, null, null, null
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isOk());

        // 1. Add active skill
        AddVolunteerSkillRequest addReq = new AddVolunteerSkillRequest(activeSkill1.getId(), SkillProficiency.INTERMEDIATE, true);
        mockMvc.perform(post("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skillName", is("Carpentry & Repairs")))
                .andExpect(jsonPath("$.proficiency", is("INTERMEDIATE")))
                .andExpect(jsonPath("$.canMentor", is(true)));

        // 2. Reject duplicate skill with 409 Conflict
        mockMvc.perform(post("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isConflict());

        // 3. Reject inactive skill with 400 Bad Request
        AddVolunteerSkillRequest inactiveReq = new AddVolunteerSkillRequest(inactiveSkill.getId(), SkillProficiency.BEGINNER, false);
        mockMvc.perform(post("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inactiveReq)))
                .andExpect(status().isBadRequest());

        // 4. Reject non-existent skill with 404
        AddVolunteerSkillRequest nonExistentReq = new AddVolunteerSkillRequest(UUID.randomUUID(), SkillProficiency.BEGINNER, false);
        mockMvc.perform(post("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nonExistentReq)))
                .andExpect(status().isNotFound());

        // 5. GET /skills should return 1 skill
        mockMvc.perform(get("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].skillName", is("Carpentry & Repairs")));

        // 6. Update skill proficiency and canMentor
        UpdateVolunteerSkillRequest updateReq = new UpdateVolunteerSkillRequest(SkillProficiency.EXPERT, false);
        mockMvc.perform(put("/api/v1/volunteers/me/skills/" + activeSkill1.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proficiency", is("EXPERT")))
                .andExpect(jsonPath("$.canMentor", is(false)));

        // 7. Delete skill association (204 No Content)
        mockMvc.perform(delete("/api/v1/volunteers/me/skills/" + activeSkill1.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // Verify association is gone
        mockMvc.perform(get("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Verify shared Skill entity is NOT deleted
        assertThat(skillRepository.findById(activeSkill1.getId())).isPresent();
    }

    @Test
    @DisplayName("Cross-user isolation: User B cannot access or modify User A's profile or skills")
    void shouldEnforceStrictCrossUserIsolation() throws Exception {
        String tokenA = registerAndGetToken("user_a", "usera@example.com");
        String tokenB = registerAndGetToken("user_b", "userb@example.com");

        // User A creates profile and adds Skill 1
        UpdateVolunteerProfileRequest profileReqA = new UpdateVolunteerProfileRequest(
                "User A Bio", AvailabilityType.WEEKENDS, 20, "Paris", "FR", 48.85, 2.35
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReqA)))
                .andExpect(status().isOk());

        AddVolunteerSkillRequest skillReqA = new AddVolunteerSkillRequest(activeSkill1.getId(), SkillProficiency.ADVANCED, true);
        mockMvc.perform(post("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(skillReqA)))
                .andExpect(status().isCreated());

        // User B has not created profile yet -> GET /me returns 404
        mockMvc.perform(get("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // User B creates their own profile
        UpdateVolunteerProfileRequest profileReqB = new UpdateVolunteerProfileRequest(
                "User B Bio", AvailabilityType.WEEKDAYS, 10, "Marseille", "FR", 43.29, 5.37
        );
        mockMvc.perform(put("/api/v1/volunteers/me")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReqB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio", is("User B Bio")))
                .andExpect(jsonPath("$.city", is("Marseille")));

        // User B's skills list is empty (does NOT contain User A's skill)
        mockMvc.perform(get("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // User B attempts to update User A's skill association -> 404
        UpdateVolunteerSkillRequest updateReq = new UpdateVolunteerSkillRequest(SkillProficiency.BEGINNER, false);
        mockMvc.perform(put("/api/v1/volunteers/me/skills/" + activeSkill1.getId())
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isNotFound());

        // User B attempts to delete User A's skill association -> 404
        mockMvc.perform(delete("/api/v1/volunteers/me/skills/" + activeSkill1.getId())
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // User A's skill is still intact
        mockMvc.perform(get("/api/v1/volunteers/me/skills")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].skillName", is("Carpentry & Repairs")));
    }
}
