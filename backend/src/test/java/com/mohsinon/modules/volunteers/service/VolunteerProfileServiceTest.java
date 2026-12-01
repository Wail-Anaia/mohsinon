package com.mohsinon.modules.volunteers.service;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.exception.ConflictException;
import com.mohsinon.core.exception.ResourceNotFoundException;
import com.mohsinon.core.exception.ValidationException;
import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.Skill;
import com.mohsinon.modules.volunteers.domain.SkillCategory;
import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import com.mohsinon.modules.volunteers.domain.VolunteerProfile;
import com.mohsinon.modules.volunteers.domain.VolunteerSkill;
import com.mohsinon.modules.volunteers.dto.AddVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerProfileRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.VolunteerProfileResponse;
import com.mohsinon.modules.volunteers.dto.VolunteerSkillResponse;
import com.mohsinon.modules.volunteers.repository.SkillRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerProfileRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VolunteerProfileServiceTest {

    @Mock
    private VolunteerProfileRepository volunteerProfileRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private VolunteerSkillRepository volunteerSkillRepository;

    @InjectMocks
    private DefaultVolunteerProfileService volunteerProfileService;

    private UUID userId;
    private VolunteerProfile volunteerProfile;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        volunteerProfile = new VolunteerProfile(userId, AvailabilityType.FLEXIBLE);
        volunteerProfile.setId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Should return profile when existing")
    void shouldReturnProfileWhenExisting() {
        volunteerProfile.setBio("Experienced volunteer");
        volunteerProfile.setTravelRadiusKm(15);
        volunteerProfile.setLocation(GeoLocation.of(48.8566, 2.3522, "Paris", "FR"));

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));

        VolunteerProfileResponse response = volunteerProfileService.getMyProfile(userId);

        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(userId);
        assertThat(response.getBio()).isEqualTo("Experienced volunteer");
        assertThat(response.getAvailability()).isEqualTo(AvailabilityType.FLEXIBLE);
        assertThat(response.getTravelRadiusKm()).isEqualTo(15);
        assertThat(response.getCity()).isEqualTo("Paris");
        assertThat(response.getCountryCode()).isEqualTo("FR");
    }

    @Test
    @DisplayName("Should throw 404 when profile does not exist on GET /me")
    void shouldThrow404WhenProfileDoesNotExist() {
        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> volunteerProfileService.getMyProfile(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("VolunteerProfile");
    }

    @Test
    @DisplayName("Should create new profile on PUT /me if not present with default travel radius 10")
    void shouldCreateProfileOnPutIfNotPresent() {
        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(volunteerProfileRepository.save(any(VolunteerProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateVolunteerProfileRequest request = new UpdateVolunteerProfileRequest(
                "New volunteer bio",
                AvailabilityType.EVENINGS,
                null,
                "Lyon",
                "FR",
                45.7640,
                4.8357
        );

        VolunteerProfileResponse response = volunteerProfileService.updateMyProfile(userId, request);

        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(userId);
        assertThat(response.getBio()).isEqualTo("New volunteer bio");
        assertThat(response.getAvailability()).isEqualTo(AvailabilityType.EVENINGS);
        assertThat(response.getTravelRadiusKm()).isEqualTo(10);
        assertThat(response.getCity()).isEqualTo("Lyon");

        ArgumentCaptor<VolunteerProfile> captor = ArgumentCaptor.forClass(VolunteerProfile.class);
        verify(volunteerProfileRepository).save(captor.capture());
        assertThat(captor.getValue().getTravelRadiusKm()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should update existing profile with custom travel radius and optional location")
    void shouldUpdateExistingProfile() {
        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(volunteerProfileRepository.save(any(VolunteerProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateVolunteerProfileRequest request = new UpdateVolunteerProfileRequest(
                "Updated bio",
                AvailabilityType.WEEKDAYS,
                30,
                null, null, null, null
        );

        VolunteerProfileResponse response = volunteerProfileService.updateMyProfile(userId, request);

        assertThat(response.getBio()).isEqualTo("Updated bio");
        assertThat(response.getAvailability()).isEqualTo(AvailabilityType.WEEKDAYS);
        assertThat(response.getTravelRadiusKm()).isEqualTo(30);
    }

    @Test
    @DisplayName("Should get skills for existing profile")
    void shouldGetSkillsForExistingProfile() {
        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));

        Skill skill = new Skill("Carpentry", SkillCategory.DIY_CRAFTS, "Woodwork");
        skill.setId(UUID.randomUUID());
        VolunteerSkill vs = new VolunteerSkill(volunteerProfile, skill, SkillProficiency.ADVANCED, true);
        vs.setId(UUID.randomUUID());

        when(volunteerSkillRepository.findByProfileId(volunteerProfile.getId())).thenReturn(List.of(vs));

        List<VolunteerSkillResponse> responses = volunteerProfileService.getMySkills(userId);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getSkillName()).isEqualTo("Carpentry");
        assertThat(responses.get(0).getProficiency()).isEqualTo(SkillProficiency.ADVANCED);
        assertThat(responses.get(0).isCanMentor()).isTrue();
    }

    @Test
    @DisplayName("Should add active skill to volunteer profile")
    void shouldAddActiveSkill() {
        UUID skillId = UUID.randomUUID();
        Skill skill = new Skill("Carpentry", SkillCategory.DIY_CRAFTS, "Woodwork");
        skill.setId(skillId);

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(skill));
        when(volunteerSkillRepository.existsByProfileIdAndSkillId(volunteerProfile.getId(), skill.getId())).thenReturn(false);
        when(volunteerSkillRepository.save(any(VolunteerSkill.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AddVolunteerSkillRequest request = new AddVolunteerSkillRequest(skillId, SkillProficiency.ADVANCED, true);
        VolunteerSkillResponse response = volunteerProfileService.addSkill(userId, request);

        assertThat(response).isNotNull();
        assertThat(response.getSkillName()).isEqualTo("Carpentry");
        assertThat(response.getSkillCategory()).isEqualTo(SkillCategory.DIY_CRAFTS);
        assertThat(response.getProficiency()).isEqualTo(SkillProficiency.ADVANCED);
        assertThat(response.isCanMentor()).isTrue();
    }

    @Test
    @DisplayName("Should reject inactive skill with 400 Bad Request")
    void shouldRejectInactiveSkill() {
        UUID skillId = UUID.randomUUID();
        Skill skill = new Skill("Deprecated Skill", SkillCategory.IT_DIGITAL, "Old tech");
        skill.setId(skillId);
        skill.setActive(false);

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(skill));

        AddVolunteerSkillRequest request = new AddVolunteerSkillRequest(skillId, SkillProficiency.BEGINNER, false);

        assertThatThrownBy(() -> volunteerProfileService.addSkill(userId, request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    @DisplayName("Should reject duplicate skill association with 409 Conflict")
    void shouldRejectDuplicateSkillAssociation() {
        UUID skillId = UUID.randomUUID();
        Skill skill = new Skill("First Aid", SkillCategory.HEALTH_WELLBEING, "Emergency aid");
        skill.setId(skillId);

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(skill));
        when(volunteerSkillRepository.existsByProfileIdAndSkillId(volunteerProfile.getId(), skill.getId())).thenReturn(true);

        AddVolunteerSkillRequest request = new AddVolunteerSkillRequest(skillId, SkillProficiency.EXPERT, true);

        assertThatThrownBy(() -> volunteerProfileService.addSkill(userId, request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already associated");

        verify(volunteerSkillRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update skill proficiency and canMentor independently")
    void shouldUpdateSkill() {
        UUID skillId = UUID.randomUUID();
        Skill skill = new Skill("Plumbing", SkillCategory.DIY_CRAFTS, "Pipes");
        skill.setId(skillId);
        VolunteerSkill vs = new VolunteerSkill(volunteerProfile, skill, SkillProficiency.BEGINNER, false);

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(volunteerSkillRepository.findByProfileIdAndSkillId(volunteerProfile.getId(), skillId)).thenReturn(Optional.of(vs));
        when(volunteerSkillRepository.save(any(VolunteerSkill.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateVolunteerSkillRequest request = new UpdateVolunteerSkillRequest(SkillProficiency.MASTER, true);
        VolunteerSkillResponse response = volunteerProfileService.updateSkill(userId, skillId, request);

        assertThat(response.getProficiency()).isEqualTo(SkillProficiency.MASTER);
        assertThat(response.isCanMentor()).isTrue();
    }

    @Test
    @DisplayName("Should remove skill association without deleting the shared Skill taxonomy")
    void shouldRemoveSkillAssociationWithoutDeletingSharedSkill() {
        UUID skillId = UUID.randomUUID();
        Skill skill = new Skill("Web Dev", SkillCategory.IT_DIGITAL, "Fullstack");
        skill.setId(skillId);
        VolunteerSkill vs = volunteerProfile.addSkill(skill, SkillProficiency.ADVANCED, false);

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(volunteerSkillRepository.findByProfileIdAndSkillId(volunteerProfile.getId(), skillId)).thenReturn(Optional.of(vs));

        volunteerProfileService.removeSkill(userId, skillId);

        verify(volunteerSkillRepository).delete(vs);
        verify(skillRepository, never()).delete(any());
        verify(skillRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw 404 when removing skill not owned by user")
    void shouldThrow404WhenRemovingSkillNotOwned() {
        UUID skillId = UUID.randomUUID();

        when(volunteerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(volunteerProfile));
        when(volunteerSkillRepository.findByProfileIdAndSkillId(volunteerProfile.getId(), skillId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> volunteerProfileService.removeSkill(userId, skillId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("VolunteerSkill");
    }
}
